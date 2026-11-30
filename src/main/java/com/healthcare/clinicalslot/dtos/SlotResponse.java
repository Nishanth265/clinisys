package com.healthcare.clinicalslot.dtos;

import com.healthcare.clinicalslot.enums.SlotStatus;

import java.time.LocalDateTime;

public record SlotResponse(
         Long id,
         Long doctorId,
         LocalDateTime startTime,
         LocalDateTime endTime,
         SlotStatus status

) {
}
