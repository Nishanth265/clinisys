package com.healthcare.clinicalslot.dtos;

import java.time.LocalDateTime;

public record BookedSlotsResponse(
        Long slotId,
        String doctorName,
        String specialization,
        LocalDateTime startTime,
        LocalDateTime endTime,
        LocalDateTime bookedAt
) {
}
