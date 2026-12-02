package com.healthcare.clinicalslot.entity;
import com.healthcare.clinicalslot.enums.SlotStatus;
import com.healthcare.clinicalslot.exception.SlotNotAvailableException;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;


@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Slot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id",nullable = false)
    private Doctor doctor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booked_by")
    private User bookedBy;

    @Column(nullable = false)
    private LocalDateTime startTime;

    @Column(nullable = false)
    private LocalDateTime endTime;

    private LocalDateTime bookedAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SlotStatus status = SlotStatus.AVAILABLE;

    @Builder
    private Slot(Doctor doctor, LocalDateTime startTime, LocalDateTime endTime) {
        this.doctor = doctor;
        this.startTime = startTime;
        this.endTime = endTime;
    }
    public void book(User patient, LocalDateTime bookedAt){
        if(this.status!= SlotStatus.AVAILABLE){
            throw new SlotNotAvailableException("Slot is already booked");
        }

        this.status = SlotStatus.BOOKED;
        this.bookedAt=bookedAt;
        this.bookedBy=patient;
    }

}
