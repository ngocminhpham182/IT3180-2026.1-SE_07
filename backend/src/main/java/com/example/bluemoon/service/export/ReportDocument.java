package com.example.bluemoon.service.export;

import java.util.ArrayList;
import java.util.List;

/**
 * Mô tả nội dung một báo cáo độc lập với định dạng file. {@link ExportService} dựng cùng một
 * {@code ReportDocument} thành XLSX, PDF hoặc DOCX nên số liệu trên các định dạng luôn giống nhau.
 */
public final class ReportDocument {

    public String organization = "BAN QUẢN TRỊ CHUNG CƯ BLUEMOON";
    /** In quốc hiệu, tiêu ngữ ở đầu trang (biên bản giao nhận). */
    public boolean nationalHeader;
    /** Số văn bản, ví dụ mã biên bản. */
    public String documentNumber;
    public String title;
    public final List<String> subtitles = new ArrayList<>();
    public final List<Block> blocks = new ArrayList<>();
    /** Phụ lục in sau khối ký (ví dụ danh sách đóng góp kèm biên bản). */
    public final List<Block> appendix = new ArrayList<>();
    /** Tên các khối ký ở cuối báo cáo. */
    public List<String> signatures = List.of();
    /** Ghi chú in ở chân mỗi trang PDF (ví dụ cảnh báo dữ liệu cá nhân). */
    public String footerNote;
    /** Chữ chìm chéo trang: "BẢN NHÁP", "ĐÃ HỦY". */
    public String watermark;
    /** Dòng cảnh báo in ngay đầu tài liệu. */
    public String headerWarning;
    public boolean landscape = true;

    public sealed interface Block permits Text, Fields, Table {
    }

    /** Một đoạn văn. */
    public record Text(String content, boolean bold, boolean centered) implements Block {
    }

    /** Danh sách cặp nhãn – giá trị (khối tổng quan). */
    public record Fields(String heading, List<Object[]> pairs) implements Block {
    }

    /**
     * Một bảng số liệu.
     *
     * @param sheetName  tên sheet riêng trong file Excel; {@code null} thì nằm ở sheet tổng hợp
     * @param sumColumns chỉ số các cột được cộng ở dòng "Tổng cộng" (rỗng: không có dòng tổng)
     */
    public record Table(
            String heading,
            String sheetName,
            List<String> headers,
            List<List<Object>> rows,
            List<Integer> sumColumns
    ) implements Block {
    }

    public ReportDocument text(String content) {
        blocks.add(new Text(content, false, false));
        return this;
    }

    public ReportDocument boldText(String content) {
        blocks.add(new Text(content, true, false));
        return this;
    }

    public ReportDocument fields(String heading, List<Object[]> pairs) {
        blocks.add(new Fields(heading, pairs));
        return this;
    }

    public ReportDocument table(
            String heading,
            String sheetName,
            List<String> headers,
            List<List<Object>> rows,
            List<Integer> sumColumns
    ) {
        blocks.add(new Table(heading, sheetName, headers, rows, sumColumns));
        return this;
    }

    /** Tổng số dòng chi tiết của mọi bảng (để kiểm tra giới hạn kích thước file). */
    public int rowCount() {
        int count = 0;
        for (List<Block> part : List.of(blocks, appendix)) {
            for (Block block : part) {
                if (block instanceof Table table) {
                    count += table.rows().size();
                }
            }
        }
        return count;
    }
}
