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

    boolean existsByHouseholdCode(String householdCode);

    boolean existsByApartment_Id(Long apartmentId);

    boolean existsByHouseholdCodeAndIdNot(
            String householdCode,
            Long id
    );

    boolean existsByApartment_IdAndIdNot(
            Long apartmentId,
            Long id
    );

    Optional<Household> findFirstByApartment_Id(Long apartmentId);

    List<Household> findByApartment_IdIn(Collection<Long> apartmentIds);

    @EntityGraph(attributePaths = {"residents", "apartment"})
    @Query("SELECT h FROM Household h WHERE h.id = :id")
    Optional<Household> findByIdWithDetails(@Param("id") Long id);

    @EntityGraph(attributePaths = {"residents", "apartment"})
    @Query("SELECT h FROM Household h WHERE h.id = :id")
    Optional<Household> findByIdAndDeletedAtIsNull(@Param("id") Long id);

    @Query(
            value = """
        SELECT
            h.id AS id,
            h.household_code AS householdCode,
            h.apartment_id AS apartmentId,
            a.apartment_no AS apartmentNo,
            a.floor AS floor,
            a.area AS area,
            h.status AS status,
            r.full_name AS headName
        FROM household h
        LEFT JOIN apartment a ON a.id = h.apartment_id
        LEFT JOIN resident r
            ON r.household_id = h.id
            AND r.is_head = true
            AND r.deleted_at IS NULL
        WHERE (
                CAST(:keyword AS TEXT) IS NULL
                OR LOWER(h.household_code) LIKE
                   '%' || LOWER(CAST(:keyword AS TEXT)) || '%'
                OR LOWER(COALESCE(a.apartment_no, '')) LIKE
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
        LEFT JOIN apartment a ON a.id = h.apartment_id
        WHERE (
                CAST(:keyword AS TEXT) IS NULL
                OR LOWER(h.household_code) LIKE
                   '%' || LOWER(CAST(:keyword AS TEXT)) || '%'
                OR LOWER(COALESCE(a.apartment_no, '')) LIKE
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
            h.apartment_id AS apartmentId,
            a.apartment_no AS apartmentNo,
            a.floor AS floor,
            a.area AS area,
            h.status AS status,
            r.full_name AS headName
        FROM household h
        LEFT JOIN apartment a ON a.id = h.apartment_id
        LEFT JOIN resident r
            ON r.household_id = h.id
            AND r.is_head = true
            AND r.deleted_at IS NULL
        WHERE (
                LOWER(h.household_code) LIKE '%' || LOWER(CAST(:keyword AS TEXT)) || '%'
                OR LOWER(COALESCE(a.apartment_no, '')) LIKE '%' || LOWER(CAST(:keyword AS TEXT)) || '%'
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
        LEFT JOIN apartment a ON a.id = h.apartment_id
        WHERE (
                LOWER(h.household_code) LIKE '%' || LOWER(CAST(:keyword AS TEXT)) || '%'
                OR LOWER(COALESCE(a.apartment_no, '')) LIKE '%' || LOWER(CAST(:keyword AS TEXT)) || '%'
          )
        """,
            nativeQuery = true
    )
    long countQuickSearchHouseholds(@Param("keyword") String keyword);

    // ----- US-24/25/26: xác định hộ nhận thông báo -----

    @Query("SELECT h FROM Household h WHERE h.status = :status ORDER BY h.householdCode ASC")
    List<Household> findByStatusAndDeletedAtIsNullOrderByHouseholdCodeAsc(@Param("status") String status);

    @Query("SELECT h FROM Household h WHERE h.id IN :ids")
    List<Household> findByIdInAndDeletedAtIsNull(@Param("ids") Collection<Long> ids);

    @Query("""
            SELECT h FROM Household h
            JOIN h.apartment a
            WHERE a.floor IN :floors
              AND h.status = :status
            ORDER BY h.householdCode ASC
            """)
    List<Household> findByApartment_FloorInAndStatusAndDeletedAtIsNullOrderByHouseholdCodeAsc(
            @Param("floors") Collection<Short> floors,
            @Param("status") String status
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
            LEFT JOIN FETCH h.apartment a
            WHERE LOWER(h.householdCode) LIKE CONCAT('%', LOWER(:keyword), '%')
            ORDER BY h.householdCode ASC
            """)
    List<Household> searchAuthorityByHouseholdCode(@Param("keyword") String keyword);

    @Query("""
            SELECT DISTINCT h
            FROM Household h
            LEFT JOIN FETCH h.residents r
            LEFT JOIN FETCH h.apartment a
            WHERE LOWER(a.apartmentNo) LIKE CONCAT('%', LOWER(:keyword), '%')
            ORDER BY h.householdCode ASC
            """)
    List<Household> searchAuthorityByApartmentNo(@Param("keyword") String keyword);

    @Query("""
            SELECT DISTINCT h
            FROM Household h
            LEFT JOIN FETCH h.residents r
            LEFT JOIN FETCH h.apartment a
            WHERE LOWER(h.householdCode) LIKE CONCAT('%', LOWER(:keyword), '%')
               OR LOWER(a.apartmentNo) LIKE CONCAT('%', LOWER(:keyword), '%')
            ORDER BY h.householdCode ASC
            """)
    List<Household> searchAuthorityHouseholdsAuto(@Param("keyword") String keyword);
}
