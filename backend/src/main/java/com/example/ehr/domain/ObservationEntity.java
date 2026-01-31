package com.example.ehr.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(
  name = "observations",
  indexes = { @Index(name = "idx_obs_patient", columnList = "patientId") },
  uniqueConstraints = {
    @UniqueConstraint(
      name = "uq_obs_patient_code_time_value",
      columnNames = {"patientId", "code", "effectiveTime", "value"}
    )
  }
)
public class ObservationEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private String id;

  @Column(nullable = false)
  private String patientId;

  @Column(nullable = false)
  private String code; // e.g. "heart-rate"

  @Column(nullable = false)
  private String value; // store as string in MVP

  @Column(nullable = false)
  private Instant effectiveTime;

  public ObservationEntity() {}

  public ObservationEntity(String patientId, String code, String value, Instant effectiveTime) {
    this.patientId = patientId;
    this.code = code;
    this.value = value;
    this.effectiveTime = effectiveTime;
  }

  public String getId() { return id; }
  public String getPatientId() { return patientId; }
  public String getCode() { return code; }
  public String getValue() { return value; }
  public Instant getEffectiveTime() { return effectiveTime; }

  public void setId(String id) { this.id = id; }
  public void setPatientId(String patientId) { this.patientId = patientId; }
  public void setCode(String code) { this.code = code; }
  public void setValue(String value) { this.value = value; }
  public void setEffectiveTime(Instant effectiveTime) { this.effectiveTime = effectiveTime; }
}
