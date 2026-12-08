package com.example.bluemoon.repository;

import com.example.bluemoon.dto.HouseholdListItemResponse;
import com.example.bluemoon.model.Household;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface HouseholdRepository extends JpaRepository<Household, Long> {

    boolean existsByHouseholdCodeAndDeletedAtIsNull(String householdCode);

    boolean existsByApartmentNoAndDeletedAtIsNull(String apartmentNo);

    boolean existsByHouseholdCodeAndDeletedAtIsNullAndIdNot(
            String householdCode,
            Long id
    );

    boolean existsByApartmentNoAndDeletedAtIsNullAndIdNot(
            String apartmentNo,
            Long id
    );

    @EntityGraph(attributePaths = "residents")
    Optional<Household> findByIdAndDeletedAtIsNull(Long id);

    @Query(
            value = """
        SELECT
            h.id AS id,
            h.household_code AS householdCode,
            h.apartment_no AS apartmentNo,
            h.floor AS floor,
            h.status AS status,
            r.full_name AS headName
        FROM household h
        LEFT JOIN resident r
            ON r.household_id = h.id
            AND r.is_head = true
            AND r.deleted_at IS NULL
        WHERE h.deleted_at IS NULL
          AND (
                CAST(:keyword AS TEXT) IS NULL
                OR LOWER(h.household_code) LIKE
                   '%' || LOWER(CAST(:keyword AS TEXT)) || '%'
                OR LOWER(h.apartment_no) LIKE
                   '%' || LOWER(CAST(:keyword AS TEXT)) || '%'
          )
          AND (
                CAST(:status AS TEXT) = 'ALL'
                OR h.status = CAST(:status AS TEXT)
          )
        ORDER BY h.household_code ASC
        """,
            countQuery = """
        SELECT COUNT(*)
        FROM household h
        WHERE h.deleted_at IS NULL
          AND (
                CAST(:keyword AS TEXT) IS NULL
                OR LOWER(h.household_code) LIKE
                   '%' || LOWER(CAST(:keyword AS TEXT)) || '%'
                OR LOWER(h.apartment_no) LIKE
                   '%' || LOWER(CAST(:keyword AS TEXT)) || '%'
          )
          AND (
                CAST(:status AS TEXT) = 'ALL'
                OR h.status = CAST(:status AS TEXT)
          )
        """,
            nativeQuery = true
    )
    Page<HouseholdListItemResponse> searchHouseholds(
            @Param("keyword") String keyword,
            @Param("status") String status,
            Pageable pageable
    );

    @Query(
            value = """
        SELECT
            h.id AS id,
            h.household_code AS householdCode,
            h.apartment_no AS apartmentNo,
            h.floor AS floor,
            h.status AS status,
            r.full_name AS headName
        FROM household h
        LEFT JOIN resident r
            ON r.household_id = h.id
            AND r.is_head = true
            AND r.deleted_at IS NULL
        WHERE h.deleted_at IS NULL
          AND (
                LOWER(h.household_code) LIKE '%' || LOWER(CAST(:keyword AS TEXT)) || '%'
                OR LOWER(h.apartment_no) LIKE '%' || LOWER(CAST(:keyword AS TEXT)) || '%'
          )
        ORDER BY h.household_code ASC
        LIMIT :limit
        """,
            nativeQuery = true
    )
    List<HouseholdListItemResponse> quickSearchHouseholds(
            @Param("keyword") String keyword,
            @Param("limit") int limit
    );

    @Query(
            value = """
        SELECT COUNT(*)
        FROM household h
        WHERE h.deleted_at IS NULL
          AND (
                LOWER(h.household_code) LIKE '%' || LOWER(CAST(:keyword AS TEXT)) || '%'
                OR LOWER(h.apartment_no) LIKE '%' || LOWER(CAST(:keyword AS TEXT)) || '%'
          )
        """,
            nativeQuery = true
    )
    long countQuickSearchHouseholds(@Param("keyword") String keyword);

    // ----- US-24/25/26: xác định hộ nhận thông báo -----

    List<Household> findByStatusAndDeletedAtIsNullOrderByHouseholdCodeAsc(String status);

    List<Household> findByIdInAndDeletedAtIsNull(Collection<Long> ids);

    List<Household> findByFloorInAndStatusAndDeletedAtIsNullOrderByHouseholdCodeAsc(
            Collection<Short> floors,
            String status
    );

    /** Hộ có ít nhất một tài khoản cư dân đang hoạt động (nhận được thông báo trong ứng dụng). */
    @Query("""
            SELECT DISTINCT r.household.id
            FROM AppUser u
            JOIN u.roles role
            JOIN Resident r ON r.id = u.residentId
            WHERE u.active = TRUE
              AND role.code = 'RESIDENT'
              AND r.deletedAt IS NULL
            """)
    Set<Long> findHouseholdIdsWithActiveResidentAccount();

    /** Hộ mà chủ hộ có số điện thoại liên hệ. */
    @Query("""
            SELECT DISTINCT r.household.id
            FROM Resident r
            WHERE r.head = TRUE
              AND r.deletedAt IS NULL
              AND r.phone IS NOT NULL
              AND TRIM(r.phone) <> ''
            """)
    Set<Long> findHouseholdIdsWithHeadPhone();

    // ----- US-07: tra cứu hộ gia đình cho cơ quan chức năng -----

    @Query("""
            SELECT DISTINCT h
            FROM Household h
            LEFT JOIN FETCH h.residents r
            WHERE h.deletedAt IS NULL
              AND LOWER(h.householdCode) LIKE CONCAT('%', LOWER(:keyword), '%')
            ORDER BY h.householdCode ASC
            """)
    List<Household> searchAuthorityByHouseholdCode(@Param("keyword") String keyword);

    @Query("""
            SELECT DISTINCT h
            FROM Household h
            LEFT JOIN FETCH h.residents r
            WHERE h.deletedAt IS NULL
              AND LOWER(h.apartmentNo) LIKE CONCAT('%', LOWER(:keyword), '%')
            ORDER BY h.householdCode ASC
            """)
    List<Household> searchAuthorityByApartmentNo(@Param("keyword") String keyword);

    @Query("""
            SELECT DISTINCT h
            FROM Household h
            LEFT JOIN FETCH h.residents r
            WHERE h.deletedAt IS NULL
              AND (
                  LOWER(h.householdCode) LIKE CONCAT('%', LOWER(:keyword), '%')
                  OR LOWER(h.apartmentNo) LIKE CONCAT('%', LOWER(:keyword), '%')
              )
            ORDER BY h.householdCode ASC
            """)
    List<Household> searchAuthorityHouseholdsAuto(@Param("keyword") String keyword);
}
