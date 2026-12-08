package com.example.bluemoon.repository;

import com.example.bluemoon.model.DonationCampaign;
import com.example.bluemoon.model.enums.DonationCampaignStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface DonationCampaignRepository extends JpaRepository<DonationCampaign, Long> {

    boolean existsByCode(String code);

    @EntityGraph(attributePaths = {"createdBy"})
    @Query("SELECT c FROM DonationCampaign c WHERE c.id = :id")
    Optional<DonationCampaign> findByIdWithCreator(@Param("id") Long id);

    @Query(
            value = """
            SELECT c
            FROM DonationCampaign c
            WHERE (:status IS NULL OR c.status = :status)
              AND (:keyword = ''
                   OR LOWER(c.code) LIKE CONCAT('%', LOWER(:keyword), '%')
                   OR LOWER(c.title) LIKE CONCAT('%', LOWER(:keyword), '%'))
            ORDER BY c.createdAt DESC, c.id DESC
            """,
            countQuery = """
            SELECT COUNT(c)
            FROM DonationCampaign c
            WHERE (:status IS NULL OR c.status = :status)
              AND (:keyword = ''
                   OR LOWER(c.code) LIKE CONCAT('%', LOWER(:keyword), '%')
                   OR LOWER(c.title) LIKE CONCAT('%', LOWER(:keyword), '%'))
            """
    )
    Page<DonationCampaign> searchCampaigns(
            @Param("status") DonationCampaignStatus status,
            @Param("keyword") String keyword,
            Pageable pageable
    );
}
