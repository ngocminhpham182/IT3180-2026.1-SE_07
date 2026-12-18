package com.example.bluemoon.service.export;

import com.example.bluemoon.config.TimeConfig;
import com.example.bluemoon.exception.ReportTooLargeException;
import com.example.bluemoon.model.enums.ExportFormat;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellReference;
import org.apache.poi.wp.usermodel.HeaderFooterType;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xwpf.model.XWPFHeaderFooterPolicy;
import org.apache.poi.xwpf.usermodel.ParagraphAlignment;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.openpdf.text.Document;
import org.openpdf.text.Element;
import org.openpdf.text.Font;
import org.openpdf.text.PageSize;
import org.openpdf.text.Paragraph;
import org.openpdf.text.Phrase;
import org.openpdf.text.Rectangle;
import org.openpdf.text.pdf.BaseFont;
import org.openpdf.text.pdf.ColumnText;
import org.openpdf.text.pdf.PdfContentByte;
import org.openpdf.text.pdf.PdfGState;
import org.openpdf.text.pdf.PdfPCell;
import org.openpdf.text.pdf.PdfPTable;
import org.openpdf.text.pdf.PdfPageEventHelper;
import org.openpdf.text.pdf.PdfTemplate;
import org.openpdf.text.pdf.PdfWriter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Dựng {@link ReportDocument} thành file XLSX, PDF hoặc DOCX (API contract mục 1.4).
 * <p>
 * PDF luôn nhúng font TTF có dấu tiếng Việt (US-35 AC2): ưu tiên font đặt tại
 * {@code resources/fonts/}, mặc định dùng DejaVu Sans đi kèm thư viện.
 */
@Service
public class ExportService {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final String[][] FONT_CANDIDATES = {
            {"fonts/NotoSans-Regular.ttf", "fonts/NotoSans-Bold.ttf"},
            {"net/sf/jasperreports/fonts/dejavu/DejaVuSans.ttf", "net/sf/jasperreports/fonts/dejavu/DejaVuSans-Bold.ttf"},
    };

    @Value("${bluemoon.report.max-export-rows:20000}")
    private int maxRows = 20000;

    private volatile BaseFont regularFont;
    private volatile BaseFont boldFont;

    /** Giới hạn số dòng chi tiết của một file; nên gọi trước khi dựng tài liệu để dừng sớm. */
    public void checkRowLimit(long rowCount) {
        if (rowCount > maxRows) {
            throw new ReportTooLargeException(
                    "Dữ liệu báo cáo quá lớn, vui lòng thu hẹp điều kiện lọc",
                    Map.of("rowCount", rowCount, "maxRows", maxRows)
            );
        }
    }

    public byte[] render(ReportDocument document, ExportFormat format) {
        checkRowLimit(document.rowCount());
        try {
            return switch (format) {
                case XLSX -> xlsx(document);
                case PDF -> pdf(document);
                case DOCX -> docx(document);
            };
        } catch (IOException e) {
            throw new IllegalStateException("Không tạo được file báo cáo", e);
        }
    }

    /** Hậu tố ngày xuất trong tên file: yyyyMMdd. */
    public static String stamp(LocalDate date) {
        return date.format(DateTimeFormatter.BASIC_ISO_DATE);
    }

    // =====================================================================
    // Định dạng giá trị
    // =====================================================================

