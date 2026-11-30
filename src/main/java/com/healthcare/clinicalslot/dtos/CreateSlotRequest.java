package com.healthcare.clinicalslot.dtos;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;


public record CreateSlotRequest (

    @NotNull(message = "start time is required")
    @Future
    LocalDateTime startTime,

    @NotNull(message = "end time is required")
    LocalDateTime endTime
){
    @AssertTrue(message = "Emd time must be after start time")
    public boolean isValidTimeRange(){
        if(startTime == null || endTime==null)
            return true;
        return endTime.isAfter(startTime);
    }
}
