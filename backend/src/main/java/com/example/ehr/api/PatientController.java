package com.example.ehr.api;

import com.example.ehr.domain.PatientEntity;
import com.example.ehr.domain.ObservationEntity;
import com.example.ehr.repo.ObservationRepository;
import com.example.ehr.repo.PatientRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:5173")
public class PatientController {
  private final PatientRepository patientRepo;
  private final ObservationRepository obsRepo;

  public PatientController(PatientRepository patientRepo, ObservationRepository obsRepo) {
    this.patientRepo = patientRepo;
    this.obsRepo = obsRepo;
  }

  @GetMapping("/patients")
  public List<PatientEntity> patients() {
    return patientRepo.findAll();
  }

  @GetMapping("/patients/{patientId}/observations")
  public List<ObservationEntity> observations(@PathVariable String patientId) {
    return obsRepo.findTop50ByPatientIdOrderByEffectiveTimeDesc(patientId);
  }
}
