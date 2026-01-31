package com.example.ehr.repo;

import com.example.ehr.domain.PatientEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PatientRepository extends JpaRepository<PatientEntity, String> {}
