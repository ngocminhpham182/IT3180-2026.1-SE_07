package com.example.bluemoon.service;

import com.example.bluemoon.dto.UtilityChargeBatchRequest;
import com.example.bluemoon.exception.ApiBusinessException;
import com.example.bluemoon.exception.AppValidationException;
import com.example.bluemoon.exception.HouseholdInactiveException;
import com.example.bluemoon.exception.UtilityRateNotConfiguredException;
import com.example.bluemoon.model.AppUser;
import com.example.bluemoon.model.enums.ExportFormat;
import com.example.bluemoon.model.enums.UtilityInputMode;
import com.example.bluemoon.model.enums.UtilityServiceType;
import com.example.bluemoon.service.export.ExportFile;
import com.example.bluemoon.support.Db;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** US-29: file Excel mẫu và import khoản thu hộ theo thông báo của nhà cung cấp. */
@Service
@RequiredArgsConstructor
public class UtilityImportService {

    static final long MAX_FILE_SIZE = 5L * 1024 * 1024;

    private final Db db;
    private final UtilityChargeService chargeService;

    /** Cột nhập liệu theo cách nhập của dịch vụ. */
    static List<String> inputColumns(UtilityInputMode mode) {
        return switch (mode) {
            case FIXED_AMOUNT -> List.of("amount");
            case METER_READING -> List.of("previousIndex", "currentIndex");
            case QUANTITY -> List.of("quantity");
        };
    }

