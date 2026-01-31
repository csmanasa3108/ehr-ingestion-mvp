package com.example.ehr.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "ingested_messages")
public class IngestedMessageEntity {

  @Id
  @Column(nullable = false, updatable = false)
  private String messageId;

  @Column(nullable = false)
  private Instant processedAt;

  public IngestedMessageEntity() {}

  public IngestedMessageEntity(String messageId, Instant processedAt) {
    this.messageId = messageId;
    this.processedAt = processedAt;
  }

  public String getMessageId() { return messageId; }
  public Instant getProcessedAt() { return processedAt; }

  public void setMessageId(String messageId) { this.messageId = messageId; }
  public void setProcessedAt(Instant processedAt) { this.processedAt = processedAt; }
}
