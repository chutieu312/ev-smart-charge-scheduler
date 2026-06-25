package com.chargescape.scheduler.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.PutItemRequest;
import software.amazon.awssdk.services.dynamodb.model.ScanRequest;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChargingEventService {

    private final DynamoDbClient dynamoDbClient;

    @Value("${aws.dynamodb.events-table:charging_events}")
    private String tableName;

    public void logEvent(Long vehicleId, Long scheduleId, String eventType) {
        try {
            Map<String, AttributeValue> item = new HashMap<>();
            item.put("eventId", AttributeValue.fromS(UUID.randomUUID().toString()));
            item.put("vehicleId", AttributeValue.fromN(vehicleId.toString()));
            item.put("scheduleId", AttributeValue.fromN(scheduleId.toString()));
            item.put("eventType", AttributeValue.fromS(eventType));
            item.put("timestamp", AttributeValue.fromS(Instant.now().toString()));

            dynamoDbClient.putItem(PutItemRequest.builder()
                    .tableName(tableName)
                    .item(item)
                    .build());
            log.info("DynamoDB event logged: {} for vehicle={}", eventType, vehicleId);
        } catch (Exception e) {
            log.warn("Failed to log DynamoDB event: {}", e.getMessage());
        }
    }

    public List<Map<String, AttributeValue>> getEventsForVehicle(Long vehicleId) {
        try {
            var response = dynamoDbClient.scan(ScanRequest.builder()
                    .tableName(tableName)
                    .filterExpression("vehicleId = :vid")
                    .expressionAttributeValues(Map.of(
                            ":vid", AttributeValue.fromN(vehicleId.toString())))
                    .build());
            return response.items();
        } catch (Exception e) {
            log.warn("Failed to query DynamoDB events: {}", e.getMessage());
            return List.of();
        }
    }
}
