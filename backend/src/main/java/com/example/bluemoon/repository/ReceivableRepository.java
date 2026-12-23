package com.example.bluemoon.repository;

import com.example.bluemoon.dto.BillingPeriodSummaryResponse;
import com.example.bluemoon.dto.FeeGenerationAggregate;
import com.example.bluemoon.dto.ManualFeeAggregate;
import com.example.bluemoon.dto.ReceivableDueRow;
import com.example.bluemoon.dto.SkippedReceivableProjection;
import com.example.bluemoon.model.BillingPeriod;
import com.example.bluemoon.model.Receivable;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface ReceivableRepository extends JpaRepository<Receivable, Long> {

    boolean existsByFeeCategory_Id(Long feeCategoryId);

    @Query("SELECT DISTINCT r.feeCategory.id FROM Receivable r")
    List<Long> findDistinctFeeCategoryIds();

    @Query("""
            SELECT new com.example.bluemoon.dto.BillingPeriodSummaryResponse(
                COUNT(r.id),
                COUNT(DISTINCT r.household.id),
                COALESCE(SUM(r.amountDue), 0)
            )
            FROM Receivable r
            WHERE r.billingPeriod.id = :billingPeriodId
            """)
    Optional<BillingPeriodSummaryResponse> getSummaryByBillingPeriodId(
            @Param("billingPeriodId") Long billingPeriodId
    );

    @Query(value = """
    SELECT f.id
    FROM fee_category f
    WHERE f.fee_kind = 'MANDATORY'
      AND f.is_active = TRUE
    ORDER BY f.id
    FOR UPDATE
    """, nativeQuery = true)
    List<Long> lockActiveMandatoryFeeCategories();

    @Query(value = """
    SELECT COUNT(*)
    FROM fee_category f
    WHERE f.fee_kind = 'MANDATORY'
      AND f.is_active = TRUE
      AND (
          f.billing_cycle = 'MONTHLY'
          OR (
              f.billing_cycle = 'ONE_TIME'
              AND NOT EXISTS (
                  SELECT 1
                  FROM receivable r
                  WHERE r.fee_category_id = f.id
              )
          )
      )
    """, nativeQuery = true)
    long countEligibleFees();

    @Query(value = """
    WITH eligible_fee AS (
        SELECT f.*
        FROM fee_category f
        WHERE f.fee_kind = 'MANDATORY'
          AND f.is_active = TRUE
          AND (
              f.billing_cycle = 'MONTHLY'
              OR (
                  f.billing_cycle = 'ONE_TIME'
                  AND NOT EXISTS (
                      SELECT 1
                      FROM receivable r
                      WHERE r.fee_category_id = f.id
                  )
              )
          )
    )
    SELECT
        f.id AS "feeCategoryId",
        f.code AS "feeCode",
        f.name AS "feeName",
        COUNT(*) AS "receivableCount",
        SUM(
            CASE
                WHEN f.calculation_method = 'PER_AREA'
                    THEN ROUND(a.area * f.unit_price, 0)
                WHEN f.calculation_method = 'FIXED'
                    THEN ROUND(f.unit_price, 0)
            END
        ) AS "totalAmount"
    FROM household h
    LEFT JOIN apartment a ON a.id = h.apartment_id
    CROSS JOIN eligible_fee f
    WHERE h.status = 'ACTIVE'
      AND (
          (f.calculation_method = 'PER_AREA' AND a.area IS NOT NULL)
          OR f.calculation_method = 'FIXED'
      )
    GROUP BY f.id, f.code, f.name
    ORDER BY f.id
    """, nativeQuery = true)
    List<FeeGenerationAggregate> getGenerationAggregates();

    @Query(value = """
    WITH eligible_fee AS (
        SELECT f.*
        FROM fee_category f
        WHERE f.fee_kind = 'MANDATORY'
          AND f.is_active = TRUE
          AND (
              f.billing_cycle = 'MONTHLY'
              OR (
                  f.billing_cycle = 'ONE_TIME'
                  AND NOT EXISTS (
                      SELECT 1
                      FROM receivable r
                      WHERE r.fee_category_id = f.id
                  )
              )
          )
    )
    SELECT
        h.id AS "householdId",
        h.household_code AS "householdCode",
        a.apartment_no AS "apartmentNo",
        f.id AS "feeCategoryId",
        f.code AS "feeCode"
    FROM household h
    LEFT JOIN apartment a ON a.id = h.apartment_id
    CROSS JOIN eligible_fee f
    WHERE h.status = 'ACTIVE'
      AND f.calculation_method = 'PER_AREA'
      AND a.area IS NULL
    ORDER BY h.id, f.id
    """, nativeQuery = true)
    List<SkippedReceivableProjection> getSkippedReceivables();

    @Query(value = """
    SELECT DISTINCT h.id
    FROM household h
    LEFT JOIN apartment a ON a.id = h.apartment_id
    WHERE h.status = 'ACTIVE'
      AND EXISTS (
          SELECT 1
          FROM fee_category f
          WHERE f.fee_kind = 'MANDATORY'
            AND f.is_active = TRUE
            AND (
                f.billing_cycle = 'MONTHLY'
                OR (
                    f.billing_cycle = 'ONE_TIME'
                    AND NOT EXISTS (
                        SELECT 1
                        FROM receivable r
                        WHERE r.fee_category_id = f.id
                    )
                )
            )
            AND (
                f.calculation_method = 'FIXED'
                OR (
                    f.calculation_method = 'PER_AREA'
                    AND a.area IS NOT NULL
                )
            )
      )
    """, nativeQuery = true)
    List<Long> findHouseholdIdsToGenerate();

    @Query("SELECT DISTINCT r.household.id FROM Receivable r WHERE r.billingPeriod.id = :billingPeriodId")
    List<Long> findHouseholdIdsByBillingPeriodId(@Param("billingPeriodId") Long billingPeriodId);

    /**
     * Các khoản MANUAL (điện, nước, internet, gửi xe) đang áp dụng, kèm số khoản và số tiền đã có trong kỳ.
     * Khoản chưa có số liệu vẫn được trả về với số lượng 0.
     */
    @Query(value = """
    SELECT
        f.id AS "feeCategoryId",
        f.code AS "feeCode",
        f.name AS "feeName",
        COUNT(r.id) AS "receivableCount",
        COALESCE(SUM(r.amount_due), 0) AS "totalAmount",
        NOT EXISTS (
            SELECT 1
            FROM utility_rate ur
            WHERE ur.fee_category_id = f.id
              AND ur.input_mode = 'QUANTITY'
              AND ur.service_type LIKE 'PARKING%'
        ) AS "inputRequired"
    FROM fee_category f
    LEFT JOIN receivable r
           ON r.fee_category_id = f.id
          AND r.billing_period_id = :billingPeriodId
    WHERE f.calculation_method = 'MANUAL'
    GROUP BY f.id, f.code, f.name, f.fee_kind, f.is_active
    HAVING (f.fee_kind = 'MANDATORY' AND f.is_active = TRUE) OR COUNT(r.id) > 0
    ORDER BY f.id
    """, nativeQuery = true)
    List<ManualFeeAggregate> getManualFeeAggregates(@Param("billingPeriodId") Long billingPeriodId);

    @Query(value = """
    SELECT COUNT(*)
    FROM household
    WHERE status = 'INACTIVE'
    """, nativeQuery = true)
    long countInactiveHouseholds();

    @Modifying
    @Query(value = """
    WITH eligible_fee AS (
        SELECT f.*
        FROM fee_category f
        WHERE f.fee_kind = 'MANDATORY'
          AND f.is_active = TRUE
          AND (
              f.billing_cycle = 'MONTHLY'
              OR (
                  f.billing_cycle = 'ONE_TIME'
                  AND NOT EXISTS (
                      SELECT 1
                      FROM receivable r
                      WHERE r.fee_category_id = f.id
                  )
              )
          )
    )
    INSERT INTO receivable (
        household_id,
        fee_category_id,
        billing_period_id,
        quantity,
        unit_price_applied,
        amount_due,
        due_date,
        created_by
    )
    SELECT
        h.id,
        f.id,
        bp.id,
        CASE
            WHEN f.calculation_method = 'PER_AREA'
                THEN a.area
            ELSE NULL
        END,
        f.unit_price,
        CASE
            WHEN f.calculation_method = 'PER_AREA'
                THEN ROUND(a.area * f.unit_price, 0)
            WHEN f.calculation_method = 'FIXED'
                THEN ROUND(f.unit_price, 0)
        END,
        MAKE_DATE(
            EXTRACT(YEAR FROM bp.start_date)::INTEGER,
            EXTRACT(MONTH FROM bp.start_date)::INTEGER,
            f.due_day::INTEGER
        ),
        :createdBy
    FROM household h
    LEFT JOIN apartment a ON a.id = h.apartment_id
    CROSS JOIN eligible_fee f
    JOIN billing_period bp ON bp.id = :billingPeriodId
    WHERE h.status = 'ACTIVE'
      AND (
          (f.calculation_method = 'PER_AREA' AND a.area IS NOT NULL)
          OR f.calculation_method = 'FIXED'
      )
    """, nativeQuery = true)
    int generateReceivables(
            @Param("billingPeriodId") Long billingPeriodId,
            @Param("createdBy") Long createdBy
    );

    @Modifying
    @Query(value = """
    INSERT INTO receivable (
        household_id,
        fee_category_id,
        billing_period_id,
        quantity,
        unit_price_applied,
        amount_due,
        due_date,
        created_by
    )
    SELECT
        h.id,
        f.id,
        bp.id,
        CASE
            WHEN f.calculation_method = 'PER_AREA'
                THEN a.area
            ELSE NULL
        END,
        f.unit_price,
        CASE
            WHEN f.calculation_method = 'PER_AREA'
                THEN ROUND(a.area * f.unit_price, 0)
            WHEN f.calculation_method = 'FIXED'
                THEN ROUND(f.unit_price, 0)
        END,
        MAKE_DATE(
            EXTRACT(YEAR FROM bp.start_date)::INTEGER,
            EXTRACT(MONTH FROM bp.start_date)::INTEGER,
            LEAST(COALESCE(f.due_day, 28), EXTRACT(DAY FROM bp.end_date)::INTEGER)::INTEGER
        ),
        :createdBy
    FROM household h
    LEFT JOIN apartment a ON a.id = h.apartment_id
    JOIN fee_category f ON f.id IN (:feeCategoryIds)
    JOIN billing_period bp ON bp.id = :billingPeriodId
    WHERE h.status = 'ACTIVE'
      AND f.fee_kind = 'MANDATORY'
      AND f.is_active = TRUE
      AND (
          (f.calculation_method = 'PER_AREA' AND a.area IS NOT NULL)
          OR f.calculation_method = 'FIXED'
      )
      AND NOT EXISTS (
          SELECT 1
          FROM receivable r
          WHERE r.billing_period_id = bp.id
            AND r.household_id = h.id
            AND r.fee_category_id = f.id
      )
    """, nativeQuery = true)
    int generateReceivablesForFeeCategories(
            @Param("billingPeriodId") Long billingPeriodId,
            @Param("createdBy") Long createdBy,
            @Param("feeCategoryIds") List<Long> feeCategoryIds
    );

    @Query(
            value = """
            SELECT r
            FROM Receivable r
            JOIN FETCH r.household h
            LEFT JOIN FETCH h.apartment a
            JOIN FETCH r.feeCategory f
            WHERE r.billingPeriod.id = :billingPeriodId
              AND (:householdId IS NULL OR h.id = :householdId)
              AND (:feeCategoryId IS NULL OR f.id = :feeCategoryId)
              AND (
                  :keyword = ''
                  OR LOWER(h.householdCode) LIKE CONCAT('%', LOWER(:keyword), '%')
                  OR (a IS NOT NULL AND LOWER(a.apartmentNo) LIKE CONCAT('%', LOWER(:keyword), '%'))
              )
            ORDER BY h.householdCode ASC, f.code ASC, r.id ASC
            """,
            countQuery = """
            SELECT COUNT(r)
            FROM Receivable r
            JOIN r.household h
            LEFT JOIN h.apartment a
            JOIN r.feeCategory f
            WHERE r.billingPeriod.id = :billingPeriodId
              AND (:householdId IS NULL OR h.id = :householdId)
              AND (:feeCategoryId IS NULL OR f.id = :feeCategoryId)
              AND (
                  :keyword = ''
                  OR LOWER(h.householdCode) LIKE CONCAT('%', LOWER(:keyword), '%')
                  OR (a IS NOT NULL AND LOWER(a.apartmentNo) LIKE CONCAT('%', LOWER(:keyword), '%'))
              )
            """
    )
    Page<Receivable> searchReceivables(
            @Param("billingPeriodId") Long billingPeriodId,
            @Param("householdId") Long householdId,
            @Param("feeCategoryId") Long feeCategoryId,
            @Param("keyword") String keyword,
            Pageable pageable
    );

    @Query("""
            SELECT COALESCE(SUM(r.amountDue), 0)
            FROM Receivable r
            JOIN r.household h
            LEFT JOIN h.apartment a
            JOIN r.feeCategory f
            WHERE r.billingPeriod.id = :billingPeriodId
              AND (:householdId IS NULL OR h.id = :householdId)
              AND (:feeCategoryId IS NULL OR f.id = :feeCategoryId)
              AND (
                  :keyword = ''
                  OR LOWER(h.householdCode) LIKE CONCAT('%', LOWER(:keyword), '%')
                  OR (a IS NOT NULL AND LOWER(a.apartmentNo) LIKE CONCAT('%', LOWER(:keyword), '%'))
              )
            """)
    BigDecimal sumAmountDue(
            @Param("billingPeriodId") Long billingPeriodId,
            @Param("householdId") Long householdId,
            @Param("feeCategoryId") Long feeCategoryId,
            @Param("keyword") String keyword
    );

    /*
     * US-21/24/25: các khoản bắt buộc dùng để tổng hợp số phải đóng và dư nợ theo hộ.
     * Khoản tự nguyện (VOLUNTARY) không bao giờ được tính vào công nợ.
     */
    @Query("""
            SELECT h.id AS householdId,
                   h.householdCode AS householdCode,
                   a.apartmentNo AS apartmentNo,
                   r.amountDue AS amountDue,
                   r.dueDate AS dueDate
            FROM Receivable r
            JOIN r.household h
            LEFT JOIN h.apartment a
            JOIN r.feeCategory f
            WHERE r.billingPeriod.id = :billingPeriodId
              AND f.feeKind = com.example.bluemoon.model.enums.FeeKind.MANDATORY
              AND h.status = 'ACTIVE'
            ORDER BY h.householdCode ASC, h.id ASC
            """)
    List<ReceivableDueRow> findMandatoryDueRowsOfActiveHouseholds(
            @Param("billingPeriodId") Long billingPeriodId
    );

    @Query("""
            SELECT h.id AS householdId,
                   h.householdCode AS householdCode,
                   a.apartmentNo AS apartmentNo,
                   r.amountDue AS amountDue,
                   r.dueDate AS dueDate
            FROM Receivable r
            JOIN r.household h
            LEFT JOIN h.apartment a
            JOIN r.feeCategory f
            WHERE r.billingPeriod.id = :billingPeriodId
              AND h.id = :householdId
              AND f.feeKind = com.example.bluemoon.model.enums.FeeKind.MANDATORY
            """)
    List<ReceivableDueRow> findMandatoryDueRowsOfHousehold(
            @Param("billingPeriodId") Long billingPeriodId,
            @Param("householdId") Long householdId
    );

    /** Các kỳ thu mà hộ có khoản bắt buộc, kỳ mới nhất đứng trước. */
    @Query("""
            SELECT DISTINCT bp
            FROM Receivable r
            JOIN r.billingPeriod bp
            JOIN r.feeCategory f
            WHERE r.household.id = :householdId
              AND f.feeKind = com.example.bluemoon.model.enums.FeeKind.MANDATORY
            ORDER BY bp.startDate DESC
            """)
    List<BillingPeriod> findBillingPeriodsOfHousehold(
            @Param("householdId") Long householdId
    );

    // ----- US-15/16/17: thu tiền mặt, theo dõi công nợ và tự tra cứu công nợ -----

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM Receivable r JOIN FETCH r.billingPeriod JOIN FETCH r.feeCategory JOIN FETCH r.household WHERE r.id = :id")
    Optional<Receivable> findByIdForUpdate(@Param("id") Long id);

    @Query("""
            SELECT r
            FROM Receivable r
            JOIN FETCH r.household h
            JOIN FETCH r.feeCategory f
            WHERE r.billingPeriod.id = :billingPeriodId
              AND f.feeKind = com.example.bluemoon.model.enums.FeeKind.MANDATORY
            ORDER BY h.householdCode ASC, r.dueDate ASC, r.id ASC
            """)
    List<Receivable> findMandatoryByBillingPeriodId(@Param("billingPeriodId") Long billingPeriodId);

    @Query("""
            SELECT r
            FROM Receivable r
            JOIN FETCH r.billingPeriod bp
            JOIN FETCH r.feeCategory f
            WHERE r.household.id = :householdId
              AND f.feeKind = com.example.bluemoon.model.enums.FeeKind.MANDATORY
              AND (:billingPeriodId IS NULL OR bp.id = :billingPeriodId)
            ORDER BY r.dueDate ASC, r.id ASC
            """)
    List<Receivable> findMandatoryByHouseholdId(
            @Param("householdId") Long householdId,
            @Param("billingPeriodId") Long billingPeriodId
    );
}
