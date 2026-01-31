package com.example.ehr.sqs;

import com.example.ehr.service.IngestionService;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.*;

import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

@Component
public class SqsPoller {
  private final SqsClient sqs;
  private final IngestionService ingestionService;

  private final String queueName;
  private final long pollIntervalMs;

  public SqsPoller(
      SqsClient sqs,
      IngestionService ingestionService,
      @Value("${app.sqs.queueName}") String queueName,
      @Value("${app.sqs.pollIntervalMs}") long pollIntervalMs
  ) {
    this.sqs = sqs;
    this.ingestionService = ingestionService;
    this.queueName = queueName;
    this.pollIntervalMs = pollIntervalMs;
  }

  @PostConstruct
  public void start() {
    // Ensure queue exists (for local dev)
    try {
      sqs.createQueue(CreateQueueRequest.builder().queueName(queueName).build());
    } catch (Exception ignored) {}

    Executors.newSingleThreadScheduledExecutor().scheduleWithFixedDelay(() -> {
      try {
        String queueUrl = sqs.getQueueUrl(GetQueueUrlRequest.builder().queueName(queueName).build()).queueUrl();

        ReceiveMessageResponse resp = sqs.receiveMessage(ReceiveMessageRequest.builder()
            .queueUrl(queueUrl)
            .maxNumberOfMessages(5)
            .waitTimeSeconds(1)
            .build());

        for (Message m : resp.messages()) {
          try {
            ingestionService.ingestJson(m.body());
            sqs.deleteMessage(DeleteMessageRequest.builder().queueUrl(queueUrl).receiptHandle(m.receiptHandle()).build());
          } catch (Exception e) {
            // MVP: leave message (it will be retried). Later: DLQ + visibility timeout tuning.
            System.err.println("Failed to process message: " + e.getMessage());
          }
        }
      } catch (Exception e) {
        System.err.println("Poll error: " + e.getMessage());
      }
    }, 0, pollIntervalMs, TimeUnit.MILLISECONDS);
  }
}
