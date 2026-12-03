package com.healthcare.clinicalslot.dtos;

import java.time.LocalDateTime;

public record BookedDoctorResponse(
        Long slotId,
        Long patientId,
        String patientName,
        LocalDateTime startTime,
        LocalDateTime endTime,
        LocalDateTime bookedAt
) {
}
