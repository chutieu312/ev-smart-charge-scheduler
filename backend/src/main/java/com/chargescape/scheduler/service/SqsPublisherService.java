package com.chargescape.scheduler.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;

import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class SqsPublisherService {

    private final SqsClient sqsClient;
    private final ObjectMapper objectMapper;

    @Value("${aws.sqs.schedule-queue-url:http://localhost:4566/000000000000/ev-schedule-queue}")
    private String queueUrl;

    public void publishScheduleRequest(Long scheduleId, Long vehicleId) {
        try {
            String body = objectMapper.writeValueAsString(
                    Map.of("scheduleId", scheduleId, "vehicleId", vehicleId));
            sqsClient.sendMessage(SendMessageRequest.builder()
                    .queueUrl(queueUrl)
                    .messageBody(body)
                    .build());
            log.info("SQS message sent for scheduleId={}", scheduleId);
        } catch (Exception e) {
            // Non-fatal: schedule is already saved; log and continue
            log.warn("Failed to publish SQS message for scheduleId={}: {}", scheduleId, e.getMessage());
        }
    }
}
