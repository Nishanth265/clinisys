package com.healthcare.clinicalslot.controller;

import com.healthcare.clinicalslot.dtos.BookRequest;
import com.healthcare.clinicalslot.dtos.SlotResponse;
import com.healthcare.clinicalslot.service.SlotService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/slots")
@RequiredArgsConstructor
public class BookingController {

    private final SlotService slotService;

    @PostMapping("/{slotId}/book")
    public SlotResponse book(@PathVariable Long slotId, @Valid @RequestBody BookRequest bookRequest){
        return slotService.bookSlot(slotId,bookRequest.patientId());
    }
}
