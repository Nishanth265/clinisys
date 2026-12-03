package com.healthcare.clinicalslot.repository;

import com.healthcare.clinicalslot.entity.Slot;
import com.healthcare.clinicalslot.entity.User;
import com.healthcare.clinicalslot.enums.SlotStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface SlotRepository extends JpaRepository<Slot,Long> {

    @Query(
            """
            select s from Slot s where 
            s.doctor.id = :doctorId and
            s.status = :status and
            s.startTime >= :from and
            s.startTime < :to
            order by s.startTime        
            """
    )
    List<Slot> findFreeSlots (@Param("doctorId") Long doctorId,
                              @Param("status")SlotStatus status,
                              @Param("from")LocalDateTime from,
                              @Param("to")LocalDateTime to);

    boolean existsByDoctorIdAndStartTimeLessThanAndEndTimeGreaterThan(Long doctorId,LocalDateTime to, LocalDateTime from);

    @Modifying(
            flushAutomatically = true,
            clearAutomatically = true
    )
    @Query("""
            update Slot s set s.status = :booked ,s.bookedBy = :patient,
            s.bookedAt = :bookedAt where s.id= :slotId and s.status = :available 
            """)
    int bookIfAvailable(@Param("slotId") Long slotID,
                        @Param("patient") User patient,
                        @Param("bookedAt") LocalDateTime bookedAt,
                        @Param("booked") SlotStatus booked,
                        @Param("available") SlotStatus available);


    @EntityGraph(attributePaths = {"doctor","doctor.user"})
    List<Slot> findByBookedById(long patientId);

    @EntityGraph(attributePaths = "bookedBy")
    List<Slot> findByDoctorIdAndStatus(long doctorId,SlotStatus booked);
}
