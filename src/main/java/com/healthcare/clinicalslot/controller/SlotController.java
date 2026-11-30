package com.healthcare.clinicalslot.controller;

import com.healthcare.clinicalslot.dtos.CreateSlotRequest;
import com.healthcare.clinicalslot.dtos.SlotResponse;
import com.healthcare.clinicalslot.service.SlotService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/doctors/{doctorId}/slots")
@RequiredArgsConstructor
public class SlotController {

    private final SlotService slotService;

    @PostMapping
    public ResponseEntity<SlotResponse> createSlot(@PathVariable Long doctorId, @Valid @RequestBody CreateSlotRequest slotRequest){
        return  ResponseEntity.status(201).body(slotService.createSlot(doctorId,slotRequest));
    }

    @GetMapping
    public List<SlotResponse> lists(@PathVariable Long doctorId,@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date){

        List<SlotResponse> availableSlots = slotService.listFreeSlots(doctorId,date);

        return availableSlots;


    }

    }