    /** File mẫu đã điền sẵn các hộ ACTIVE (và chỉ số kỳ trước nếu nhập theo công tơ). */
    @Transactional(readOnly = true)
    public ExportFile template(Long periodId, UtilityServiceType serviceType) {
        if (serviceType == null) {
            throw new AppValidationException(Map.of("serviceType", "Vui lòng chọn loại dịch vụ"));
        }
        Map<String, Object> period = chargeService.loadPeriod(periodId, false);
        Map<String, Object> rate = chargeService.findRate(serviceType)
                .orElseThrow(() -> new UtilityRateNotConfiguredException(
                        "Chưa cấu hình dịch vụ thu hộ này", Map.of("serviceType", serviceType.name())));
        UtilityInputMode mode = UtilityInputMode.valueOf((String) rate.get("inputMode"));

        List<Map<String, Object>> households = db.list("""
                SELECT h.id AS "id", h.household_code AS "householdCode", a.apartment_no AS "apartmentNo",
                       %s AS "headFullName"
                FROM household h
                LEFT JOIN apartment a ON a.id = h.apartment_id
                WHERE h.status = 'ACTIVE'
                ORDER BY h.household_code, h.id
                """.formatted(UtilityChargeService.HEAD_NAME_SQL), Map.of());

        List<String> columns = new ArrayList<>(List.of("householdCode", "apartmentNo", "headFullName"));
        columns.addAll(inputColumns(mode));
        columns.addAll(List.of("providerReference", "note"));

        UtilityChargeService.Context ctx =
                new UtilityChargeService.Context(period, rate, serviceType, null);

        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("NhapLieu");
            CellStyle headerStyle = workbook.createCellStyle();
            Font bold = workbook.createFont();
            bold.setBold(true);
            headerStyle.setFont(bold);

            Row header = sheet.createRow(0);
            for (int i = 0; i < columns.size(); i++) {
                Cell cell = header.createCell(i);
                cell.setCellValue(columns.get(i));
                cell.setCellStyle(headerStyle);
                sheet.setColumnWidth(i, 20 * 256);
            }
            sheet.createFreezePane(0, 1);

            int rowIndex = 1;
            for (Map<String, Object> household : households) {
                Row row = sheet.createRow(rowIndex++);
                row.createCell(0).setCellValue((String) household.get("householdCode"));
                row.createCell(1).setCellValue((String) household.get("apartmentNo"));
                if (household.get("headFullName") != null) {
                    row.createCell(2).setCellValue((String) household.get("headFullName"));
                }
                if (mode == UtilityInputMode.METER_READING) {
                    BigDecimal previous =
                            chargeService.suggestedPreviousIndex(ctx, Db.longValue(household.get("id")));
                    if (previous != null) {
                        row.createCell(3).setCellValue(previous.doubleValue());
                    }
                }
            }
            workbook.write(out);
            String filename = "MauNhap_" + serviceType.name() + "_" + period.get("code") + ".xlsx";
            return new ExportFile(out.toByteArray(), filename, ExportFormat.XLSX, null, null);
        } catch (IOException e) {
            throw new IllegalStateException("Không tạo được file mẫu", e);
        }
    }

    /**
     * Import từ file Excel: dòng lỗi bị bỏ qua và báo lại, dòng hợp lệ được lưu và cộng vào phần thu
     * của hộ (trừ khi {@code dryRun}). Trạng thái kỳ được kiểm tra trước khi đọc file (AC3).
     */
    @Transactional
    public Map<String, Object> importFile(
            Long periodId,
            MultipartFile file,
            UtilityServiceType serviceType,
            boolean dryRun,
            AppUser currentUser
    ) {
        if (serviceType == null) {
            throw new AppValidationException(Map.of("serviceType", "Vui lòng chọn loại dịch vụ"));
        }
        UtilityChargeService.Context ctx = chargeService.openContext(periodId, serviceType, currentUser);
        UtilityInputMode mode = UtilityInputMode.valueOf((String) ctx.rate().get("inputMode"));

        if (file == null || file.isEmpty()) {
            throw fileError("Vui lòng chọn file Excel (.xlsx)");
        }
        String name = file.getOriginalFilename();
        if (name == null || !name.toLowerCase().endsWith(".xlsx")) {
            throw fileError("Chỉ hỗ trợ file Excel định dạng .xlsx");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw fileError("Dung lượng file tối đa 5 MB");
        }

        List<Map<String, Object>> rowErrors = new ArrayList<>();
        int total = 0;
        int success = 0;

        try (Workbook workbook = open(file)) {
            Sheet sheet = workbook.getNumberOfSheets() == 0 ? null : workbook.getSheetAt(0);
            Row header = sheet == null ? null : sheet.getRow(sheet.getFirstRowNum());
            if (header == null) {
                throw fileError("File không có dòng tiêu đề");
            }
            DataFormatter formatter = new DataFormatter();
            Map<String, Integer> columnIndex = new LinkedHashMap<>();
            for (Cell cell : header) {
                columnIndex.put(formatter.formatCellValue(cell).trim().toLowerCase(), cell.getColumnIndex());
            }
            List<String> required = new ArrayList<>(List.of("householdCode"));
            required.addAll(inputColumns(mode));
            if (mode == UtilityInputMode.METER_READING) {
                required.remove("previousIndex");
            }
            for (String column : required) {
                if (!columnIndex.containsKey(column.toLowerCase())) {
                    throw fileError("File thiếu cột " + column);
                }
            }

            Set<String> seenCodes = new HashSet<>();
            for (int r = sheet.getFirstRowNum() + 1; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null) {
                    continue;
                }
                String code = text(row, columnIndex.get("householdcode"), formatter);
                Object amount = value(row, columnIndex.get("amount"), formatter);
                Object quantity = value(row, columnIndex.get("quantity"), formatter);
                Object previousIndex = value(row, columnIndex.get("previousindex"), formatter);
                Object currentIndex = value(row, columnIndex.get("currentindex"), formatter);

                // Dòng chưa điền số liệu (file mẫu liệt kê sẵn mọi hộ) không tính là dòng import.
                boolean noInput = switch (mode) {
                    case FIXED_AMOUNT -> amount == null;
                    case METER_READING -> currentIndex == null;
                    case QUANTITY -> quantity == null;
                };
                if (code == null || noInput) {
                    if (code == null && !noInput) {
                        total++;
                        rowErrors.add(rowError(r + 1, null, "householdCode", "Thiếu mã hộ"));
                    }
                    continue;
                }
                total++;
                int rowNumber = r + 1;

                if (!seenCodes.add(code.toLowerCase())) {
                    rowErrors.add(rowError(rowNumber, code, "householdCode", "Mã hộ bị trùng trong file"));
                    continue;
                }
                Map<String, Object> household = db.one("""
                        SELECT id AS "id" FROM household
                        WHERE LOWER(household_code) = :code
                        ORDER BY CASE WHEN status = 'ACTIVE' THEN 0 ELSE 1 END, id
                        LIMIT 1
                        """, Map.of("code", code.toLowerCase())).orElse(null);
                if (household == null) {
                    rowErrors.add(rowError(rowNumber, code, "householdCode", "Mã hộ không tồn tại"));
                    continue;
                }

                UtilityChargeBatchRequest.Item item = new UtilityChargeBatchRequest.Item(
                        Db.longValue(household.get("id")),
                        amount,
                        quantity,
                        previousIndex,
                        currentIndex,
                        text(row, columnIndex.get("providerreference"), formatter),
                        text(row, columnIndex.get("note"), formatter),
                        null
                );

                Map<String, String> errors = new LinkedHashMap<>();
                try {
                    UtilityChargeService.Computed computed = chargeService.compute(ctx, item, "", errors, false);
                    if (computed == null) {
                        Map.Entry<String, String> first = errors.entrySet().iterator().next();
                        rowErrors.add(rowError(rowNumber, code, first.getKey(), first.getValue()));
                        continue;
                    }
                    if (!dryRun) {
                        chargeService.persist(ctx, computed);
                    }
                    success++;
                } catch (HouseholdInactiveException e) {
                    rowErrors.add(rowError(rowNumber, code, "householdCode", "Hộ gia đình đã ngừng hoạt động"));
                } catch (ApiBusinessException e) {
                    rowErrors.add(rowError(rowNumber, code, null, e.getMessage()));
                }
            }
        } catch (IOException e) {
            throw fileError("Không đọc được file Excel, vui lòng dùng file mẫu của hệ thống");
        }

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("dryRun", dryRun);
        data.put("serviceType", serviceType.name());
        data.put("totalRows", total);
        data.put("successCount", success);
        data.put("failedCount", rowErrors.size());
        data.put("errors", rowErrors);
        return data;
    }

    /** Mở file .xlsx; file hỏng hoặc sai định dạng được báo là lỗi dữ liệu (errors.file). */
    private static Workbook open(MultipartFile file) {
        try (InputStream in = file.getInputStream()) {
            return new XSSFWorkbook(in);
        } catch (IOException | RuntimeException e) {
            throw fileError("Không đọc được file Excel, vui lòng dùng file mẫu của hệ thống");
        }
    }

    private static Map<String, Object> rowError(int rowNumber, String householdCode, String field, String message) {
        Map<String, Object> error = new LinkedHashMap<>();
        error.put("rowNumber", rowNumber);
        error.put("householdCode", householdCode);
        error.put("field", field);
        error.put("message", message);
        return error;
    }

    private static AppValidationException fileError(String message) {
        return new AppValidationException(message, Map.of("file", message));
    }

    private static String text(Row row, Integer index, DataFormatter formatter) {
        if (index == null) {
            return null;
        }
        Cell cell = row.getCell(index);
        if (cell == null) {
            return null;
        }
        String value = formatter.formatCellValue(cell).trim();
        return value.isEmpty() ? null : value;
    }

    /** Ô số trả về BigDecimal; ô chữ trả về chuỗi để tầng kiểm tra báo "phải là số" (AC2). */
    private static Object value(Row row, Integer index, DataFormatter formatter) {
        if (index == null) {
            return null;
        }
        Cell cell = row.getCell(index);
        if (cell == null) {
            return null;
        }
        CellType type = cell.getCellType() == CellType.FORMULA ? cell.getCachedFormulaResultType() : cell.getCellType();
        if (type == CellType.NUMERIC) {
            return BigDecimal.valueOf(cell.getNumericCellValue());
        }
        String value = formatter.formatCellValue(cell).trim();
        return value.isEmpty() ? null : value;
    }
}
