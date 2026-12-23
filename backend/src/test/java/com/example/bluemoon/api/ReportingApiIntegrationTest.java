package com.example.bluemoon.api;

import com.example.bluemoon.config.TimeConfig;
import com.example.bluemoon.model.AppUser;
import com.example.bluemoon.repository.AppUserRepository;
import com.example.bluemoon.service.ResidencyExpiryService;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Kiểm thử tích hợp qua HTTP cho US-29, 33, 34, 35, 36, 37: đi qua SecurityConfig, controller,
 * service và SQL thật trên CSDL H2 trong bộ nhớ (chế độ tương thích PostgreSQL).
 */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:reporting;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.show-sql=false",
        // Script Flyway viết riêng cho PostgreSQL; trên H2 schema do Hibernate tạo.
        "spring.flyway.enabled=false",
        "jwt.secret=test-only-jwt-secret-key-with-at-least-32-bytes"
})
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ReportingApiIntegrationTest {

    @Autowired
    private WebApplicationContext context;
    @Autowired
    private JdbcTemplate jdbc;
    @Autowired
    private AppUserRepository users;
    @Autowired
    private ResidencyExpiryService residencyExpiry;

    private MockMvc mvc;
    private final LocalDate today = LocalDate.now(TimeConfig.BUSINESS_ZONE);
    private final LocalDate lastMonthStart = today.minusMonths(1).withDayOfMonth(1);
    private final LocalDate lastMonthEnd = lastMonthStart.plusMonths(1).minusDays(1);

    private long household1;
    private long household2;
    private long periodLastMonth;
    private long periodCurrent;
    private long periodClosed;
    private long electricityFee;
    private long campaignEnded;
    private long campaignOpen;
    private long campaignEmpty;

    @BeforeAll
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();

        for (String role : List.of("BQT", "ACCOUNTANT", "RESIDENT", "AUTHORITY")) {
            jdbc.update("INSERT INTO app_role (code, name) VALUES (?, ?)", role, role);
        }
        jdbc.update("""
                INSERT INTO apartment (apartment_no, floor, area, created_at, updated_at)
                VALUES ('A101', 1, 60, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
                       ('A201', 2, 80, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
                """);
        long apartment1 = id("SELECT id FROM apartment WHERE apartment_no = 'A101'");
        long apartment2 = id("SELECT id FROM apartment WHERE apartment_no = 'A201'");
        jdbc.update("""
                INSERT INTO household (household_code, apartment_id, status, created_at, updated_at)
                VALUES ('H001', ?, 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
                       ('H002', ?, 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
                """, apartment1, apartment2);
        household1 = id("SELECT id FROM household WHERE household_code = 'H001'");
        household2 = id("SELECT id FROM household WHERE household_code = 'H002'");

        resident(household1, "Nguyễn Văn An", today.minusYears(70), true, "RESIDING", null);
        resident(household1, "Nguyễn Bé Na", today.minusYears(3), false, "RESIDING", null);
        resident(household2, "Trần Thị Bình", today.minusYears(40), true, "TEMPORARILY_ABSENT", null);
        resident(household2, "Trần Văn Cũ", today.minusYears(45), false, "MOVED_OUT", today.minusMonths(6));
        long headOfHousehold1 = id("SELECT id FROM resident WHERE full_name = 'Nguyễn Văn An'");

        user("bqt", "Nguyễn Văn BQT", "BQT", null);
        user("accountant", "Trần Thị Kế Toán", "ACCOUNTANT", null);
        user("resident", "Nguyễn Văn An", "RESIDENT", headOfHousehold1);
        user("authority", "Công an phường", "AUTHORITY", null);
        long bqtId = id("SELECT id FROM app_user WHERE username = 'bqt'");

        jdbc.update("""
                INSERT INTO resident_movement (resident_id, movement_type, new_household_id, effective_date,
                                               start_date, end_date, note, recorded_by, recorded_at, is_initial)
                SELECT r.id, 'TEMPORARY_ABSENCE', r.household_id, ?, ?, ?, 'Đi công tác', ?, CURRENT_TIMESTAMP, FALSE
                FROM resident r WHERE r.full_name = 'Trần Thị Bình'
                """, lastMonthStart.plusDays(4), lastMonthStart.plusDays(4), today.plusMonths(1), bqtId);

        jdbc.update("""
                INSERT INTO fee_category (code, name, fee_kind, calculation_method, unit_price, billing_cycle,
                                          due_day, is_active, created_at, updated_at)
                VALUES ('PQL', 'Phí quản lý vận hành', 'MANDATORY', 'PER_AREA', 5000, 'MONTHLY', 25, TRUE,
                        CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
                       ('DIEN', 'Tiền điện (thu hộ)', 'MANDATORY', 'MANUAL', 0, 'MONTHLY', 25, TRUE,
                        CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
                """);
        long managementFee = id("SELECT id FROM fee_category WHERE code = 'PQL'");
        electricityFee = id("SELECT id FROM fee_category WHERE code = 'DIEN'");

        period("KY_LAST", "Kỳ thu tháng trước", lastMonthStart, lastMonthEnd, "OPEN");
        period("KY_NOW", "Kỳ thu tháng này", today.withDayOfMonth(1),
                today.withDayOfMonth(1).plusMonths(1).minusDays(1), "OPEN");
        period("KY_OLD", "Kỳ thu đã đóng", lastMonthStart.minusMonths(1), lastMonthStart.minusDays(1), "CLOSED");
        periodLastMonth = id("SELECT id FROM billing_period WHERE code = 'KY_LAST'");
        periodCurrent = id("SELECT id FROM billing_period WHERE code = 'KY_NOW'");
        periodClosed = id("SELECT id FROM billing_period WHERE code = 'KY_OLD'");

        // Kỳ tháng trước: hộ 1 nộp đủ 300.000, hộ 2 nộp 100.000 / 400.000 và đã quá hạn.
        LocalDate dueDate = lastMonthStart.plusDays(24);
        long receivable1 = receivable(household1, managementFee, periodLastMonth, 300_000, 300_000, "PAID", dueDate);
        long receivable2 = receivable(household2, managementFee, periodLastMonth, 400_000, 100_000,
                "PARTIALLY_PAID", dueDate);
        receipt("PT-0001", household1, 300_000, "CASH", lastMonthStart.plusDays(9), bqtId, receivable1);
        receipt("PT-0002", household2, 100_000, "TRANSFER", lastMonthStart.plusDays(11), bqtId, receivable2);

        campaign("QUY_DA_XONG", "Quỹ Vì Người Nghèo", today.minusDays(30), today.minusDays(1), bqtId);
        campaign("QUY_DANG_MO", "Quỹ Khuyến Học", today.minusDays(5), today.plusDays(20), bqtId);
        campaign("QUY_CHUA_CO", "Quỹ Trung Thu", today.minusDays(2), today.plusDays(20), bqtId);
        campaignEnded = id("SELECT id FROM donation_campaign WHERE code = 'QUY_DA_XONG'");
        campaignOpen = id("SELECT id FROM donation_campaign WHERE code = 'QUY_DANG_MO'");
        campaignEmpty = id("SELECT id FROM donation_campaign WHERE code = 'QUY_CHUA_CO'");
        donation(campaignEnded, household1, "Hộ ông Nguyễn Văn An", 500_000, today.minusDays(10), bqtId);
        donation(campaignEnded, null, "Nhà hảo tâm Lê Văn Tâm", 200_000, today.minusDays(8), bqtId);
        donation(campaignOpen, household2, "Hộ bà Trần Thị Bình", 100_000, today.minusDays(1), bqtId);
    }

    // =====================================================================
    // US-34: bảng điều khiển tổng quan thu phí
    // =====================================================================

    @Test
    @Order(10)
    void us34_overviewShowsPaidOutstandingAndRate() throws Exception {
        mvc.perform(get("/dashboard/fee-overview").param("billingPeriodId", "" + periodLastMonth).with(as("accountant")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.hasData").value(true))
                .andExpect(jsonPath("$.data.kpi.totalHouseholds").value(2))
                .andExpect(jsonPath("$.data.kpi.paidHouseholdsCount").value(1))
                .andExpect(jsonPath("$.data.kpi.partiallyPaidHouseholdsCount").value(1))
                .andExpect(jsonPath("$.data.kpi.overdueHouseholdsCount").value(1))
                .andExpect(jsonPath("$.data.kpi.totalAmountDue").value(700000))
                .andExpect(jsonPath("$.data.kpi.totalAmountPaid").value(400000))
                .andExpect(jsonPath("$.data.kpi.totalOutstandingAmount").value(300000))
                .andExpect(jsonPath("$.data.kpi.completionRate").value(57.1))
                .andExpect(jsonPath("$.data.byFeeCategory", hasSize(1)))
                .andExpect(jsonPath("$.data.debtAging.totalOutstanding").value(300000));
    }

    @Test
    @Order(11)
    void us34_periodWithoutDataReturnsZerosNotError() throws Exception {
        mvc.perform(get("/dashboard/fee-overview").param("billingPeriodId", "" + periodClosed).with(as("bqt")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Chưa có dữ liệu thu trong phạm vi đã chọn"))
                .andExpect(jsonPath("$.data.hasData").value(false))
                .andExpect(jsonPath("$.data.kpi.totalAmountDue").value(0))
                .andExpect(jsonPath("$.data.kpi.completionRate").value(0.0))
                .andExpect(jsonPath("$.data.byFeeCategory", hasSize(0)));
    }

    @Test
    @Order(12)
    void us34_residentAndAuthorityAreRejected() throws Exception {
        mvc.perform(get("/dashboard/fee-overview").with(as("resident")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"))
                .andExpect(jsonPath("$.message").value("Bạn không có quyền xem tổng quan thu phí toàn chung cư"));
        mvc.perform(get("/dashboard/top-debtors").with(as("authority"))).andExpect(status().isForbidden());
        mvc.perform(get("/dashboard/fee-overview")).andExpect(status().isUnauthorized());
    }

    @Test
    @Order(13)
    void us34_statisticsByMonthAndYearMatchSourceTotals() throws Exception {
        mvc.perform(get("/dashboard/fee-statistics").param("granularity", "MONTH")
                        .param("year", "" + lastMonthStart.getYear()).with(as("bqt")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items", hasSize(12)))
                .andExpect(jsonPath("$.data.items[" + (lastMonthStart.getMonthValue() - 1) + "].totalAmountPaid")
                        .value(400000))
                .andExpect(jsonPath("$.data.totals.totalAmountDue").value(700000));
        mvc.perform(get("/dashboard/fee-statistics").param("granularity", "YEAR").with(as("bqt")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items", hasSize(5)));
        mvc.perform(get("/dashboard/fee-statistics").with(as("bqt")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
        mvc.perform(get("/dashboard/top-debtors").with(as("accountant")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].householdCode").value("H002"))
                .andExpect(jsonPath("$.data[0].totalOutstanding").value(300000));
    }

    // =====================================================================
    // US-35: báo cáo thu phí, xuất Excel/PDF
    // =====================================================================

    @Test
    @Order(20)
    void us35_summaryReportReconcilesWithReceipts() throws Exception {
        mvc.perform(report("FEE_SUMMARY").with(as("accountant")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Lập báo cáo thu phí thành công"))
                .andExpect(jsonPath("$.data.summary.totalAmountDue").value(700000))
                .andExpect(jsonPath("$.data.summary.totalAmountPaid").value(400000))
                .andExpect(jsonPath("$.data.summary.totalOutstandingAmount").value(300000))
                .andExpect(jsonPath("$.data.reconciliation.receiptDetailTotal").value(400000))
                .andExpect(jsonPath("$.data.reconciliation.matched").value(true))
                .andExpect(jsonPath("$.data.rows.content[0].feeCategoryName").value("Phí quản lý vận hành"))
                .andExpect(jsonPath("$.data.rows.content[0].householdCount").value(2));
    }

    @Test
    @Order(21)
    void us35_otherReportTypesReconcile() throws Exception {
        mvc.perform(report("HOUSEHOLD_DETAIL").with(as("bqt")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.rows.totalElements").value(2))
                .andExpect(jsonPath("$.data.summary.paidHouseholdsCount").value(1))
                .andExpect(jsonPath("$.data.reconciliation.matched").value(true));
        mvc.perform(report("HOUSEHOLD_DETAIL").param("paymentStatus", "OVERDUE").with(as("bqt")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.rows.totalElements").value(1))
                .andExpect(jsonPath("$.data.rows.content[0].householdCode").value("H002"));
        mvc.perform(report("RECEIPT_LIST").with(as("bqt")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.summary.receiptCount").value(2))
                .andExpect(jsonPath("$.data.summary.totalCollected").value(400000))
                .andExpect(jsonPath("$.data.reconciliation.matched").value(true));
        mvc.perform(get("/reports/fee-collection").param("reportType", "DEBT_LIST").with(as("bqt")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.summary.debtorHouseholdsCount").value(1))
                .andExpect(jsonPath("$.data.summary.totalOutstanding").value(300000))
                .andExpect(jsonPath("$.data.rows.content[0].periods[0].billingPeriodCode").value("KY_LAST"))
                .andExpect(jsonPath("$.data.reconciliation.matched").value(true));
    }

    @Test
    @Order(22)
    void us35_invalidRangeAndForbiddenRoles() throws Exception {
        mvc.perform(get("/reports/fee-collection").param("fromDate", lastMonthEnd.toString())
                        .param("toDate", lastMonthStart.toString()).with(as("accountant")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Khoảng thời gian không hợp lệ, vui lòng chọn lại"))
                .andExpect(jsonPath("$.errors.fromDate").value("Ngày bắt đầu phải nhỏ hơn hoặc bằng ngày kết thúc"));
        mvc.perform(get("/reports/fee-collection").with(as("accountant")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Vui lòng chọn khoảng thời gian báo cáo"));
        mvc.perform(report("FEE_SUMMARY").with(as("resident")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Bạn không có quyền lập báo cáo thu phí"));
        // Khoảng thời gian không có kỳ thu nào: 200 với số liệu 0.
        mvc.perform(get("/reports/fee-collection").param("fromDate", "2020-01-01").param("toDate", "2020-01-31")
                        .with(as("accountant")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Không có dữ liệu thu phí trong khoảng thời gian đã chọn"))
                .andExpect(jsonPath("$.data.summary.totalAmountDue").value(0))
                .andExpect(jsonPath("$.data.rows.content", hasSize(0)));
    }

    @Test
    @Order(23)
    void us35_exportsExcelAndPdfAndLogsAccess() throws Exception {
        for (String type : List.of("FEE_SUMMARY", "HOUSEHOLD_DETAIL", "RECEIPT_LIST")) {
            byte[] xlsx = mvc.perform(report(type, "/export").param("format", "XLSX").with(as("accountant")))
                    .andExpect(status().isOk())
                    .andExpect(header().string("Content-Type",
                            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                    .andExpect(header().string("Content-Disposition", containsString(".xlsx")))
                    .andExpect(header().exists("X-Export-Id"))
                    .andReturn().getResponse().getContentAsByteArray();
            assertZip(xlsx);
            assertPdf(mvc.perform(report(type, "/export").param("format", "PDF").with(as("bqt")))
                    .andExpect(status().isOk())
                    .andExpect(header().string("Content-Type", "application/pdf"))
                    .andReturn().getResponse().getContentAsByteArray());
        }
        assertPdf(mvc.perform(get("/reports/fee-collection/export").param("reportType", "DEBT_LIST")
                        .param("format", "PDF").with(as("bqt")))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString("DanhSachNoDong_")))
                .andReturn().getResponse().getContentAsByteArray());
        mvc.perform(report("FEE_SUMMARY", "/export").param("format", "DOCX").with(as("bqt")))
                .andExpect(status().isBadRequest());
        mvc.perform(report("FEE_SUMMARY", "/export").with(as("bqt"))).andExpect(status().isBadRequest());
        assertThat(count("SELECT COUNT(*) FROM report_access_log WHERE report_code = 'FEE_FEE_SUMMARY' "
                + "AND action = 'EXPORT'")).isEqualTo(2);
    }

    // =====================================================================
    // US-36: thống kê đợt đóng góp và biên bản giao nhận
    // =====================================================================

    @Test
    @Order(30)
    void us36_statisticsSumRecordedDonations() throws Exception {
        mvc.perform(get("/donation-campaigns/" + campaignEnded + "/statistics").with(as("accountant")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalCollected").value(700000))
                .andExpect(jsonPath("$.data.donationCount").value(2))
                .andExpect(jsonPath("$.data.householdDonorCount").value(1))
                .andExpect(jsonPath("$.data.externalDonationCount").value(1))
                .andExpect(jsonPath("$.data.householdParticipationRate").value(50.0))
                .andExpect(jsonPath("$.data.ended").value(true))
                .andExpect(jsonPath("$.data.canExportHandover").value(true))
                .andExpect(jsonPath("$.data.availableToHandover").value(700000))
                .andExpect(jsonPath("$.data.byDate", hasSize(2)))
                .andExpect(jsonPath("$.data.topDonors[0].totalAmount").value(500000));
        mvc.perform(get("/donation-campaigns/" + campaignEmpty + "/statistics").with(as("bqt")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalCollected").value(0))
                .andExpect(jsonPath("$.data.householdDonorCount").value(0))
                .andExpect(jsonPath("$.data.canExportHandover").value(false))
                .andExpect(jsonPath("$.data.canExportDraft").value(false));
        mvc.perform(get("/donation-campaigns/" + campaignOpen + "/statistics").with(as("bqt")))
                .andExpect(jsonPath("$.data.ended").value(false))
                .andExpect(jsonPath("$.data.canExportDraft").value(true))
                .andExpect(jsonPath("$.data.warning", containsString("chưa kết thúc")));
        mvc.perform(get("/donation-campaigns/999999/statistics").with(as("bqt"))).andExpect(status().isNotFound());
        mvc.perform(get("/donation-campaigns/" + campaignEnded + "/statistics").with(as("resident")))
                .andExpect(status().isForbidden());
        assertZip(mvc.perform(get("/donation-campaigns/" + campaignEnded + "/statistics/export")
                        .param("format", "XLSX").with(as("accountant")))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString("ThongKeDongGop_QUY_DA_XONG_")))
                .andReturn().getResponse().getContentAsByteArray());
    }

    @Test
    @Order(31)
    void us36_noDonationsAndOpenCampaignCannotCreateOfficialHandover() throws Exception {
        mvc.perform(get("/donation-campaigns/" + campaignEmpty + "/handover-draft/export").param("format", "PDF")
                        .with(as("bqt")))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("NO_DONATIONS"));
        mvc.perform(post("/donation-campaigns/" + campaignEmpty + "/handovers").with(as("bqt"))
                        .contentType(MediaType.APPLICATION_JSON).content(handoverBody(100_000)))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("NO_DONATIONS"));
        mvc.perform(post("/donation-campaigns/" + campaignOpen + "/handovers").with(as("bqt"))
                        .contentType(MediaType.APPLICATION_JSON).content(handoverBody(100_000)))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("CAMPAIGN_NOT_ENDED"))
                .andExpect(jsonPath("$.details.draftAvailable").value(true));
        // Đợt còn mở vẫn xuất được bản nháp.
        assertPdf(mvc.perform(get("/donation-campaigns/" + campaignOpen + "/handover-draft/export")
                        .param("format", "PDF").with(as("bqt")))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Document-Status", "DRAFT"))
                .andExpect(header().string("Content-Disposition", containsString("BienBanGiaoNhan_NHAP_QUY_DANG_MO")))
                .andReturn().getResponse().getContentAsByteArray());
        mvc.perform(get("/donation-campaigns/" + campaignOpen + "/handover-draft/export").param("format", "PDF")
                        .with(as("accountant")))
                .andExpect(status().isForbidden());
    }

    @Test
    @Order(32)
    void us36_createExportAndCancelOfficialHandover() throws Exception {
        String base = "/donation-campaigns/" + campaignEnded + "/handovers";
        mvc.perform(post(base).with(as("bqt")).contentType(MediaType.APPLICATION_JSON).content(handoverBody(800_000)))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("HANDOVER_AMOUNT_EXCEEDED"))
                .andExpect(jsonPath("$.details.availableAmount").value(700000));
        mvc.perform(post(base).with(as("bqt")).contentType(MediaType.APPLICATION_JSON)
                        .content(handoverBody(700_000).replace("\"location\": \"Văn phòng BQT\"", "\"location\": \"\"")))
                .andExpect(status().isBadRequest());
        mvc.perform(post(base).with(as("accountant")).contentType(MediaType.APPLICATION_JSON)
                        .content(handoverBody(700_000)))
                .andExpect(status().isForbidden());

        mvc.perform(post(base).with(as("bqt")).contentType(MediaType.APPLICATION_JSON).content(handoverBody(700_000)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.code", startsWith("BBGN-")))
                .andExpect(jsonPath("$.data.amount").value(700000))
                .andExpect(jsonPath("$.data.amountInWords").value("Bảy trăm nghìn đồng"))
                .andExpect(jsonPath("$.data.receiver.organization").value("Ban Công tác Mặt trận"))
                .andExpect(jsonPath("$.data.witnesses[0].fullName").value("Trần Thị Kế Toán"))
                .andExpect(jsonPath("$.data.statsSnapshot.totalCollected").value(700000))
                .andExpect(jsonPath("$.data.statsSnapshot.remainingAfterHandover").value(0))
                .andExpect(jsonPath("$.data.status").value("ACTIVE"));
        long handoverId = id("SELECT id FROM donation_handover WHERE campaign_id = " + campaignEnded);

        // Đã giao hết: không lập thêm được.
        mvc.perform(post(base).with(as("bqt")).contentType(MediaType.APPLICATION_JSON).content(handoverBody(1_000)))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("HANDOVER_AMOUNT_EXCEEDED"));
        mvc.perform(get(base).with(as("accountant")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)));

        assertPdf(mvc.perform(get("/donation-handovers/" + handoverId + "/export").param("format", "PDF")
                        .with(as("accountant")))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Document-Status", "OFFICIAL"))
                .andExpect(header().string("Content-Disposition", containsString("BienBanGiaoNhan_BBGN-")))
                .andReturn().getResponse().getContentAsByteArray());
        assertZip(mvc.perform(get("/donation-handovers/" + handoverId + "/export").param("format", "DOCX")
                        .with(as("bqt")))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsByteArray());

        mvc.perform(patch("/donation-handovers/" + handoverId + "/cancel").with(as("bqt"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"reason\": \"Sai số tiền\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("CANCELLED"))
                .andExpect(jsonPath("$.data.cancelReason").value("Sai số tiền"));
        mvc.perform(patch("/donation-handovers/" + handoverId + "/cancel").with(as("bqt"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"reason\": \"Hủy lần nữa\"}"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("INVALID_STATUS_TRANSITION"));
        // Tiền của biên bản đã hủy được trả lại phần còn lại chưa giao.
        mvc.perform(get("/donation-campaigns/" + campaignEnded + "/statistics").with(as("bqt")))
                .andExpect(jsonPath("$.data.availableToHandover").value(700000));
        assertPdf(mvc.perform(get("/donation-handovers/" + handoverId + "/export").param("format", "PDF")
                        .with(as("bqt")))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsByteArray());
    }

    // =====================================================================
    // US-37: báo cáo dân cư cho cơ quan chức năng
    // =====================================================================

    @Test
    @Order(40)
    void us37_residenceSummaryByHouseholdAndFloor() throws Exception {
        mvc.perform(get("/authority/reports/residence").with(as("authority")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.detailLevel").value("SUMMARY"))
                .andExpect(jsonPath("$.data.accessLogId", nullValue()))
                .andExpect(jsonPath("$.data.summary.totalHouseholds").value(2))
                .andExpect(jsonPath("$.data.summary.totalResidents").value(3))
                .andExpect(jsonPath("$.data.summary.byResidencyStatus.RESIDING").value(2))
                .andExpect(jsonPath("$.data.summary.byResidencyStatus.TEMPORARILY_ABSENT").value(1))
                .andExpect(jsonPath("$.data.rows.content[0].householdCode").value("H001"))
                .andExpect(jsonPath("$.data.rows.content[0].totalResidents").value(2))
                // Mức tổng hợp không lộ thông tin cá nhân.
                .andExpect(jsonPath("$.data.rows.content[0].fullName").doesNotExist())
                .andExpect(jsonPath("$.data.rows.content[0].headFullName").doesNotExist());
        mvc.perform(get("/authority/reports/residence").param("groupBy", "FLOOR").with(as("bqt")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.groupBy").value("FLOOR"))
                .andExpect(jsonPath("$.data.rows.content", hasSize(2)))
                .andExpect(jsonPath("$.data.rows.content[1].floor").value(2))
                .andExpect(jsonPath("$.data.rows.content[1].temporarilyAbsentCount").value(1));
    }

    @Test
    @Order(41)
    void us37_unknownTargetForbiddenRolesAndFutureDate() throws Exception {
        mvc.perform(get("/authority/reports/residence").param("householdId", "999999").with(as("authority")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("Không có dữ liệu cư trú cho hộ/tầng đã chọn"));
        mvc.perform(get("/authority/reports/fire-safety").param("floor", "99").with(as("bqt")))
                .andExpect(status().isNotFound());
        mvc.perform(get("/authority/reports/residence").with(as("accountant"))).andExpect(status().isForbidden());
        mvc.perform(get("/authority/reports/residence").with(as("resident"))).andExpect(status().isForbidden());
        mvc.perform(get("/authority/reports/residence").param("asOfDate", today.plusDays(1).toString())
                        .with(as("authority")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.asOfDate").exists());
    }

    @Test
    @Order(42)
    void us37_personalDetailNeedsPurposeAndIsLogged() throws Exception {
        mvc.perform(get("/authority/reports/residence").param("detailLevel", "PERSONAL").with(as("bqt")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.purpose").value("Vui lòng nhập mục đích sử dụng dữ liệu"))
                .andExpect(jsonPath("$.errors.requestReference").exists());
        // Cơ quan chức năng không bắt buộc số văn bản, nhưng vẫn phải nêu mục đích.
        mvc.perform(get("/authority/reports/residence").param("detailLevel", "PERSONAL").with(as("authority")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.requestReference").doesNotExist());
        long before = count("SELECT COUNT(*) FROM report_access_log WHERE detail_level = 'PERSONAL'");

        mvc.perform(get("/authority/reports/residence").param("detailLevel", "PERSONAL")
                        .param("purpose", "Rà soát cư trú quý IV").with(as("authority")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.accessLogId", notNullValue()))
                .andExpect(jsonPath("$.data.rows.totalElements").value(3))
                .andExpect(jsonPath("$.data.rows.content[0].fullName").value("Nguyễn Văn An"))
                .andExpect(jsonPath("$.data.rows.content[0].isHead").value(true));
        assertPdf(mvc.perform(get("/authority/reports/residence/export").param("detailLevel", "PERSONAL")
                        .param("purpose", "Rà soát cư trú quý IV").param("requestReference", "CV-123/CAP")
                        .param("format", "PDF").with(as("bqt")))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString("BaoCaoCuTru_ChiTiet_")))
                .andReturn().getResponse().getContentAsByteArray());
        assertThat(count("SELECT COUNT(*) FROM report_access_log WHERE detail_level = 'PERSONAL'"))
                .isEqualTo(before + 2);
        assertThat(count("SELECT COUNT(*) FROM report_access_log WHERE action = 'EXPORT' "
                + "AND request_reference = 'CV-123/CAP'")).isEqualTo(1);
    }

    @Test
    @Order(43)
    void us37_movementsAndFireSafetyReports() throws Exception {
        mvc.perform(get("/authority/reports/movements").param("fromDate", lastMonthStart.toString())
                        .param("toDate", today.toString()).with(as("authority")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.summary.totalMovements").value(1))
                .andExpect(jsonPath("$.data.summary.byMovementType.TEMPORARY_ABSENCE").value(1))
                .andExpect(jsonPath("$.data.rows.content[0].floor").value(2))
                .andExpect(jsonPath("$.data.rows.content[0].temporaryAbsenceCount").value(1))
                .andExpect(jsonPath("$.data.rows.content[0].resident").doesNotExist());
        mvc.perform(get("/authority/reports/movements").param("fromDate", lastMonthStart.toString())
                        .param("toDate", today.toString()).param("detailLevel", "PERSONAL")
                        .param("purpose", "Kiểm tra tạm vắng").with(as("authority")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.rows.content[0].resident.fullName").value("Trần Thị Bình"))
                .andExpect(jsonPath("$.data.rows.content[0].note").value("Đi công tác"));
        mvc.perform(get("/authority/reports/movements").with(as("authority"))).andExpect(status().isBadRequest());

        mvc.perform(get("/authority/reports/fire-safety").with(as("bqt")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.summary.totalRegistered").value(3))
                .andExpect(jsonPath("$.data.summary.totalPresent").value(2))
                .andExpect(jsonPath("$.data.summary.occupiedApartments").value(1))
                .andExpect(jsonPath("$.data.summary.elderlyCount").value(1))
                .andExpect(jsonPath("$.data.summary.childrenCount").value(1))
                .andExpect(jsonPath("$.data.rows.content[0].presentCount").value(2))
                .andExpect(jsonPath("$.data.rows.content[0].contactPhone").doesNotExist());
        assertZip(mvc.perform(get("/authority/reports/fire-safety/export").param("format", "XLSX")
                        .with(as("authority")))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString("BaoCaoPCCC_")))
                .andReturn().getResponse().getContentAsByteArray());
        assertPdf(mvc.perform(get("/authority/reports/movements/export").param("fromDate", lastMonthStart.toString())
                        .param("toDate", today.toString()).param("format", "PDF").with(as("bqt")))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsByteArray());
    }

    @Test
    @Order(44)
    void residencyDashboardCountsStatusesAndRecentMovements() throws Exception {
        mvc.perform(get("/authority/reports/dashboard").with(as("authority")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalResidents").value(3))
                .andExpect(jsonPath("$.data.totalHouseholds").value(2))
                .andExpect(jsonPath("$.data.byResidencyStatus.RESIDING").value(2))
                .andExpect(jsonPath("$.data.byResidencyStatus.TEMPORARILY_ABSENT").value(1))
                .andExpect(jsonPath("$.data.byResidencyStatus.TEMPORARY_RESIDENCE").value(0))
                .andExpect(jsonPath("$.data.trend", hasSize(6)))
                .andExpect(jsonPath("$.data.trend[4].statusChanges").value(1))
                .andExpect(jsonPath("$.data.recentMovements[0].fullName").value("Trần Thị Bình"))
                .andExpect(jsonPath("$.data.recentMovements[0].apartmentNo").value("A201"))
                .andExpect(jsonPath("$.data.recentMovements[0].identityNumber").doesNotExist());
        mvc.perform(get("/authority/reports/dashboard").param("granularity", "QUARTER").with(as("bqt")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.trend", hasSize(4)));
        mvc.perform(get("/authority/reports/dashboard").param("granularity", "WEEK").with(as("bqt")))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/authority/reports/dashboard").with(as("resident"))).andExpect(status().isForbidden());
        mvc.perform(get("/authority/reports/dashboard").with(as("accountant"))).andExpect(status().isForbidden());
    }

    @Test
    @Order(45)
    void us03_us06_expiredTemporaryStatusesAreEndedEverywhere() throws Exception {
        long absent = temporary("Vắng Hết Hạn", "TEMPORARILY_ABSENT", "TEMPORARY_ABSENCE", today.minusDays(1), false);
        long guest = temporary("Khách Hết Hạn", "TEMPORARY_RESIDENCE", "TEMPORARY_RESIDENCE", today.minusDays(1), true);
        long member = temporary("Thành Viên Hết Hạn", "TEMPORARY_RESIDENCE", "TEMPORARY_RESIDENCE",
                today.minusDays(1), false);
        long lastDay = temporary("Khách Ngày Cuối", "TEMPORARY_RESIDENCE", "TEMPORARY_RESIDENCE", today, true);
        try {
            assertThat(residencyExpiry.endExpiredStatuses()).isEqualTo(3);
            assertThat(residencyExpiry.endExpiredStatuses()).isZero();

            for (long id : List.of(absent, member)) {
                mvc.perform(get("/residents/" + id).with(as("bqt")))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.data.residencyStatus").value("RESIDING"))
                        .andExpect(jsonPath("$.data.statusUntil", nullValue()))
                        .andExpect(jsonPath("$.data.statusExpired").value(false));
            }
            mvc.perform(get("/residents/" + guest).with(as("bqt")))
                    .andExpect(jsonPath("$.data.residencyStatus").value("MOVED_OUT"))
                    .andExpect(jsonPath("$.data.moveOutDate").value(today.minusDays(1).toString()));
            mvc.perform(get("/residents/" + lastDay).with(as("bqt")))
                    .andExpect(jsonPath("$.data.residencyStatus").value("TEMPORARY_RESIDENCE"));

            // Danh sách, số người của hộ và thống kê cùng theo trạng thái mới (hộ 1 có sẵn 2 người).
            mvc.perform(get("/households/" + household1 + "/residents").with(as("bqt")))
                    .andExpect(jsonPath("$.data", hasSize(5)));
            mvc.perform(get("/authority/residence/verify").param("keyword", "H001")
                            .param("searchType", "HOUSEHOLD_CODE").with(as("authority")))
                    .andExpect(jsonPath("$.data.households[0].residentCount").value(5))
                    .andExpect(jsonPath("$.data.households[0].presentCount").value(5));
            mvc.perform(get("/authority/reports/dashboard").with(as("authority")))
                    .andExpect(jsonPath("$.data.byResidencyStatus.RESIDING").value(4))
                    .andExpect(jsonPath("$.data.byResidencyStatus.TEMPORARY_RESIDENCE").value(1))
                    .andExpect(jsonPath("$.data.byResidencyStatus.TEMPORARILY_ABSENT").value(1));

            // Báo cáo lùi về ngày cuối của thời hạn vẫn thấy đúng tình trạng lúc đó.
            mvc.perform(get("/authority/reports/residence").param("householdId", String.valueOf(household1))
                            .param("asOfDate", today.minusDays(1).toString()).with(as("authority")))
                    .andExpect(jsonPath("$.data.summary.byResidencyStatus.TEMPORARY_RESIDENCE").value(3))
                    .andExpect(jsonPath("$.data.summary.byResidencyStatus.TEMPORARILY_ABSENT").value(1));
        } finally {
            for (long id : List.of(absent, guest, member, lastDay)) {
                jdbc.update("DELETE FROM resident_movement WHERE resident_id = ?", id);
                jdbc.update("DELETE FROM resident WHERE id = ?", id);
            }
        }
    }

    private long temporary(String name, String status, String movementType, LocalDate until, boolean initial) {
        resident(household1, name, today.minusYears(30), false, status, null);
        long id = id("SELECT id FROM resident WHERE full_name = '" + name + "'");
        LocalDate start = today.minusDays(10);
        jdbc.update("UPDATE resident SET status_until = ?, move_in_date = ? WHERE id = ?",
                until, initial ? start : today.minusYears(2), id);
        jdbc.update("""
                INSERT INTO resident_movement (resident_id, movement_type, new_household_id, effective_date,
                                               start_date, end_date, recorded_by, recorded_at, is_initial)
                SELECT ?, ?, ?, ?, ?, ?, u.id, CURRENT_TIMESTAMP, ? FROM app_user u WHERE u.username = 'bqt'
                """, id, movementType, household1, start, start, until, initial);
        return id;
    }

    // =====================================================================
    // US-33: góp ý, đánh giá dịch vụ
    // =====================================================================

    @Test
    @Order(50)
    void us33_feedbackLifecycle() throws Exception {
        String body = """
                {"feedbackType": "COMPLAINT", "category": "ELEVATOR", "title": "Thang máy hỏng",
                 "content": "Thang máy tòa A hỏng từ sáng nay"}
                """;
        mvc.perform(post("/me/feedbacks").with(as("resident")).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.code", startsWith("GY-")))
                .andExpect(jsonPath("$.data.status").value("NEW"));
        long feedbackId = id("SELECT id FROM feedback");

        mvc.perform(post("/me/feedbacks").with(as("resident")).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"feedbackType\": \"SUGGESTION\", \"category\": \"OTHER\", \"content\": \"   \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.content").exists());
        mvc.perform(post("/me/feedbacks").with(as("resident")).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"feedbackType\": \"SERVICE_RATING\", \"category\": \"CLEANING\", \"content\": \"Tốt\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.rating").exists());
        mvc.perform(post("/me/feedbacks").with(as("authority")).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isForbidden());
        mvc.perform(post("/me/feedbacks").with(as("bqt")).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isForbidden());
        mvc.perform(post("/me/feedbacks").with(as("accountant")).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isForbidden());
        mvc.perform(get("/feedbacks").with(as("resident"))).andExpect(status().isForbidden());
        mvc.perform(get("/feedbacks").with(as("accountant"))).andExpect(status().isForbidden());

        // Người khác không xem được góp ý của cư dân qua kênh cá nhân.
        mvc.perform(get("/me/feedbacks/" + feedbackId).with(as("accountant"))).andExpect(status().isForbidden());
        mvc.perform(get("/me/feedbacks").with(as("resident")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1));

        mvc.perform(get("/feedbacks").with(as("bqt")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1));
        mvc.perform(post("/feedbacks/" + feedbackId + "/responses").with(as("bqt"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\": \"Đã báo kỹ thuật\", \"isInternal\": false, \"newStatus\": \"IN_PROGRESS\"}"))
                .andExpect(status().isCreated());
        mvc.perform(patch("/feedbacks/" + feedbackId + "/status").with(as("bqt"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\": \"RESOLVED\"}"))
                .andExpect(status().isOk());
        mvc.perform(patch("/feedbacks/" + feedbackId + "/status").with(as("bqt"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\": \"NEW\"}"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("INVALID_STATUS_TRANSITION"));
        // Mỗi lần góp ý được phản hồi/đổi trạng thái, hộ người gửi nhận một thông báo mới chưa đọc.
        assertThat(id("SELECT COUNT(*) FROM household_notification WHERE household_id = " + household1
                + " AND is_read = FALSE AND title LIKE '%góp ý GY-%'")).isEqualTo(2L);
        mvc.perform(get("/me/notifications").param("unreadOnly", "true").with(as("resident")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(2))
                .andExpect(jsonPath("$.data.content[*].title", org.hamcrest.Matchers.hasItems(
                        startsWith("Cập nhật xử lý góp ý GY-"),
                        startsWith("Ban quản trị đã phản hồi góp ý GY-"))));
        // Ghi chú nội bộ không đổi trạng thái thì không phát thông báo.
        mvc.perform(post("/feedbacks/" + feedbackId + "/responses").with(as("bqt"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\": \"Ghi chú nội bộ\", \"isInternal\": true}"))
                .andExpect(status().isCreated());
        assertThat(id("SELECT COUNT(*) FROM household_notification WHERE household_id = " + household1))
                .isEqualTo(2L);
        mvc.perform(get("/me/feedbacks/" + feedbackId).with(as("resident")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("RESOLVED"))
                // Nội dung góp ý giữ nguyên sau khi xử lý (AC5).
                .andExpect(jsonPath("$.data.content").value("Thang máy tòa A hỏng từ sáng nay"));
        mvc.perform(get("/feedbacks/statistics").with(as("bqt"))).andExpect(status().isOk());
    }

    // =====================================================================
    // US-29: thu hộ điện, nước, internet, gửi xe
    // =====================================================================

    @Test
    @Order(60)
    void us29_configureRateAndEnterCharges() throws Exception {
        String charges = "/billing-periods/" + periodCurrent + "/utility-charges";
        String item = "{\"serviceType\": \"ELECTRICITY\", \"items\": [{\"householdId\": " + household1
                + ", \"amount\": %s}]}";

        // Chưa cấu hình dịch vụ thì chưa nhập được.
        mvc.perform(put(charges).with(as("accountant")).contentType(MediaType.APPLICATION_JSON)
                        .content(item.formatted("150000")))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("UTILITY_RATE_NOT_CONFIGURED"));

        String rate = "{\"feeCategoryId\": " + electricityFee + ", \"providerName\": \"EVN\", "
                + "\"inputMode\": \"FIXED_AMOUNT\", \"vatRate\": 0, \"isActive\": true}";
        mvc.perform(put("/utility-rates/ELECTRICITY").with(as("accountant"))
                        .contentType(MediaType.APPLICATION_JSON).content(rate))
                .andExpect(status().isForbidden());
        mvc.perform(put("/utility-rates/ELECTRICITY").with(as("bqt"))
                        .contentType(MediaType.APPLICATION_JSON).content(rate))
                .andExpect(status().isOk());
        mvc.perform(get("/utility-rates").with(as("accountant"))).andExpect(status().isOk());
        mvc.perform(get("/utility-rates").with(as("resident"))).andExpect(status().isForbidden());

        // AC2: số tiền âm hoặc không phải số bị từ chối, không lưu gì.
        mvc.perform(put(charges).with(as("accountant")).contentType(MediaType.APPLICATION_JSON)
                        .content(item.formatted("-5")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
        mvc.perform(put(charges).with(as("accountant")).contentType(MediaType.APPLICATION_JSON)
                        .content(item.formatted("\"abc\"")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors['items[0].amount']").value("Số tiền phải là số"));
        assertThat(count("SELECT COUNT(*) FROM utility_charge")).isZero();

        // AC3: kỳ đã đóng không nhận khoản thu hộ.
        mvc.perform(put("/billing-periods/" + periodClosed + "/utility-charges").with(as("accountant"))
                        .contentType(MediaType.APPLICATION_JSON).content(item.formatted("150000")))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("PERIOD_CLOSED"));

        // AC1 + AC4: lưu khoản thu hộ và cập nhật phần phải thu của hộ trong kỳ.
        mvc.perform(put(charges).with(as("accountant")).contentType(MediaType.APPLICATION_JSON)
                        .content(item.formatted("150000")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.savedCount").value(1));
        assertThat(count("SELECT COUNT(*) FROM receivable WHERE billing_period_id = " + periodCurrent
                + " AND household_id = " + household1 + " AND fee_category_id = " + electricityFee
                + " AND amount_due = 150000")).isEqualTo(1);

        mvc.perform(get(charges).param("serviceType", "ELECTRICITY").with(as("bqt"))).andExpect(status().isOk());
        mvc.perform(get(charges + "/summary").with(as("bqt"))).andExpect(status().isOk());
        mvc.perform(get(charges).with(as("resident"))).andExpect(status().isForbidden());
        assertZip(mvc.perform(get(charges + "/import-template").param("serviceType", "ELECTRICITY")
                        .with(as("accountant")))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsByteArray());

        // Khoản thu hộ mới xuất hiện trong tổng quan của kỳ (US-34 dùng chung dữ liệu gốc).
        mvc.perform(get("/dashboard/fee-overview").param("billingPeriodId", "" + periodCurrent).with(as("bqt")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.kpi.totalAmountDue").value(150000))
                .andExpect(jsonPath("$.data.byFeeCategory[0].isCollectionOnBehalf").value(true));
    }

    // =====================================================================
    // Hỗ trợ
    // =====================================================================

    private MockHttpServletRequestBuilder report(String type) {
        return report(type, "");
    }

    private MockHttpServletRequestBuilder report(String type, String suffix) {
        return get("/reports/fee-collection" + suffix)
                .param("reportType", type)
                .param("fromDate", lastMonthStart.toString())
                .param("toDate", lastMonthEnd.toString());
    }

    private String handoverBody(long amount) {
        return """
                {
                  "handoverDate": "%s",
                  "amount": %d,
                  "location": "Văn phòng BQT",
                  "delivererRepresentative": "Nguyễn Văn BQT",
                  "delivererPosition": "Trưởng Ban quản trị",
                  "receiverOrganization": "Ban Công tác Mặt trận",
                  "receiverRepresentative": "Phạm Thị Hoa",
                  "receiverPosition": "Trưởng ban",
                  "receiverPhone": "0904555666",
                  "witnesses": [{"fullName": "Trần Thị Kế Toán", "position": "Kế toán"}],
                  "note": "Giao nhận bằng tiền mặt"
                }
                """.formatted(today, amount);
    }

    /** Đăng nhập giả lập đúng cách JwtAuthenticationFilter dựng Authentication (principal là AppUser). */
    private RequestPostProcessor as(String username) {
        AppUser user = users.findByUsernameIgnoreCase(username).orElseThrow();
        List<SimpleGrantedAuthority> authorities = user.getRoles().stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.getCode()))
                .toList();
        return authentication(new UsernamePasswordAuthenticationToken(user, null, authorities));
    }

    private static void assertZip(byte[] content) {
        assertThat(content.length).isGreaterThan(1000);
        assertThat(new String(content, 0, 2, StandardCharsets.ISO_8859_1)).isEqualTo("PK");
    }

    private static void assertPdf(byte[] content) {
        assertThat(content.length).isGreaterThan(1000);
        assertThat(new String(content, 0, 5, StandardCharsets.ISO_8859_1)).isEqualTo("%PDF-");
    }

    private long id(String sql) {
        Long value = jdbc.queryForObject(sql, Long.class);
        return value == null ? 0 : value;
    }

    private long count(String sql) {
        return id(sql);
    }

    private void resident(long householdId, String name, LocalDate birth, boolean head, String status,
                          LocalDate moveOut) {
        jdbc.update("""
                INSERT INTO resident (household_id, full_name, date_of_birth, gender, phone, is_head,
                                      residency_status, move_in_date, move_out_date, created_at, updated_at)
                VALUES (?, ?, ?, 'MALE', '0903111222', ?, ?, ?, ?, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
                """, householdId, name, birth, head, status, today.minusYears(2), moveOut);
    }

    private void user(String username, String fullName, String role, Long residentId) {
        jdbc.update("""
                INSERT INTO app_user (username, password_hash, full_name, is_active, must_change_password, resident_id)
                VALUES (?, 'x', ?, TRUE, FALSE, ?)
                """, username, fullName, residentId);
        jdbc.update("""
                INSERT INTO user_role (user_id, role_id)
                SELECT u.id, r.id FROM app_user u, app_role r WHERE u.username = ? AND r.code = ?
                """, username, role);
    }

    private void period(String code, String name, LocalDate start, LocalDate end, String status) {
        jdbc.update("INSERT INTO billing_period (code, name, start_date, end_date, status) VALUES (?, ?, ?, ?, ?)",
                code, name, start, end, status);
    }

    private long receivable(long householdId, long feeId, long periodId, long due, long paid, String status,
                            LocalDate dueDate) {
        jdbc.update("""
                INSERT INTO receivable (household_id, fee_category_id, billing_period_id, quantity,
                                        unit_price_applied, amount_due, due_date, created_at, version,
                                        paid_amount, payment_status)
                VALUES (?, ?, ?, 1, ?, ?, ?, CURRENT_TIMESTAMP, 0, ?, ?)
                """, householdId, feeId, periodId, due, due, dueDate, paid, status);
        return id("SELECT id FROM receivable WHERE household_id = " + householdId
                + " AND fee_category_id = " + feeId + " AND billing_period_id = " + periodId);
    }

    private void receipt(String code, long householdId, long amount, String method, LocalDate date, long userId,
                         long receivableId) {
        jdbc.update("""
                INSERT INTO payment_receipt (receipt_code, household_id, total_amount, payment_method,
                                             payment_date, created_by, created_at)
                VALUES (?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP)
                """, code, householdId, amount, method, date, userId);
        jdbc.update("""
                INSERT INTO payment_receipt_detail (receipt_id, receivable_id, amount_paid, created_at)
                SELECT id, ?, ?, CURRENT_TIMESTAMP FROM payment_receipt WHERE receipt_code = ?
                """, receivableId, amount, code);
    }

    private void campaign(String code, String title, LocalDate start, LocalDate end, long userId) {
        jdbc.update("""
                INSERT INTO donation_campaign (code, title, target_amount, start_date, end_date, status, created_by,
                                               created_at, updated_at)
                VALUES (?, ?, 5000000, ?, ?, 'OPEN', ?, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
                """, code, title, start, end, userId);
    }

    private void donation(long campaignId, Long householdId, String donor, long amount, LocalDate date, long userId) {
        jdbc.update("""
                INSERT INTO donation_record (campaign_id, household_id, donor_name, amount, donation_date, recorded_by,
                                             recorded_at)
                VALUES (?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP)
                """, campaignId, householdId, donor, amount, date, userId);
    }

    // =====================================================================
    // US-31, US-32: yêu cầu sửa chữa
    // =====================================================================

    @Test
    @Order(70)
    void us31_us32_repairRequestLifecycle() throws Exception {
        secondResidentUser();
        String body = """
                {"category": "WATER", "title": "Rò nước trần nhà", "description": "Trần nhà tắm bị thấm, nhỏ nước",
                 "location": "Nhà tắm căn A101", "occurredAt": "2020-01-15T08:30:00"}
                """;
        mvc.perform(post("/me/repair-requests").with(as("resident"))
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.code", startsWith("SC-")))
                .andExpect(jsonPath("$.data.status").value("NEW"))
                .andExpect(jsonPath("$.data.sender.household.householdCode").value("H001"))
                .andExpect(jsonPath("$.data.occurredAt", notNullValue()))
                .andExpect(jsonPath("$.data.history", hasSize(1)));
        long repairId = id("SELECT id FROM repair_request");

        // US-31 AC3: thiếu mô tả / vị trí.
        mvc.perform(post("/me/repair-requests").with(as("resident")).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"category\": \"WATER\", \"description\": \"  \", \"location\": \"A101\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.description").exists());
        mvc.perform(post("/me/repair-requests").with(as("resident")).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"category\": \"WATER\", \"description\": \"Hỏng vòi\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.location").exists());

        // Phân quyền: chỉ cư dân gửi; chỉ BQT / Kế toán xem toàn bộ và đổi trạng thái (US-32 AC4).
        for (String other : List.of("bqt", "accountant", "authority")) {
            mvc.perform(post("/me/repair-requests").with(as(other))
                            .contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isForbidden());
        }
        mvc.perform(get("/repair-requests").with(as("resident"))).andExpect(status().isForbidden());
        mvc.perform(get("/repair-requests").with(as("authority"))).andExpect(status().isForbidden());
        mvc.perform(patch("/repair-requests/" + repairId + "/status").with(as("resident"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\": \"DONE\"}"))
                .andExpect(status().isForbidden());

        // US-31 AC4: cư dân khác không xem được yêu cầu của người gửi.
        mvc.perform(get("/me/repair-requests/" + repairId).with(as("resident2")))
                .andExpect(status().isForbidden());
        mvc.perform(get("/me/repair-requests").with(as("resident2")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(0));
        mvc.perform(get("/me/repair-requests").with(as("resident")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1));

        mvc.perform(get("/repair-requests").param("keyword", "trần nhà").with(as("accountant")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.content[0].sender.fullName").value("Nguyễn Văn An"));
        mvc.perform(get("/repair-requests/" + repairId).with(as("bqt")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.description").value("Trần nhà tắm bị thấm, nhỏ nước"));

        mvc.perform(patch("/repair-requests/" + repairId + "/status").with(as("accountant"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\": \"IN_PROGRESS\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("IN_PROGRESS"));
        mvc.perform(patch("/repair-requests/" + repairId + "/status").with(as("bqt"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\": \"REJECTED\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.note").exists());
        mvc.perform(patch("/repair-requests/" + repairId + "/status").with(as("bqt"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\": \"DONE\", \"note\": \"Đã thay ống nước\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("DONE"))
                .andExpect(jsonPath("$.data.resolvedAt", notNullValue()));
        // US-32 AC3: đã xong thì không quay về Mới.
        mvc.perform(patch("/repair-requests/" + repairId + "/status").with(as("bqt"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\": \"NEW\"}"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("INVALID_STATUS_TRANSITION"));

        // US-31 AC2, US-32 AC5: cư dân thấy trạng thái mới và lịch sử từng lần đổi.
        mvc.perform(get("/me/repair-requests/" + repairId).with(as("resident")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("DONE"))
                .andExpect(jsonPath("$.data.history", hasSize(3)))
                .andExpect(jsonPath("$.data.history[1].changedByName").value("Trần Thị Kế Toán"))
                .andExpect(jsonPath("$.data.history[2].note").value("Đã thay ống nước"));
        assertThat(count("SELECT COUNT(*) FROM household_notification WHERE household_id = " + household1
                + " AND title LIKE 'Cập nhật yêu cầu sửa chữa SC-%'")).isEqualTo(2L);
    }

    // =====================================================================
    // US-30 (và danh mục phương tiện của US-28): đăng ký gửi xe
    // =====================================================================

    @Test
    @Order(71)
    void us30_vehicleRegistrationLifecycle() throws Exception {
        secondResidentUser();
        jdbc.update("""
                INSERT INTO utility_rate (service_type, fee_category_id, input_mode, pricing_model, unit_price,
                                          unit_label, vat_rate, is_active, updated_at)
                VALUES ('PARKING_MOTORBIKE', ?, 'QUANTITY', 'FLAT', 70000, 'xe', 0, TRUE, CURRENT_TIMESTAMP)
                """, electricityFee);
        String body = "{\"vehicleType\": \"MOTORBIKE\", \"licensePlate\": \"29a1-123.45\", \"brand\": \"Honda\"}";

        mvc.perform(post("/me/vehicles").with(as("resident")).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.status").value("PENDING"))
                .andExpect(jsonPath("$.data.licensePlate").value("29A1-123.45"))
                .andExpect(jsonPath("$.data.monthlyFee").value(70000));
        long vehicleId = id("SELECT id FROM vehicle");

        // US-30 AC2: thiếu loại xe, thiếu biển số, biển số trùng.
        mvc.perform(post("/me/vehicles").with(as("resident")).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"licensePlate\": \"30B-111.11\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.vehicleType").exists());
        mvc.perform(post("/me/vehicles").with(as("resident")).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"vehicleType\": \"CAR\", \"licensePlate\": \"  \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.licensePlate").exists());
        mvc.perform(post("/me/vehicles").with(as("resident2")).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"vehicleType\": \"MOTORBIKE\", \"licensePlate\": \"29A1 - 123.45\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errors.licensePlate").exists());

        // Phân quyền và US-30 AC3: hộ khác không thấy, không thao tác được trên xe của hộ này.
        mvc.perform(post("/me/vehicles").with(as("bqt")).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isForbidden());
        mvc.perform(get("/vehicles").with(as("resident"))).andExpect(status().isForbidden());
        mvc.perform(get("/vehicles").with(as("authority"))).andExpect(status().isForbidden());
        mvc.perform(get("/me/vehicles").with(as("resident2")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.vehicles", hasSize(0)));
        mvc.perform(post("/me/vehicles/" + vehicleId + "/cancel").with(as("resident2")))
                .andExpect(status().isForbidden());

        // US-30 AC4: chờ duyệt thì chưa tính phí.
        mvc.perform(get("/me/vehicles").with(as("resident")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.vehicles", hasSize(1)))
                .andExpect(jsonPath("$.data.rates.MOTORBIKE").value(70000))
                .andExpect(jsonPath("$.data.rates.CAR", nullValue()))
                .andExpect(jsonPath("$.data.monthlyFeeTotal").value(0));

        mvc.perform(get("/vehicles").param("status", "PENDING").with(as("accountant")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.content[0].household.householdCode").value("H001"));
        mvc.perform(patch("/vehicles/" + vehicleId + "/status").with(as("accountant"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\": \"REJECTED\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.reason").exists());
        mvc.perform(patch("/vehicles/" + vehicleId + "/status").with(as("accountant"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\": \"ACTIVE\", \"parkingSlot\": \"B1-012\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("ACTIVE"))
                .andExpect(jsonPath("$.data.parkingSlot").value("B1-012"))
                .andExpect(jsonPath("$.data.reviewedByName").value("Trần Thị Kế Toán"));
        mvc.perform(patch("/vehicles/" + vehicleId + "/status").with(as("bqt"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\": \"PENDING\"}"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("INVALID_STATUS_TRANSITION"));

        mvc.perform(get("/me/vehicles").with(as("resident")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.vehicles[0].parkingSlot").value("B1-012"))
                .andExpect(jsonPath("$.data.monthlyFeeTotal").value(70000));
        assertThat(count("SELECT COUNT(*) FROM household_notification WHERE household_id = " + household1
                + " AND title = 'Cập nhật đăng ký gửi xe'")).isEqualTo(1L);

        // Chỗ đã xếp không xếp cho xe khác đang gửi.
        mvc.perform(post("/me/vehicles").with(as("resident2")).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"vehicleType\": \"BICYCLE\"}"))
                .andExpect(status().isCreated());
        long bicycleId = id("SELECT id FROM vehicle WHERE vehicle_type = 'BICYCLE'");
        mvc.perform(patch("/vehicles/" + bicycleId + "/status").with(as("bqt"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\": \"ACTIVE\", \"parkingSlot\": \"b1-012\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errors.parkingSlot").exists());

        // Cư dân ngừng gửi: trả chỗ, hết tính phí, biển số đăng ký lại được.
        mvc.perform(post("/me/vehicles/" + vehicleId + "/cancel").with(as("resident")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("CANCELLED"))
                .andExpect(jsonPath("$.data.parkingSlot", nullValue()));
        mvc.perform(get("/me/vehicles").with(as("resident")))
                .andExpect(jsonPath("$.data.monthlyFeeTotal").value(0));
        mvc.perform(post("/me/vehicles").with(as("resident")).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());
    }

    // =====================================================================
    // US-07 AC4: tra cứu cư trú của cơ quan chức năng được ghi nhật ký
    // =====================================================================

    @Test
    @Order(72)
    void us07_authorityLookupByIdentityNumberIsLogged() throws Exception {
        jdbc.update("UPDATE resident SET identity_number = '001092008899' WHERE full_name = 'Nguyễn Văn An'");
        long residentId = id("SELECT id FROM resident WHERE full_name = 'Nguyễn Văn An'");
        long before = count("SELECT COUNT(*) FROM report_access_log");

        mvc.perform(get("/authority/residence/verify").param("keyword", "001092008899")
                        .param("searchType", "IDENTITY_NUMBER").with(as("authority")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalMatches").value(1))
                .andExpect(jsonPath("$.data.residents[0].fullName").value("Nguyễn Văn An"));
        mvc.perform(get("/authority/residents/" + residentId).with(as("authority")))
                .andExpect(status().isOk());
        mvc.perform(get("/authority/households/" + household1).with(as("authority")))
                .andExpect(status().isOk());

        assertThat(count("SELECT COUNT(*) FROM report_access_log") - before).isEqualTo(3L);
        assertThat(count("""
                SELECT COUNT(*) FROM report_access_log l JOIN app_user u ON u.id = l.accessed_by
                WHERE l.report_code = 'AUTHORITY_RESIDENCE_VERIFY' AND l.action = 'VIEW'
                  AND l.detail_level = 'PERSONAL' AND l.row_count = 1 AND u.username = 'authority'
                  AND l.params LIKE '%001092008899%'
                """)).isEqualTo(1L);

        // Người không phải cơ quan chức năng bị từ chối và không phát sinh nhật ký.
        mvc.perform(get("/authority/residence/verify").param("keyword", "001092008899").with(as("bqt")))
                .andExpect(status().isForbidden());
        assertThat(count("SELECT COUNT(*) FROM report_access_log") - before).isEqualTo(3L);
    }

    // =====================================================================
    // US-28 tự động tính phí gửi xe, đổi chỗ để xe, ảnh đính kèm và quyền xem theo hộ của US-31
    // =====================================================================

    @Test
    @Order(73)
    void us28_parkingBillingAndSlotChange() throws Exception {
        secondResidentUser();
        jdbc.update("""
                INSERT INTO fee_category (code, name, fee_kind, calculation_method, unit_price, billing_cycle,
                                          due_day, is_active, created_at, updated_at)
                VALUES ('GUIXE', 'Phí gửi xe máy (thu hộ)', 'MANDATORY', 'MANUAL', 0, 'MONTHLY', 25, TRUE,
                        CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
                """);
        long parkingFee = id("SELECT id FROM fee_category WHERE code = 'GUIXE'");
        jdbc.update("UPDATE utility_rate SET fee_category_id = ? WHERE service_type = 'PARKING_MOTORBIKE'", parkingFee);
        // Mỗi dịch vụ thu hộ phải có danh mục phí riêng, nếu không khoản phải thu ghi đè lẫn nhau.
        mvc.perform(put("/utility-rates/PARKING_CAR").with(as("bqt")).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"feeCategoryId\": " + parkingFee + ", \"inputMode\": \"QUANTITY\", "
                                + "\"pricingModel\": \"FLAT\", \"unitPrice\": 1200000, \"unitLabel\": \"xe\", "
                                + "\"vatRate\": 0, \"isActive\": true}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.feeCategoryId", containsString("dịch vụ thu hộ khác")));
        long vehicleId = id("SELECT id FROM vehicle WHERE vehicle_type = 'MOTORBIKE' AND status = 'PENDING'");
        String review = "/vehicles/" + vehicleId + "/status";
        String generate = "/billing-periods/" + periodCurrent + "/utility-charges/parking/generate";

        // Xe chờ duyệt chưa bị tính phí.
        mvc.perform(post(generate).with(as("accountant")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.createdCount").value(0));

        mvc.perform(patch(review).with(as("bqt")).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\": \"ACTIVE\", \"parkingSlot\": \"B2-001\"}"))
                .andExpect(status().isOk());
        // Đổi chỗ sau khi đã duyệt: vẫn ACTIVE, giữ người duyệt, báo cho hộ.
        mvc.perform(patch(review).with(as("accountant")).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\": \"ACTIVE\", \"parkingSlot\": \"B2-002\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("ACTIVE"))
                .andExpect(jsonPath("$.data.parkingSlot").value("B2-002"))
                .andExpect(jsonPath("$.data.reviewedByName").value("Nguyễn Văn BQT"));
        assertThat(count("SELECT COUNT(*) FROM household_notification WHERE household_id = " + household1
                + " AND title = 'Đổi chỗ để xe'")).isEqualTo(1L);

        // Lập phí gửi xe của kỳ từ xe ACTIVE; chạy lại không sinh trùng.
        mvc.perform(post(generate).with(as("resident"))).andExpect(status().isForbidden());
        mvc.perform(post("/billing-periods/" + periodClosed + "/utility-charges/parking/generate")
                        .with(as("accountant")))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("PERIOD_CLOSED"));
        mvc.perform(post(generate).with(as("accountant")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.createdCount").value(1))
                .andExpect(jsonPath("$.data.totalAmount").value(70000))
                .andExpect(jsonPath("$.data.skippedServiceTypes", hasSize(2)));
        assertThat(count("SELECT COUNT(*) FROM receivable WHERE billing_period_id = " + periodCurrent
                + " AND household_id = " + household1 + " AND fee_category_id = " + parkingFee
                + " AND amount_due = 70000")).isEqualTo(1L);
        mvc.perform(post(generate).with(as("bqt")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.createdCount").value(0))
                .andExpect(jsonPath("$.data.unchangedCount").value(1));
        assertThat(count("SELECT COUNT(*) FROM utility_charge WHERE service_type = 'PARKING_MOTORBIKE'"))
                .isEqualTo(1L);

        // Cư dân tự ngừng gửi không ghi đè người đã duyệt.
        mvc.perform(post("/me/vehicles/" + vehicleId + "/cancel").with(as("resident")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("CANCELLED"))
                .andExpect(jsonPath("$.data.reviewedByName").value("Nguyễn Văn BQT"));
    }

    @Test
    @Order(74)
    void us31_attachmentsAndHouseholdVisibility() throws Exception {
        secondResidentUser();
        resident(household1, "Nguyễn Thị Cúc", today.minusYears(35), false, "RESIDING", null);
        user("resident1b", "Nguyễn Thị Cúc", "RESIDENT",
                id("SELECT id FROM resident WHERE full_name = 'Nguyễn Thị Cúc'"));

        byte[] png = new byte[64];
        System.arraycopy(new byte[]{(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A}, 0, png, 0, 8);
        MockMultipartFile image = new MockMultipartFile("file", "ro-nuoc.png", "image/png", png);
        MockMultipartFile text = new MockMultipartFile("file", "virus.png", "image/png",
                "khong phai anh".getBytes(StandardCharsets.UTF_8));

        mvc.perform(multipart("/me/repair-requests/attachments").file(text).with(as("resident")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.file").exists());
        mvc.perform(multipart("/me/repair-requests/attachments").file(image).with(as("bqt")))
                .andExpect(status().isForbidden());
        mvc.perform(multipart("/me/repair-requests/attachments").file(image).with(as("resident")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.contentType").value("image/png"));
        long attachmentId = id("SELECT id FROM repair_attachment");

        String body = "{\"category\": \"WATER\", \"description\": \"Vòi nước bếp rò\", \"location\": \"Bếp\", "
                + "\"attachmentIds\": [" + attachmentId + "]}";
        // Ảnh chưa gửi kèm yêu cầu: người khác trong hộ và BQT chưa xem được.
        mvc.perform(get("/repair-requests/attachments/" + attachmentId).with(as("bqt")))
                .andExpect(status().isNotFound());
        // Người khác không dùng được ảnh do cư dân này tải lên.
        mvc.perform(post("/me/repair-requests").with(as("resident2"))
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.attachmentIds").exists());
        mvc.perform(post("/me/repair-requests").with(as("resident"))
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.attachments", hasSize(1)))
                .andExpect(jsonPath("$.data.attachments[0].fileName").value("ro-nuoc.png"));
        long repairId = id("SELECT repair_request_id FROM repair_attachment WHERE id = " + attachmentId);
        // Ảnh đã dùng không gắn lại cho yêu cầu khác.
        mvc.perform(post("/me/repair-requests").with(as("resident"))
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.attachmentIds").exists());

        mvc.perform(get("/me/repair-requests/attachments/" + attachmentId).with(as("resident")))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "image/png"));
        mvc.perform(get("/repair-requests/attachments/" + attachmentId).with(as("accountant")))
                .andExpect(status().isOk());
        mvc.perform(get("/me/repair-requests/attachments/" + attachmentId).with(as("resident2")))
                .andExpect(status().isForbidden());
        mvc.perform(get("/repair-requests/attachments/" + attachmentId).with(as("authority")))
                .andExpect(status().isForbidden());

        // Thành viên khác trong cùng hộ thấy yêu cầu và ảnh; hộ khác thì không.
        mvc.perform(get("/me/repair-requests/" + repairId).with(as("resident1b")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.sender.fullName").value("Nguyễn Văn An"));
        mvc.perform(get("/me/repair-requests").with(as("resident1b")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(2));
        mvc.perform(get("/me/repair-requests/attachments/" + attachmentId).with(as("resident1b")))
                .andExpect(status().isOk());
        mvc.perform(get("/me/repair-requests/" + repairId).with(as("resident2")))
                .andExpect(status().isForbidden());
    }

    private void secondResidentUser() {
        if (users.findByUsernameIgnoreCase("resident2").isEmpty()) {
            user("resident2", "Trần Thị Bình", "RESIDENT",
                    id("SELECT id FROM resident WHERE full_name = 'Trần Thị Bình'"));
        }
    }
}
