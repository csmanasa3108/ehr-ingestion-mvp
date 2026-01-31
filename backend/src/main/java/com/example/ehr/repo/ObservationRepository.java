package com.example.ehr.repo;

import com.example.ehr.domain.ObservationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ObservationRepository extends JpaRepository<ObservationEntity, String> {
  List<ObservationEntity> findTop50ByPatientIdOrderByEffectiveTimeDesc(String patientId);
}
