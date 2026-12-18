package com.example.bluemoon.repository;

import com.example.bluemoon.model.Apartment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ApartmentRepository extends JpaRepository<Apartment, Long> {

    boolean existsByApartmentNo(String apartmentNo);

    boolean existsByApartmentNoAndIdNot(String apartmentNo, Long id);

    @Query(
            value = """
            SELECT a
            FROM Apartment a
            WHERE (
                  :keyword = ''
                  OR LOWER(a.apartmentNo) LIKE CONCAT('%', LOWER(:keyword), '%')
              )
              AND (
                  :availableOnly = FALSE
                  OR NOT EXISTS (
                      SELECT 1
                      FROM Household h
                      WHERE h.apartment = a
                        AND (:excludeHouseholdId = -1L OR h.id <> :excludeHouseholdId)
                  )
              )
            ORDER BY a.apartmentNo ASC
            """,
            countQuery = """
            SELECT COUNT(a)
            FROM Apartment a
            WHERE (
                  :keyword = ''
                  OR LOWER(a.apartmentNo) LIKE CONCAT('%', LOWER(:keyword), '%')
              )
              AND (
                  :availableOnly = FALSE
                  OR NOT EXISTS (
                      SELECT 1
                      FROM Household h
                      WHERE h.apartment = a
                        AND (:excludeHouseholdId = -1L OR h.id <> :excludeHouseholdId)
                  )
              )
            """
    )
    Page<Apartment> searchApartments(
            @Param("keyword") String keyword,
            @Param("availableOnly") boolean availableOnly,
            @Param("excludeHouseholdId") Long excludeHouseholdId,
            Pageable pageable
    );
}
