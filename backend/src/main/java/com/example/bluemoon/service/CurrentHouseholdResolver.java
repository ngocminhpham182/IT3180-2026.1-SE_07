package com.example.bluemoon.service;

import com.example.bluemoon.exception.ResidentLinkRequiredException;
import com.example.bluemoon.model.AppUser;
import com.example.bluemoon.model.Household;
import com.example.bluemoon.model.Resident;
import com.example.bluemoon.repository.ResidentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** Xác định hộ gia đình của tài khoản cư dân đang đăng nhập (gọi bên trong transaction). */
@Component
@RequiredArgsConstructor
public class CurrentHouseholdResolver {

    private final ResidentRepository residentRepository;

    public Household resolve(AppUser currentUser) {
        if (currentUser == null || currentUser.getResidentId() == null) {
            throw new ResidentLinkRequiredException();
        }

        Resident resident = residentRepository
                .findByIdAndDeletedAtIsNull(currentUser.getResidentId())
                .orElseThrow(ResidentLinkRequiredException::new);

        Household household = resident.getHousehold();
        if (household == null || household.getDeletedAt() != null) {
            throw new ResidentLinkRequiredException();
        }
        return household;
    }
}
