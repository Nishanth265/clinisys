package com.healthcare.clinicalslot;

import com.healthcare.clinicalslot.entity.Doctor;
import com.healthcare.clinicalslot.entity.Slot;
import com.healthcare.clinicalslot.entity.User;
import com.healthcare.clinicalslot.enums.UserRole;
import com.healthcare.clinicalslot.repository.DoctorRepository;
import com.healthcare.clinicalslot.repository.SlotRepository;
import com.healthcare.clinicalslot.repository.UserRepository;
import com.healthcare.clinicalslot.service.SlotService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.*;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
public class BookingConcurrencyTest {

    @Autowired
    SlotService slotService;
    @Autowired
    SlotRepository slotRepository;
    @Autowired
    DoctorRepository doctorRepository;
    @Autowired
    UserRepository userRepository;

    @Test
    void onlyOneBookingShouldSucceed() throws Exception {
        Doctor doctor = doctorRepository.save(Doctor.builder()
                .user(newUser(UserRole.DOCTOR)).specialization("ENT").build());
        LocalDateTime start = LocalDateTime.now().plusDays(1);
        Long slotId = slotRepository.save(Slot.builder()
                .doctor(doctor).startTime(start).endTime(start.plusMinutes(30))
                .build()).getId();
        List<Long> patientIds = IntStream.range(0, 20)
                .mapToObj(i -> newUser(UserRole.PATIENT).getId())
                .toList();


        ExecutorService pool = Executors.newFixedThreadPool(20);
        CountDownLatch startGun = new CountDownLatch(1);

        List<Future<Boolean>> results = patientIds.stream()
                .map(patientId -> pool.submit(() -> {
                    startGun.await();
                    try {
                        slotService.bookSlot(slotId,patientId);
                        return true;
                    } catch (Exception e) {
                        System.out.println(e.getClass().getSimpleName() + ": " + e.getMessage());
                        return false;
                    }
                }))
                .toList();

        startGun.countDown();
        pool.shutdown();
        assertTrue(pool.awaitTermination(30, TimeUnit.SECONDS), "Tasks timed out");

        long successes = results.stream()
                .filter(Future::resultNow)
                .count();
        System.out.println("Successful bookings: " + successes);
        assertEquals(1, successes);
    }


    private User newUser(UserRole role) {
        return userRepository.save(User.builder()
                .name("Test5")
                .email(UUID.randomUUID() + "@test.com")
                .password("NOT_SET")
                .role(role)
                .build());
    }


}
