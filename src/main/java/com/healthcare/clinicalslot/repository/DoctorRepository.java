package com.healthcare.clinicalslot.repository;

import com.healthcare.clinicalslot.entity.Doctor;
import jakarta.persistence.LockModeType;
import jakarta.persistence.Version;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface DoctorRepository extends JpaRepository<Doctor,Long> {

    @EntityGraph(attributePaths = "user")
    Page<Doctor> findBySpecialization(String specialization,Pageable pageable);

    @EntityGraph(attributePaths = "user")
    @Override
    Page<Doctor> findAll(Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT d from Doctor d where d.id=:id")
    Optional<Doctor> findByIdForUpdate(@Param("id") Long id);
}
