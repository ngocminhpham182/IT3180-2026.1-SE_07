package com.example.bluemoon.service;

import com.example.bluemoon.dto.*;
import com.example.bluemoon.exception.DuplicateException;
import com.example.bluemoon.exception.ResourceNotFoundException;
import com.example.bluemoon.model.Apartment;
import com.example.bluemoon.model.Household;
import com.example.bluemoon.repository.ApartmentRepository;
import com.example.bluemoon.repository.HouseholdRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class ApartmentService {

    private final ApartmentRepository apartmentRepository;
    private final HouseholdRepository householdRepository;

    @Transactional
    public ApartmentResponse createApartment(CreateApartmentRequest request) {
        String apartmentNo = request.apartmentNo().trim().toUpperCase(Locale.ROOT);

        if (apartmentRepository.existsByApartmentNo(apartmentNo)) {
            throw new DuplicateException("apartmentNo", "Số căn hộ đã tồn tại");
        }

        Apartment apartment = Apartment.builder()
                .apartmentNo(apartmentNo)
                .floor(request.floor())
                .area(request.area())
                .build();

        apartmentRepository.saveAndFlush(apartment);
        return toResponse(apartment, null);
    }

    @Transactional(readOnly = true)
    public PageResponse<ApartmentResponse> getApartments(
            String keyword,
            boolean availableOnly,
            Long excludeHouseholdId,
            int page,
            int size
    ) {
        String normalizedKeyword = (keyword == null) ? "" : keyword.trim();
        long excludedId = (excludeHouseholdId == null) ? -1L : excludeHouseholdId;
        Pageable pageable = PageRequest.of(page - 1, size);

        Page<Apartment> result = apartmentRepository.searchApartments(
                normalizedKeyword,
                availableOnly,
                excludedId,
                pageable
        );

        List<Long> apartmentIds = result.getContent().stream().map(Apartment::getId).toList();
        Map<Long, Household> householdByApartmentId = new HashMap<>();
        if (!apartmentIds.isEmpty()) {
            for (Household h : householdRepository.findByApartment_IdIn(apartmentIds)) {
                if (h.getApartment() != null) {
                    householdByApartmentId.putIfAbsent(h.getApartment().getId(), h);
                }
            }
        }

        List<ApartmentResponse> items = result.getContent().stream()
                .map(a -> toResponse(a, householdByApartmentId.get(a.getId())))
                .toList();

        return new PageResponse<>(
                items,
                page,
                size,
                result.getTotalElements(),
                result.getTotalPages()
        );
    }

    @Transactional(readOnly = true)
    public ApartmentResponse getApartmentById(Long id) {
        Apartment apartment = apartmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy căn hộ"));

        Household household = householdRepository.findFirstByApartment_Id(id)
                .orElse(null);

        return toResponse(apartment, household);
    }

    @Transactional
    public ApartmentResponse updateApartment(Long id, UpdateApartmentRequest request) {
        Apartment apartment = apartmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy căn hộ"));

        String apartmentNo = request.apartmentNo().trim().toUpperCase(Locale.ROOT);

        if (apartmentRepository.existsByApartmentNoAndIdNot(apartmentNo, id)) {
            throw new DuplicateException("apartmentNo", "Số căn hộ đã tồn tại");
        }

        apartment.setApartmentNo(apartmentNo);
        apartment.setFloor(request.floor());
        apartment.setArea(request.area());

        apartmentRepository.saveAndFlush(apartment);

        Household household = householdRepository.findFirstByApartment_Id(id)
                .orElse(null);

        return toResponse(apartment, household);
    }

    private ApartmentResponse toResponse(Apartment apartment, Household household) {
        return new ApartmentResponse(
                apartment.getId(),
                apartment.getApartmentNo(),
                apartment.getFloor(),
                apartment.getArea(),
                household != null,
                household != null ? household.getId() : null,
                household != null ? household.getHouseholdCode() : null,
                apartment.getCreatedAt(),
                apartment.getUpdatedAt()
        );
    }
}
