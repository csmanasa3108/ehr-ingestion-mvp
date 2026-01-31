package com.example.ehr.sqs;

import java.util.List;

public class FhirIngestMessage {
  public String messageId;   // for idempotency later
  public Patient patient;
  public List<Observation> observations;

  public static class Patient {
    public String id;
    public String fullName;
  }

  public static class Observation {
    public String code;
    public String value;
    public String effectiveTime; // ISO-8601 string
  }
}
