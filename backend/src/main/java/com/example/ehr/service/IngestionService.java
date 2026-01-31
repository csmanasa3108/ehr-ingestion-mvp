package com.example.ehr.service;

import com.example.ehr.domain.ObservationEntity;
import com.example.ehr.domain.PatientEntity;
import com.example.ehr.repo.ObservationRepository;
import com.example.ehr.repo.PatientRepository;
import com.example.ehr.sqs.FhirIngestMessage;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.ehr.domain.IngestedMessageEntity;
import com.example.ehr.repo.IngestedMessageRepository;
import org.springframework.dao.DataIntegrityViolationException;


import java.time.Instant;

@Service
public class IngestionService {
  private final ObjectMapper objectMapper = new ObjectMapper();
  private final PatientRepository patientRepo;
  private final ObservationRepository obsRepo;

  private final IngestedMessageRepository ingestedRepo;

    public IngestionService(PatientRepository patientRepo,
                            ObservationRepository obsRepo,
                            IngestedMessageRepository ingestedRepo) {
    this.patientRepo = patientRepo;
    this.obsRepo = obsRepo;
    this.ingestedRepo = ingestedRepo;
    }


  @Transactional
  public void ingestJson(String json) throws Exception {
    FhirIngestMessage msg = objectMapper.readValue(json, FhirIngestMessage.class);

    if (msg.messageId == null || msg.messageId.isBlank()) {
      throw new IllegalArgumentException("Missing messageId (required for idempotency)");
    }

    try {
      ingestedRepo.save(new IngestedMessageEntity(msg.messageId, Instant.now()));
    } catch (DataIntegrityViolationException e) {
      // duplicate key -> already processed
      return;
    }

    if (msg.patient == null || msg.patient.id == null || msg.patient.fullName == null) {
      throw new IllegalArgumentException("Missing patient fields");
    }

    System.out.println("Ingested patient " + msg.patient.id);

    PatientEntity p = new PatientEntity(msg.patient.id, msg.patient.fullName, Instant.now());
    patientRepo.save(p);

    if (msg.observations != null) {
      for (FhirIngestMessage.Observation o : msg.observations) {
        Instant t = Instant.parse(o.effectiveTime);
        try {
        obsRepo.save(new ObservationEntity(msg.patient.id, o.code, o.value, t));
        } catch (DataIntegrityViolationException e) {
        // duplicate observation -> ignore
        }
      }
    }
  }
}
