package com.healthcare.clinicalslot.service;

import com.healthcare.clinicalslot.dtos.CreateSlotRequest;
import com.healthcare.clinicalslot.dtos.DoctorResponse;
import com.healthcare.clinicalslot.dtos.SlotResponse;
import com.healthcare.clinicalslot.entity.Doctor;
import com.healthcare.clinicalslot.entity.Slot;
import com.healthcare.clinicalslot.enums.SlotStatus;
import com.healthcare.clinicalslot.exception.SlotOverLapException;
import com.healthcare.clinicalslot.repository.SlotRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SlotService {

    private final SlotRepository slotRepository;

    private final DoctorService doctorService;

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public SlotResponse createSlot(Long doctorId, CreateSlotRequest request) {
        Doctor doctor = doctorService.lockDoctor(doctorId);
        if (slotRepository.existsByDoctorIdAndStartTimeLessThanAndEndTimeGreaterThan
                (doctorId, request.endTime(),
                        request.startTime())) {
            throw new SlotOverLapException("Slot is already there for this time");
        }

        Slot slot = slotRepository.save(Slot.builder()
                .doctor(doctor)
                .startTime(request.startTime())
                .endTime(request.endTime())
                .status(SlotStatus.AVAILABLE)
                .build());
        return toResponse(slot);
    }

    @Transactional(readOnly = true)
    public List<SlotResponse> listFreeSlots(Long doctorId, LocalDate date) {
        DoctorResponse doctor = doctorService.getById(doctorId);
        List<Slot> slot = slotRepository.findFreeSlots(doctorId, SlotStatus.AVAILABLE, date.atStartOfDay(),
                date.plusDays(1).atStartOfDay());
        return slot.stream().map(this::toResponse).toList();

    }

    private SlotResponse toResponse(Slot slot) {
        return new SlotResponse(slot.getId(), slot.getDoctor().getId(),
                slot.getStartTime(), slot.getEndTime(), slot.getStatus());

    }
}
