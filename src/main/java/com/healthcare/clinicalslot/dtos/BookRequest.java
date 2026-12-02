package com.healthcare.clinicalslot.dtos;

import jakarta.validation.constraints.NotNull;

public record BookRequest(
        @NotNull(message = "Patient Id is required")
        Long patientId
) {
}