    static String display(Object value) {
        if (value == null) {
            return "";
        }
        if (value instanceof LocalDate date) {
            return date.format(DATE);
        }
        if (value instanceof Instant instant) {
            return instant.atZone(TimeConfig.BUSINESS_ZONE).format(DATE_TIME);
        }
        if (value instanceof Boolean flag) {
            return flag ? "Có" : "Không";
        }
        if (value instanceof Number number) {
            BigDecimal decimal = new BigDecimal(number.toString());
            DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.ROOT);
            symbols.setGroupingSeparator('.');
            symbols.setDecimalSeparator(',');
            String pattern = decimal.stripTrailingZeros().scale() <= 0 && !(number instanceof BigDecimal b && b.scale() > 0)
                    ? "#,##0"
                    : "#,##0.0#";
            return new DecimalFormat(pattern, symbols).format(decimal);
        }
        return value.toString();
    }

    private static boolean isNumber(Object value) {
        return value instanceof Number;
    }

    private static BigDecimal columnSum(ReportDocument.Table table, int column) {
        BigDecimal sum = BigDecimal.ZERO;
        for (List<Object> row : table.rows()) {
            Object value = column < row.size() ? row.get(column) : null;
            if (value instanceof Number number) {
                sum = sum.add(new BigDecimal(number.toString()));
            }
        }
        return sum;
    }

    // =====================================================================
    // XLSX
    // =====================================================================

    private byte[] xlsx(ReportDocument document) throws IOException {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            org.apache.poi.ss.usermodel.Font bold = workbook.createFont();
            bold.setBold(true);
            org.apache.poi.ss.usermodel.Font titleFont = workbook.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 14);

            CellStyle titleStyle = workbook.createCellStyle();
            titleStyle.setFont(titleFont);
            CellStyle boldStyle = workbook.createCellStyle();
            boldStyle.setFont(bold);
            CellStyle headerStyle = bordered(workbook);
            headerStyle.setFont(bold);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setWrapText(true);
            CellStyle textStyle = bordered(workbook);
            CellStyle integerStyle = bordered(workbook);
            integerStyle.setDataFormat(workbook.createDataFormat().getFormat("#,##0"));
            CellStyle decimalStyle = bordered(workbook);
            decimalStyle.setDataFormat(workbook.createDataFormat().getFormat("#,##0.0#"));
            CellStyle totalTextStyle = bordered(workbook);
            totalTextStyle.setFont(bold);
            CellStyle totalNumberStyle = bordered(workbook);
            totalNumberStyle.setFont(bold);
            totalNumberStyle.setDataFormat(workbook.createDataFormat().getFormat("#,##0"));
            Styles styles = new Styles(boldStyle, headerStyle, textStyle, integerStyle, decimalStyle,
                    totalTextStyle, totalNumberStyle);

            // Sheet tổng hợp: phần đầu báo cáo, các khối tổng quan và bảng không có sheet riêng.
            Sheet summary = workbook.createSheet("TongHop");
            int rowIndex = 0;
            rowIndex = line(summary, rowIndex, document.organization, boldStyle);
            if (document.documentNumber != null) {
                rowIndex = line(summary, rowIndex, "Số: " + document.documentNumber, null);
            }
            rowIndex = line(summary, rowIndex, document.title, titleStyle);
            for (String subtitle : document.subtitles) {
                rowIndex = line(summary, rowIndex, subtitle, null);
            }
            if (document.headerWarning != null) {
                rowIndex = line(summary, rowIndex, document.headerWarning, boldStyle);
            }
            if (document.watermark != null) {
                rowIndex = line(summary, rowIndex, "[" + document.watermark + "]", boldStyle);
            }
            rowIndex++;

            List<ReportDocument.Block> allBlocks = new ArrayList<>(document.blocks);
            allBlocks.addAll(document.appendix);
            for (ReportDocument.Block block : allBlocks) {
                if (block instanceof ReportDocument.Text text) {
                    rowIndex = line(summary, rowIndex, text.content(), text.bold() ? boldStyle : null);
                } else if (block instanceof ReportDocument.Fields fields) {
                    if (fields.heading() != null) {
                        rowIndex = line(summary, rowIndex, fields.heading(), boldStyle);
                    }
                    for (Object[] pair : fields.pairs()) {
                        Row row = summary.createRow(rowIndex++);
                        row.createCell(0).setCellValue(display(pair[0]));
                        writeCell(row.createCell(1), pair.length > 1 ? pair[1] : null, styles, false);
                    }
                    rowIndex++;
                } else if (block instanceof ReportDocument.Table table) {
                    if (table.sheetName() == null) {
                        rowIndex = writeTable(summary, rowIndex, table, styles, false) + 1;
                    } else {
                        Sheet sheet = workbook.getSheet(table.sheetName());
                        int start = 0;
                        if (sheet == null) {
                            sheet = workbook.createSheet(table.sheetName());
                        } else {
                            start = sheet.getLastRowNum() + 2;
                        }
                        writeTable(sheet, start, table, styles, start == 0);
                    }
                }
            }
            if (document.footerNote != null) {
                line(summary, rowIndex + 1, document.footerNote, null);
            }

            for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
                Sheet sheet = workbook.getSheetAt(i);
                fitColumns(sheet);
            }
            workbook.write(out);
            return out.toByteArray();
        }
    }

    private record Styles(
            CellStyle bold,
            CellStyle header,
            CellStyle text,
            CellStyle integer,
            CellStyle decimal,
            CellStyle totalText,
            CellStyle totalNumber
    ) {
    }

    private static CellStyle bordered(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }

    private static int line(Sheet sheet, int rowIndex, String text, CellStyle style) {
        Cell cell = sheet.createRow(rowIndex).createCell(0);
        cell.setCellValue(text == null ? "" : text);
        if (style != null) {
            cell.setCellStyle(style);
        }
        return rowIndex + 1;
    }

    /** Ghi một bảng; dòng "Tổng cộng" dùng công thức SUM trên các cột số được chỉ định. */
    private static int writeTable(Sheet sheet, int start, ReportDocument.Table table, Styles styles, boolean freeze) {
        int rowIndex = start;
        if (table.heading() != null && !freeze) {
            rowIndex = line(sheet, rowIndex, table.heading(), styles.bold());
        }
        Row header = sheet.createRow(rowIndex++);
        for (int c = 0; c < table.headers().size(); c++) {
            Cell cell = header.createCell(c);
            cell.setCellValue(table.headers().get(c));
            cell.setCellStyle(styles.header());
        }
        if (freeze) {
            sheet.createFreezePane(0, rowIndex);
        }
        int firstDataRow = rowIndex;
        for (List<Object> values : table.rows()) {
            Row row = sheet.createRow(rowIndex++);
            for (int c = 0; c < table.headers().size(); c++) {
                writeCell(row.createCell(c), c < values.size() ? values.get(c) : null, styles, true);
            }
        }
        if (!table.sumColumns().isEmpty()) {
            Row total = sheet.createRow(rowIndex++);
            for (int c = 0; c < table.headers().size(); c++) {
                Cell cell = total.createCell(c);
                if (table.sumColumns().contains(c)) {
                    cell.setCellStyle(styles.totalNumber());
                    if (table.rows().isEmpty()) {
                        cell.setCellValue(0);
                    } else {
                        String column = CellReference.convertNumToColString(c);
                        cell.setCellFormula("SUM(" + column + (firstDataRow + 1) + ":" + column + (rowIndex - 1) + ")");
                    }
                } else {
                    cell.setCellStyle(styles.totalText());
                    if (c == 0) {
                        cell.setCellValue("Tổng cộng");
                    }
                }
            }
        }
        return rowIndex;
    }

    private static void writeCell(Cell cell, Object value, Styles styles, boolean bordered) {
        if (isNumber(value)) {
            BigDecimal decimal = new BigDecimal(value.toString());
            cell.setCellValue(decimal.doubleValue());
            boolean fractional = value instanceof BigDecimal b && b.scale() > 0;
            cell.setCellStyle(fractional ? styles.decimal() : styles.integer());
        } else {
            cell.setCellValue(display(value));
            if (bordered) {
                cell.setCellStyle(styles.text());
            }
        }
    }

    /** Đặt độ rộng cột theo nội dung dài nhất của các dòng bảng (không phụ thuộc font hệ thống). */
    private static void fitColumns(Sheet sheet) {
        Map<Integer, Integer> max = new LinkedHashMap<>();
        for (Row row : sheet) {
            if (row.getLastCellNum() <= 1) {
                continue; // dòng tiêu đề chỉ có một ô, không dùng để tính độ rộng
            }
            for (Cell cell : row) {
                String text = switch (cell.getCellType()) {
                    case NUMERIC -> display(BigDecimal.valueOf(cell.getNumericCellValue()));
                    case STRING -> cell.getStringCellValue();
                    default -> "000.000.000";
                };
                max.merge(cell.getColumnIndex(), text.length(), Math::max);
            }
        }
        max.forEach((column, length) -> sheet.setColumnWidth(column, Math.min(Math.max(length + 3, 8), 60) * 256));
    }

    // =====================================================================
    // PDF
    // =====================================================================

    private void loadFonts() {
        if (regularFont != null) {
            return;
        }
        synchronized (this) {
            if (regularFont != null) {
                return;
            }
            for (String[] candidate : FONT_CANDIDATES) {
                ClassPathResource regular = new ClassPathResource(candidate[0]);
                ClassPathResource bold = new ClassPathResource(candidate[1]);
                if (!regular.exists() || !bold.exists()) {
                    continue;
                }
                try (InputStream r = regular.getInputStream(); InputStream b = bold.getInputStream()) {
                    boldFont = BaseFont.createFont(candidate[1], BaseFont.IDENTITY_H, BaseFont.EMBEDDED,
                            true, b.readAllBytes(), null);
                    regularFont = BaseFont.createFont(candidate[0], BaseFont.IDENTITY_H, BaseFont.EMBEDDED,
                            true, r.readAllBytes(), null);
                    return;
                } catch (IOException | RuntimeException e) {
                    throw new IllegalStateException("Không nạp được font tiếng Việt cho PDF: " + candidate[0], e);
                }
            }
            throw new IllegalStateException("Không tìm thấy font TTF tiếng Việt để nhúng vào PDF");
        }
    }

    private byte[] pdf(ReportDocument report) throws IOException {
        loadFonts();
        Font normal = new Font(regularFont, 9.5f);
        Font bold = new Font(boldFont, 9.5f);
        Font title = new Font(boldFont, 14f);
        Font small = new Font(regularFont, 8f);
        Font warning = new Font(boldFont, 10f, Font.NORMAL, new Color(180, 40, 40));

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Rectangle pageSize = report.landscape ? PageSize.A4.rotate() : PageSize.A4;
        Document pdf = new Document(pageSize, 36, 36, 40, 48);
        PdfWriter writer = PdfWriter.getInstance(pdf, out);
        writer.setPageEvent(new PageDecorator(report, regularFont, boldFont));
        pdf.open();

        if (report.nationalHeader) {
            pdf.add(centered("CỘNG HÒA XÃ HỘI CHỦ NGHĨA VIỆT NAM", bold));
            pdf.add(centered("Độc lập – Tự do – Hạnh phúc", bold));
            pdf.add(centered("———————", normal));
        }
        pdf.add(new Paragraph(report.organization, bold));
        if (report.documentNumber != null) {
            pdf.add(new Paragraph("Số: " + report.documentNumber, normal));
        }
        if (report.headerWarning != null) {
            pdf.add(new Paragraph(report.headerWarning, warning));
        }
        Paragraph heading = centered(report.title, title);
        heading.setSpacingBefore(8);
        pdf.add(heading);
        for (String subtitle : report.subtitles) {
            pdf.add(centered(subtitle, normal));
        }

        pdfBlocks(pdf, report.blocks, report, normal, bold);

        if (!report.signatures.isEmpty()) {
            PdfPTable signatures = new PdfPTable(report.signatures.size());
            signatures.setWidthPercentage(100);
            signatures.setSpacingBefore(24);
            signatures.setKeepTogether(true);
            for (String name : report.signatures) {
                PdfPCell cell = new PdfPCell();
                cell.setBorder(Rectangle.NO_BORDER);
                cell.addElement(centered(name, bold));
                cell.addElement(centered("(Ký, ghi rõ họ tên)", small));
                cell.setFixedHeight(90);
                signatures.addCell(cell);
            }
            pdf.add(signatures);
        }
        if (!report.appendix.isEmpty()) {
            pdf.newPage();
            pdfBlocks(pdf, report.appendix, report, normal, bold);
        }
        pdf.close();
        return out.toByteArray();
    }

    private static void pdfBlocks(Document pdf, List<ReportDocument.Block> blocks, ReportDocument report,
                                  Font normal, Font bold) {
        for (ReportDocument.Block block : blocks) {
            if (block instanceof ReportDocument.Text text) {
                Paragraph paragraph = new Paragraph(text.content(), text.bold() ? bold : normal);
                paragraph.setSpacingBefore(6);
                if (text.centered()) {
                    paragraph.setAlignment(Element.ALIGN_CENTER);
                }
                pdf.add(paragraph);
            } else if (block instanceof ReportDocument.Fields fields) {
                if (fields.heading() != null) {
                    Paragraph paragraph = new Paragraph(fields.heading(), bold);
                    paragraph.setSpacingBefore(8);
                    pdf.add(paragraph);
                }
                PdfPTable table = new PdfPTable(new float[]{2f, 3f});
                table.setWidthPercentage(report.landscape ? 60 : 100);
                table.setHorizontalAlignment(Element.ALIGN_LEFT);
                table.setSpacingBefore(4);
                for (Object[] pair : fields.pairs()) {
                    table.addCell(plainCell(display(pair[0]), normal));
                    table.addCell(plainCell(display(pair.length > 1 ? pair[1] : null), bold));
                }
                pdf.add(table);
            } else if (block instanceof ReportDocument.Table table) {
                pdf.add(pdfTable(table, normal, bold));
            }
        }
    }

    private static Paragraph centered(String text, Font font) {
        Paragraph paragraph = new Paragraph(text, font);
        paragraph.setAlignment(Element.ALIGN_CENTER);
        return paragraph;
    }

    private static PdfPCell plainCell(String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setPadding(2.5f);
        return cell;
    }

    /** Bảng có dòng tiêu đề lặp lại ở mỗi trang và dòng tổng cộng (nếu có). */
    private static PdfPTable pdfTable(ReportDocument.Table source, Font normal, Font bold) {
        int columns = source.headers().size();
        float[] widths = new float[columns];
        for (int c = 0; c < columns; c++) {
            int length = source.headers().get(c).length();
            for (int r = 0; r < Math.min(source.rows().size(), 200); r++) {
                List<Object> row = source.rows().get(r);
                length = Math.max(length, display(c < row.size() ? row.get(c) : null).length());
            }
            widths[c] = Math.min(Math.max(length, 5), 32);
        }
        PdfPTable table = new PdfPTable(widths);
        table.setWidthPercentage(100);
        table.setSpacingBefore(8);
        table.setHeaderRows(source.heading() == null ? 1 : 2);

        if (source.heading() != null) {
            PdfPCell caption = new PdfPCell(new Phrase(source.heading(), bold));
            caption.setColspan(columns);
            caption.setBorder(Rectangle.NO_BORDER);
            caption.setPaddingBottom(4);
            table.addCell(caption);
        }
        for (String header : source.headers()) {
            PdfPCell cell = new PdfPCell(new Phrase(header, bold));
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            cell.setBackgroundColor(new Color(232, 238, 247));
            cell.setPadding(4);
            table.addCell(cell);
        }
        for (List<Object> row : source.rows()) {
            for (int c = 0; c < columns; c++) {
                Object value = c < row.size() ? row.get(c) : null;
                table.addCell(dataCell(display(value), normal, isNumber(value)));
            }
        }
        if (!source.sumColumns().isEmpty()) {
            for (int c = 0; c < columns; c++) {
                if (source.sumColumns().contains(c)) {
                    table.addCell(dataCell(display(columnSum(source, c)), bold, true));
                } else {
                    table.addCell(dataCell(c == 0 ? "Tổng cộng" : "", bold, false));
                }
            }
        }
        return table;
    }

    private static PdfPCell dataCell(String text, Font font, boolean number) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setPadding(3.5f);
        cell.setHorizontalAlignment(number ? Element.ALIGN_RIGHT : Element.ALIGN_LEFT);
        return cell;
    }

    /** Chân trang "Trang x/y", ghi chú chân trang và chữ chìm chéo trên mọi trang. */
    private static final class PageDecorator extends PdfPageEventHelper {

        private final ReportDocument report;
        private final BaseFont regular;
        private final BaseFont bold;
        private PdfTemplate totalPages;

        private PageDecorator(ReportDocument report, BaseFont regular, BaseFont bold) {
            this.report = report;
            this.regular = regular;
            this.bold = bold;
        }

        @Override
        public void onOpenDocument(PdfWriter writer, Document document) {
            totalPages = writer.getDirectContent().createTemplate(40, 12);
        }

        @Override
        public void onEndPage(PdfWriter writer, Document document) {
            Rectangle page = document.getPageSize();
            PdfContentByte canvas = writer.getDirectContent();

            String label = "Trang " + writer.getPageNumber() + "/";
            float labelWidth = regular.getWidthPoint(label, 8);
            float x = page.getRight() - 36 - 40 - labelWidth;
            canvas.beginText();
            canvas.setFontAndSize(regular, 8);
            canvas.setTextMatrix(x, 24);
            canvas.showText(label);
            canvas.endText();
            canvas.addTemplate(totalPages, x + labelWidth, 24);

            if (report.footerNote != null) {
                ColumnText.showTextAligned(canvas, Element.ALIGN_LEFT,
                        new Phrase(report.footerNote, new Font(regular, 7.5f)), 36, 24, 0);
            }
            if (report.watermark != null) {
                PdfContentByte under = writer.getDirectContentUnder();
                PdfGState state = new PdfGState();
                state.setFillOpacity(0.18f);
                under.saveState();
                under.setGState(state);
                ColumnText.showTextAligned(under, Element.ALIGN_CENTER,
                        new Phrase(report.watermark, new Font(bold, 84, Font.NORMAL, new Color(200, 30, 30))),
                        page.getWidth() / 2, page.getHeight() / 2, 35);
                under.restoreState();
            }
        }

        @Override
        public void onCloseDocument(PdfWriter writer, Document document) {
            totalPages.beginText();
            totalPages.setFontAndSize(regular, 8);
            totalPages.setTextMatrix(0, 0);
            totalPages.showText(String.valueOf(writer.getPageNumber() - 1));
            totalPages.endText();
        }
    }

    // =====================================================================
    // DOCX
    // =====================================================================

    private byte[] docx(ReportDocument report) throws IOException {
        try (XWPFDocument docx = new XWPFDocument(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            if (report.watermark != null) {
                XWPFHeaderFooterPolicy policy = docx.createHeaderFooterPolicy();
                policy.createWatermark(report.watermark);
            }
            if (report.footerNote != null) {
                XWPFParagraph footer = docx.createFooter(HeaderFooterType.DEFAULT).createParagraph();
                run(footer, report.footerNote, false, 8);
            }
            if (report.nationalHeader) {
                paragraph(docx, "CỘNG HÒA XÃ HỘI CHỦ NGHĨA VIỆT NAM", true, true, 12);
                paragraph(docx, "Độc lập – Tự do – Hạnh phúc", true, true, 12);
                paragraph(docx, "———————", false, true, 12);
            }
            paragraph(docx, report.organization, true, false, 11);
            if (report.documentNumber != null) {
                paragraph(docx, "Số: " + report.documentNumber, false, false, 11);
            }
            if (report.headerWarning != null) {
                paragraph(docx, report.headerWarning, true, false, 11);
            }
            paragraph(docx, report.title, true, true, 15);
            for (String subtitle : report.subtitles) {
                paragraph(docx, subtitle, false, true, 11);
            }

            docxBlocks(docx, report.blocks);

            if (!report.signatures.isEmpty()) {
                docx.createParagraph();
                XWPFTable signatures = docx.createTable(2, report.signatures.size());
                signatures.setWidth("100%");
                signatures.removeBorders();
                for (int i = 0; i < report.signatures.size(); i++) {
                    cellText(signatures.getRow(0).getCell(i), report.signatures.get(i), true, true);
                    cellText(signatures.getRow(1).getCell(i), "(Ký, ghi rõ họ tên)", false, true);
                }
            }
            docxBlocks(docx, report.appendix);
            docx.write(out);
            return out.toByteArray();
        }
    }

    private static void docxBlocks(XWPFDocument docx, List<ReportDocument.Block> blocks) {
        for (ReportDocument.Block block : blocks) {
            if (block instanceof ReportDocument.Text text) {
                paragraph(docx, text.content(), text.bold(), text.centered(), 12);
            } else if (block instanceof ReportDocument.Fields fields) {
                if (fields.heading() != null) {
                    paragraph(docx, fields.heading(), true, false, 12);
                }
                for (Object[] pair : fields.pairs()) {
                    XWPFParagraph paragraph = docx.createParagraph();
                    run(paragraph, display(pair[0]) + ": ", false, 12);
                    run(paragraph, display(pair.length > 1 ? pair[1] : null), true, 12);
                }
            } else if (block instanceof ReportDocument.Table table) {
                if (table.heading() != null) {
                    paragraph(docx, table.heading(), true, false, 12);
                }
                docxTable(docx, table);
            }
        }
    }

    private static void docxTable(XWPFDocument docx, ReportDocument.Table source) {
        int columns = source.headers().size();
        List<List<Object>> rows = new ArrayList<>(source.rows());
        boolean hasTotal = !source.sumColumns().isEmpty();
        XWPFTable table = docx.createTable(rows.size() + 1 + (hasTotal ? 1 : 0), columns);
        table.setWidth("100%");
        for (int c = 0; c < columns; c++) {
            cellText(table.getRow(0).getCell(c), source.headers().get(c), true, true);
        }
        for (int r = 0; r < rows.size(); r++) {
            for (int c = 0; c < columns; c++) {
                Object value = c < rows.get(r).size() ? rows.get(r).get(c) : null;
                cellText(table.getRow(r + 1).getCell(c), display(value), false, false);
            }
        }
        if (hasTotal) {
            for (int c = 0; c < columns; c++) {
                String text = source.sumColumns().contains(c)
                        ? display(columnSum(source, c))
                        : c == 0 ? "Tổng cộng" : "";
                cellText(table.getRow(rows.size() + 1).getCell(c), text, true, false);
            }
        }
    }

    private static void cellText(XWPFTableCell cell, String text, boolean bold, boolean centered) {
        XWPFParagraph paragraph = cell.getParagraphs().isEmpty() ? cell.addParagraph() : cell.getParagraphs().get(0);
        if (centered) {
            paragraph.setAlignment(ParagraphAlignment.CENTER);
        }
        run(paragraph, text, bold, 11);
    }

    private static void paragraph(XWPFDocument docx, String text, boolean bold, boolean centered, int size) {
        XWPFParagraph paragraph = docx.createParagraph();
        if (centered) {
            paragraph.setAlignment(ParagraphAlignment.CENTER);
        }
        run(paragraph, text, bold, size);
    }

    private static void run(XWPFParagraph paragraph, String text, boolean bold, int size) {
        XWPFRun run = paragraph.createRun();
        run.setFontFamily("Times New Roman");
        run.setFontSize(size);
        run.setBold(bold);
        run.setText(text == null ? "" : text);
    }
}
