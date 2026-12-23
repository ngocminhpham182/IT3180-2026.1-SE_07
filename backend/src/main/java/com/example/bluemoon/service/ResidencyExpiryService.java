package com.example.bluemoon.service;

import com.example.bluemoon.model.Resident;
import com.example.bluemoon.model.ResidentMovement;
import com.example.bluemoon.model.enums.MovementType;
import com.example.bluemoon.model.enums.ResidencyStatus;
import com.example.bluemoon.repository.ResidentMovementRepository;
import com.example.bluemoon.repository.ResidentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

/**
 * Kết thúc các khai báo tạm vắng / tạm trú đã hết thời hạn (US-03, US-06).
 * Lịch sử biến động không thêm dòng mới: khoảng thời gian đã có sẵn ở biến động khai báo.
 */
@Service
@RequiredArgsConstructor
public class ResidencyExpiryService {

    private final ResidentRepository residentRepository;
    private final ResidentMovementRepository residentMovementRepository;
    private final Clock clock;

    /** @return số nhân khẩu được cập nhật tình trạng cư trú */
    @Transactional
    public int endExpiredStatuses() {
        List<Resident> expired = residentRepository.findExpiredForUpdate(LocalDate.now(clock));
        for (Resident resident : expired) {
            resident.endExpiredStatus(isGuest(resident));
        }
        residentRepository.saveAll(expired);
        return expired.size();
    }

    /** Khách tạm trú: hồ sơ được tạo bằng khai báo tạm trú (biến động ban đầu) và chưa có biến động nào khác. */
    private boolean isGuest(Resident resident) {
        return resident.getStatus() == ResidencyStatus.TEMPORARY_RESIDENCE
                && residentMovementRepository
                .findFirstByResident_IdOrderByEffectiveDateDescRecordedAtDescIdDesc(resident.getId())
                .filter(ResidentMovement::isInitial)
                .filter(movement -> movement.getMovementType() == MovementType.TEMPORARY_RESIDENCE)
                .isPresent();
    }
}
