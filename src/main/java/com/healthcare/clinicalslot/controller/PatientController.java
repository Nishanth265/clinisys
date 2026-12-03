package com.healthcare.clinicalslot.controller;

import com.healthcare.clinicalslot.dtos.BookedSlotsResponse;
import com.healthcare.clinicalslot.service.SlotService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/patients/{patientId}/bookings")
@RequiredArgsConstructor
public class PatientController {

    private final SlotService slotService;

    @GetMapping
    public List<BookedSlotsResponse> bookings(@PathVariable Long patientId) {
        return slotService.bookedSlotsList(patientId);
    }

}
