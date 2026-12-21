package com.example.bluemoon.repository;

import com.example.bluemoon.model.DonationRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;

import java.math.BigDecimal;
import java.util.List;

public interface DonationRecordRepository extends JpaRepository<DonationRecord, Long> {

    interface CampaignStatsProjection {
        Long getCampaignId();
        BigDecimal getTotalCollected();
        Long getDonorCount();
    }

    @Query("""
            SELECT d.campaign.id AS campaignId,
                   COALESCE(SUM(d.amount), 0) AS totalCollected,
                   COUNT(d.id) AS donorCount
            FROM DonationRecord d
            WHERE d.campaign.id IN :campaignIds
            GROUP BY d.campaign.id
            """)
    List<CampaignStatsProjection> getStatsByCampaignIds(@Param("campaignIds") List<Long> campaignIds);

    @Query("""
            SELECT d.campaign.id AS campaignId,
                   COALESCE(SUM(d.amount), 0) AS totalCollected,
                   COUNT(d.id) AS donorCount
            FROM DonationRecord d
            WHERE d.campaign.id = :campaignId
            GROUP BY d.campaign.id
            """)
    CampaignStatsProjection getStatsByCampaignId(@Param("campaignId") Long campaignId);

    @Query(
            value = """
            SELECT d
            FROM DonationRecord d
            LEFT JOIN FETCH d.household h
            LEFT JOIN FETCH h.apartment a
            JOIN FETCH d.recordedBy u
            WHERE d.campaign.id = :campaignId
              AND (:householdId IS NULL OR h.id = :householdId)
              AND (:keyword = ''
                   OR LOWER(d.donorName) LIKE CONCAT('%', LOWER(:keyword), '%')
                   OR (h IS NOT NULL AND (
                       LOWER(h.householdCode) LIKE CONCAT('%', LOWER(:keyword), '%')
                       OR (a IS NOT NULL AND LOWER(a.apartmentNo) LIKE CONCAT('%', LOWER(:keyword), '%'))
                   )))
            ORDER BY d.donationDate DESC, d.id DESC
            """,
            countQuery = """
            SELECT COUNT(d)
            FROM DonationRecord d
            LEFT JOIN d.household h
            LEFT JOIN h.apartment a
            WHERE d.campaign.id = :campaignId
              AND (:householdId IS NULL OR h.id = :householdId)
              AND (:keyword = ''
                   OR LOWER(d.donorName) LIKE CONCAT('%', LOWER(:keyword), '%')
                   OR (h IS NOT NULL AND (
                       LOWER(h.householdCode) LIKE CONCAT('%', LOWER(:keyword), '%')
                       OR (a IS NOT NULL AND LOWER(a.apartmentNo) LIKE CONCAT('%', LOWER(:keyword), '%'))
                   )))
            """
    )
    Page<DonationRecord> searchByCampaign(
            @Param("campaignId") Long campaignId,
            @Param("householdId") Long householdId,
            @Param("keyword") String keyword,
            Pageable pageable
    );

    @Query(
            value = """
            SELECT d
            FROM DonationRecord d
            JOIN FETCH d.campaign c
            WHERE d.household.id = :householdId
            ORDER BY d.donationDate DESC, d.id DESC
            """,
            countQuery = """
            SELECT COUNT(d)
            FROM DonationRecord d
            WHERE d.household.id = :householdId
            """
    )
    Page<DonationRecord> findByHouseholdId(
            @Param("householdId") Long householdId,
            Pageable pageable
    );
}
