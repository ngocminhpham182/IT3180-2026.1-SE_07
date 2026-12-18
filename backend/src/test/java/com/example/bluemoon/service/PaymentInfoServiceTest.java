package com.example.bluemoon.service;

import com.example.bluemoon.dto.BankPaymentConfigResponse;
import com.example.bluemoon.dto.PaymentInfoResponse;
import com.example.bluemoon.dto.ReceivableDueRow;
import com.example.bluemoon.dto.UpdateBankPaymentConfigRequest;
import com.example.bluemoon.exception.ForbiddenException;
import com.example.bluemoon.exception.ResidentLinkRequiredException;
import com.example.bluemoon.exception.ResourceNotFoundException;
import com.example.bluemoon.model.AppUser;
import com.example.bluemoon.model.BankPaymentConfig;
import com.example.bluemoon.model.BillingPeriod;
import com.example.bluemoon.model.Household;
import com.example.bluemoon.model.Resident;
import com.example.bluemoon.model.enums.BillingPeriodStatus;
import com.example.bluemoon.repository.BankPaymentConfigRepository;
import com.example.bluemoon.repository.BillingPeriodRepository;
import com.example.bluemoon.repository.ReceivableRepository;
import com.example.bluemoon.repository.ResidentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class PaymentInfoServiceTest {

    private static final Clock CLOCK = Clock.fixed(
            Instant.parse("2026-12-03T06:00:00Z"),
            ZoneId.of("Asia/Ho_Chi_Minh")
    );

    @Mock
    private BankPaymentConfigRepository bankPaymentConfigRepository;
    @Mock
    private BillingPeriodRepository billingPeriodRepository;
    @Mock
    private ReceivableRepository receivableRepository;
    @Mock
    private ResidentRepository residentRepository;

    private PaymentInfoService service;
    private AppUser resident;
    private Household household;
    private BillingPeriod period;

    @BeforeEach
    void setUp() {
        service = new PaymentInfoService(
                bankPaymentConfigRepository,
                billingPeriodRepository,
                receivableRepository,
                new HouseholdDueService(receivableRepository, CLOCK),
                new CurrentHouseholdResolver(residentRepository)
        );

        household = Household.builder()
                .id(1L)
                .householdCode("H001")
                .apartmentNo("A101")
                .status("ACTIVE")
                .build();
        resident = AppUser.builder().id(20L).username("cudan").residentId(2L).build();
        when(residentRepository.findByIdAndDeletedAtIsNull(2L)).thenReturn(Optional.of(
                Resident.builder().id(2L).household(household).build()
        ));

        period = new BillingPeriod();
        period.setId(5L);
        period.setCode("KY_2026_11");
        period.setName("Kỳ thu tháng 11/2026");
        period.setStatus(BillingPeriodStatus.OPEN);
        when(billingPeriodRepository.findById(5L)).thenReturn(Optional.of(period));

        when(bankPaymentConfigRepository.findFirstByActiveTrueOrderByIdDesc())
                .thenReturn(Optional.of(
                        BankPaymentConfig.builder()
                                .id(1L)
                                .bankCode("VCB")
                                .bankName("Vietcombank")
                                .accountNumber("1029384756")
                                .accountHolder("BAN QUAN TRI CHUNG CU BLUEMOON")
                                .qrImageUrl("https://cdn.bluemoon.local/qr/bqt-static-qr.png")
                                .build()
                ));
    }

    private void givenReceivables(String... amounts) {
        List<ReceivableDueRow> rows = java.util.Arrays.stream(amounts)
                .map(amount -> (ReceivableDueRow) new ReceivableDueRow() {
                    @Override
                    public Long getHouseholdId() {
                        return 1L;
                    }

                    @Override
                    public String getHouseholdCode() {
                        return "H001";
                    }

                    @Override
                    public String getApartmentNo() {
                        return "A101";
                    }

                    @Override
                    public BigDecimal getAmountDue() {
                        return new BigDecimal(amount);
                    }

                    @Override
                    public LocalDate getDueDate() {
                        return LocalDate.of(2026, 11, 25);
                    }
                })
                .toList();
        when(receivableRepository.findMandatoryDueRowsOfHousehold(5L, 1L)).thenReturn(rows);
    }

    @Test
    @DisplayName("US-21 AC1/AC4: trả tài khoản, mã QR và cú pháp [Mã căn hộ] [Kỳ thu]")
    void paymentInfo_withOutstanding() {
        givenReceivables("650000.00", "200000.00");

        PaymentInfoResponse response = service.getMyPaymentInfo(resident, 5L, null);

        assertFalse(response.allPaid());
        assertEquals(0, new BigDecimal("850000").compareTo(response.outstandingAmount()));
        assertEquals("A101 KY_2026_11", response.transferSyntax());
        assertEquals("VCB", response.bankInfo().bankCode());
        assertEquals("1029384756", response.bankInfo().accountNumber());
        assertEquals(
                "https://cdn.bluemoon.local/qr/bqt-static-qr.png",
                response.bankInfo().qrImageUrl()
        );
        assertEquals("KY_2026_11", response.billingPeriodCode());
    }

    @Test
    @DisplayName("US-21 AC2: hộ không còn nợ thì không trả mã QR và cú pháp")
    void paymentInfo_allPaid() {
        givenReceivables();

        PaymentInfoResponse response = service.getMyPaymentInfo(resident, 5L, 1L);

        assertTrue(response.allPaid());
        assertEquals(0, BigDecimal.ZERO.compareTo(response.outstandingAmount()));
        assertNull(response.bankInfo());
        assertNull(response.transferSyntax());
        verify(bankPaymentConfigRepository, never()).findFirstByActiveTrueOrderByIdDesc();
    }

    @Test
    @DisplayName("US-21 AC3: truyền householdId của hộ khác bị từ chối")
    void paymentInfo_otherHouseholdForbidden() {
        assertThrows(
                ForbiddenException.class,
                () -> service.getMyPaymentInfo(resident, 5L, 99L)
        );
        verifyNoInteractions(receivableRepository);
    }

    @Test
    @DisplayName("US-21: tài khoản cư dân chưa liên kết nhân khẩu")
    void paymentInfo_residentLinkRequired() {
        AppUser unlinked = AppUser.builder().id(21L).username("moi").build();

        assertThrows(
                ResidentLinkRequiredException.class,
                () -> service.getMyPaymentInfo(unlinked, null, null)
        );
    }

    @Test
    @DisplayName("US-21: mặc định chọn kỳ đang mở gần nhất mà hộ có khoản phải thu")
    void paymentInfo_defaultsToLatestOpenPeriod() {
        BillingPeriod closed = new BillingPeriod();
        closed.setId(6L);
        closed.setCode("KY_2026_12");
        closed.setStatus(BillingPeriodStatus.CLOSED);
        when(receivableRepository.findBillingPeriodsOfHousehold(1L))
                .thenReturn(List.of(closed, period));
        givenReceivables("650000.00");

        PaymentInfoResponse response = service.getMyPaymentInfo(resident, null, null);

        assertEquals(5L, response.billingPeriodId());
        assertEquals("A101 KY_2026_11", response.transferSyntax());
    }

    @Test
    @DisplayName("US-21: hộ chưa phát sinh khoản thu nào thì xem như đã hoàn thành")
    void paymentInfo_noPeriods() {
        when(receivableRepository.findBillingPeriodsOfHousehold(1L)).thenReturn(List.of());

        PaymentInfoResponse response = service.getMyPaymentInfo(resident, null, null);

        assertTrue(response.allPaid());
        assertNull(response.billingPeriodId());
    }

    @Test
    @DisplayName("US-21: kỳ thu không tồn tại hoặc chưa cấu hình tài khoản trả NOT_FOUND")
    void paymentInfo_notFound() {
        when(billingPeriodRepository.findById(77L)).thenReturn(Optional.empty());
        assertThrows(
                ResourceNotFoundException.class,
                () -> service.getMyPaymentInfo(resident, 77L, null)
        );

        givenReceivables("650000.00");
        when(bankPaymentConfigRepository.findFirstByActiveTrueOrderByIdDesc())
                .thenReturn(Optional.empty());
        assertThrows(
                ResourceNotFoundException.class,
                () -> service.getMyPaymentInfo(resident, 5L, null)
        );
        assertThrows(ResourceNotFoundException.class, () -> service.getBankTransferConfig());
    }

    @Test
    @DisplayName("US-21: Ban quản trị tạo mới/cập nhật cấu hình tài khoản ngân hàng")
    void updateBankTransferConfig_upserts() {
        when(bankPaymentConfigRepository.findFirstByActiveTrueOrderByIdDesc())
                .thenReturn(Optional.empty());
        when(bankPaymentConfigRepository.saveAndFlush(any(BankPaymentConfig.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        AppUser manager = AppUser.builder().id(1L).fullName("Nguyễn Quản Trị").build();

        BankPaymentConfigResponse response = service.updateBankTransferConfig(
                new UpdateBankPaymentConfigRequest(
                        " vcb ",
                        "Vietcombank",
                        "1029384756",
                        "BAN QUAN TRI CHUNG CU BLUEMOON",
                        "https://cdn.bluemoon.local/qr/bqt-static-qr.png"
                ),
                manager
        );

        assertEquals("VCB", response.bankCode());
        assertEquals("Nguyễn Quản Trị", response.updatedByName());
        assertEquals(BankPaymentConfig.DEFAULT_SYNTAX_TEMPLATE, response.syntaxTemplate());
    }
}
