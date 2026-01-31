package com.example.ehr.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "patients")
public class PatientEntity {
  @Id
  private String patientId; // use FHIR id or your internal id

  @Column(nullable = false)
  private String fullName;

  @Column(nullable = false)
  private Instant updatedAt;

  public PatientEntity() {}

  public PatientEntity(String patientId, String fullName, Instant updatedAt) {
    this.patientId = patientId;
    this.fullName = fullName;
    this.updatedAt = updatedAt;
  }

  public String getPatientId() { return patientId; }
  public String getFullName() { return fullName; }
  public Instant getUpdatedAt() { return updatedAt; }

  public void setPatientId(String patientId) { this.patientId = patientId; }
  public void setFullName(String fullName) { this.fullName = fullName; }
  public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
