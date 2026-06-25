/**
 * EV Schedule Optimizer Lambda
 *
 * Triggered by SQS messages from the Spring Boot API.
 * Reads schedule + vehicle data, picks the cheapest rate window,
 * and logs a SCHEDULE_OPTIMIZED event back to DynamoDB.
 *
 * JD skill demo: AWS Lambda, SQS, DynamoDB, distributed async processing.
 */

const { DynamoDBClient, PutItemCommand } = require("@aws-sdk/client-dynamodb");
const { randomUUID } = require("crypto");

const DYNAMO_ENDPOINT = process.env.DYNAMO_ENDPOINT || "http://localstack:4566";
const TABLE_NAME = process.env.DYNAMO_TABLE || "charging_events";
const AWS_REGION = process.env.AWS_REGION || "us-east-1";

const dynamo = new DynamoDBClient({
  region: AWS_REGION,
  endpoint: DYNAMO_ENDPOINT,
  credentials: {
    accessKeyId: process.env.AWS_ACCESS_KEY_ID || "test",
    secretAccessKey: process.env.AWS_SECRET_ACCESS_KEY || "test",
  },
});

/**
 * Simulates picking the optimal charging window.
 * In production this would call a real-time utility pricing API.
 */
function pickOptimalWindow(vehicleId) {
  // Simulated rate windows (matches V2 seed data)
  const rates = [
    { label: "Off-Peak Night",   start: 23, end: 6,  rate: 0.08 },
    { label: "Off-Peak Morning", start: 6,  end: 9,  rate: 0.10 },
    { label: "Mid-Peak",         start: 9,  end: 17, rate: 0.18 },
    { label: "On-Peak Evening",  start: 17, end: 21, rate: 0.32 },
    { label: "Mid-Peak Night",   start: 21, end: 23, rate: 0.15 },
  ];

  const best = rates.reduce((a, b) => (a.rate < b.rate ? a : b));

  return {
    label: best.label,
    rate: best.rate,
    note: `Optimizer selected ${best.label} (${best.rate} $/kWh) for vehicle ${vehicleId}`,
  };
}

async function logOptimizedEvent(scheduleId, vehicleId, note) {
  const item = {
    eventId:    { S: randomUUID() },
    vehicleId:  { N: String(vehicleId) },
    scheduleId: { N: String(scheduleId) },
    eventType:  { S: "SCHEDULE_OPTIMIZED" },
    timestamp:  { S: new Date().toISOString() },
    note:       { S: note },
  };

  await dynamo.send(new PutItemCommand({ TableName: TABLE_NAME, Item: item }));
  console.log(`[optimizer] Event logged for scheduleId=${scheduleId}`);
}

exports.handler = async (event) => {
  console.log("[optimizer] Received event:", JSON.stringify(event));

  const results = [];

  for (const record of event.Records || []) {
    try {
      const body = JSON.parse(record.body);
      const { scheduleId, vehicleId } = body;

      if (!scheduleId || !vehicleId) {
        console.warn("[optimizer] Missing scheduleId or vehicleId in message:", body);
        continue;
      }

      const window = pickOptimalWindow(vehicleId);
      await logOptimizedEvent(scheduleId, vehicleId, window.note);

      results.push({ scheduleId, status: "optimized", window: window.label });
    } catch (err) {
      console.error("[optimizer] Error processing record:", err);
    }
  }

  return { statusCode: 200, body: JSON.stringify(results) };
};
