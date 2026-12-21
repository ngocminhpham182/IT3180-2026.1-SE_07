package com.example.bluemoon.repository;

import com.example.bluemoon.model.PaymentReceipt;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;

public interface PaymentReceiptRepository extends JpaRepository<PaymentReceipt, Long> {

    @EntityGraph(attributePaths = {
            "household",
            "createdBy",
            "details",
            "details.receivable",
            "details.receivable.feeCategory",
            "details.receivable.billingPeriod"
    })
    @Query("SELECT r FROM PaymentReceipt r WHERE r.id = :id")
    Optional<PaymentReceipt> findByIdWithDetails(@Param("id") Long id);

    @EntityGraph(attributePaths = {
            "household",
            "createdBy",
            "details",
            "details.receivable",
            "details.receivable.feeCategory",
            "details.receivable.billingPeriod"
    })
    @Query("SELECT r FROM PaymentReceipt r WHERE r.id = :id AND r.household.id = :householdId")
    Optional<PaymentReceipt> findByIdAndHouseholdIdWithDetails(
            @Param("id") Long id,
            @Param("householdId") Long householdId
    );

    @Query(
            value = """
            SELECT r
            FROM PaymentReceipt r
            JOIN FETCH r.household h
            LEFT JOIN FETCH h.apartment a
            JOIN FETCH r.createdBy u
            WHERE (:keyword = ''
                   OR LOWER(r.receiptCode) LIKE CONCAT('%', LOWER(:keyword), '%')
                   OR LOWER(h.householdCode) LIKE CONCAT('%', LOWER(:keyword), '%')
                   OR (a IS NOT NULL AND LOWER(a.apartmentNo) LIKE CONCAT('%', LOWER(:keyword), '%')))
              AND (CAST(:fromDate AS date) IS NULL OR r.paymentDate >= :fromDate)
              AND (CAST(:toDate AS date) IS NULL OR r.paymentDate <= :toDate)
            ORDER BY r.paymentDate DESC, r.id DESC
            """,
            countQuery = """
            SELECT COUNT(r)
            FROM PaymentReceipt r
            JOIN r.household h
            LEFT JOIN h.apartment a
            WHERE (:keyword = ''
                   OR LOWER(r.receiptCode) LIKE CONCAT('%', LOWER(:keyword), '%')
                   OR LOWER(h.householdCode) LIKE CONCAT('%', LOWER(:keyword), '%')
                   OR (a IS NOT NULL AND LOWER(a.apartmentNo) LIKE CONCAT('%', LOWER(:keyword), '%')))
              AND (CAST(:fromDate AS date) IS NULL OR r.paymentDate >= :fromDate)
              AND (CAST(:toDate AS date) IS NULL OR r.paymentDate <= :toDate)
            """
    )
    Page<PaymentReceipt> searchReceipts(
            @Param("keyword") String keyword,
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate,
            Pageable pageable
    );

    @Query(
            value = """
            SELECT r
            FROM PaymentReceipt r
            JOIN FETCH r.createdBy u
            WHERE r.household.id = :householdId
              AND (:year IS NULL OR YEAR(r.paymentDate) = :year)
            ORDER BY r.paymentDate DESC, r.id DESC
            """,
            countQuery = """
            SELECT COUNT(r)
            FROM PaymentReceipt r
            WHERE r.household.id = :householdId
              AND (:year IS NULL OR YEAR(r.paymentDate) = :year)
            """
    )
    Page<PaymentReceipt> findByHouseholdIdAndYear(
            @Param("householdId") Long householdId,
            @Param("year") Integer year,
            Pageable pageable
    );

    Optional<PaymentReceipt> findTopByReceiptCodeStartingWithOrderByReceiptCodeDesc(String prefix);
}
