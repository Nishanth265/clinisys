package com.healthcare.clinicalslot.service;

import com.healthcare.clinicalslot.dtos.*;
import com.healthcare.clinicalslot.entity.Doctor;
import com.healthcare.clinicalslot.entity.Slot;
import com.healthcare.clinicalslot.entity.User;
import com.healthcare.clinicalslot.enums.SlotStatus;
import com.healthcare.clinicalslot.enums.UserRole;
import com.healthcare.clinicalslot.exception.*;
import com.healthcare.clinicalslot.repository.SlotRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SlotService {

    private final SlotRepository slotRepository;

    private final DoctorService doctorService;

    private final UserService userService;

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

    @Transactional
    public SlotResponse bookSlot(Long slotId, Long patientId){

        Slot slot = slotRepository.findById(slotId).orElseThrow(()->new SlotNotFoundException("Slot with "+slotId+" is not present"));

        if (slot.getStartTime().isBefore(LocalDateTime.now())) {
            throw new SlotNotAvailableException("Slot is Not Available");
        }

        User patient = userService.getById(patientId);

        if(!patient.getRole().equals(UserRole.PATIENT))
            throw new NotPatientException("User "+ patientId +" is not a patient");

        int updated = slotRepository.bookIfAvailable(slotId,patient,LocalDateTime.now(),SlotStatus.BOOKED,SlotStatus.AVAILABLE);

        if(updated==0)
            throw  new SlotNotAvailableException("Slot is already booked");

        Slot booked = slotRepository.findById(slotId).orElseThrow(
                ()-> new SlotNotFoundException("Slot "+slotId+" not found")
        );


        return toResponse(booked);

    }



    @Transactional(readOnly = true)
    public List<BookedSlotsResponse> bookedSlotsList(Long patientId){

         userService.getById(patientId);
        List<Slot> bookedSlots = slotRepository.findByBookedById(patientId);
        return bookedSlots.stream().map(getbookedSlots -> new BookedSlotsResponse(
                getbookedSlots.getId(),
                getbookedSlots.getDoctor().getUser().getName(),
                getbookedSlots.getDoctor().getSpecialization(),
                getbookedSlots.getStartTime(),
                getbookedSlots.getEndTime(),
                getbookedSlots.getBookedAt()
        )).toList();

    }

    @Transactional(readOnly = true)
    public List<BookedDoctorResponse> bookeddoctors(Long doctorId) {
        doctorService.assertExists(doctorId);
        return slotRepository.findByDoctorIdAndStatus(doctorId,SlotStatus.BOOKED).stream().map(
                bookeddoctors->new BookedDoctorResponse(
                    bookeddoctors.getId(),
                    bookeddoctors.getBookedBy().getId(),
                    bookeddoctors.getBookedBy().getName(),
                    bookeddoctors.getStartTime(),
                    bookeddoctors.getEndTime(),
                    bookeddoctors.getBookedAt()
                )).toList();
    }


    private SlotResponse toResponse(Slot slot) {
        return new SlotResponse(slot.getId(), slot.getDoctor().getId(),
                slot.getStartTime(), slot.getEndTime(), slot.getStatus());

    }
}
