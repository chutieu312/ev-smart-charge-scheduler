#!/bin/bash
# LocalStack initialization script
# Runs automatically when LocalStack container starts (mounted as /etc/localstack/init/ready.d/)
# Creates: SQS queue for schedule requests, DynamoDB table for charging events

set -e

echo "==> [localstack-init] Creating SQS queue: ev-schedule-queue"
awslocal sqs create-queue \
  --queue-name ev-schedule-queue \
  --attributes VisibilityTimeout=30

echo "==> [localstack-init] Creating DynamoDB table: charging_events"
awslocal dynamodb create-table \
  --table-name charging_events \
  --attribute-definitions AttributeName=eventId,AttributeType=S \
  --key-schema AttributeName=eventId,KeyType=HASH \
  --billing-mode PAY_PER_REQUEST

echo "==> [localstack-init] Creating S3 bucket: ev-exports"
awslocal s3 mb s3://ev-exports

echo "==> [localstack-init] Deploying Lambda optimizer"
cd /opt/code/localstack/lambda 2>/dev/null || cd /tmp

# Package and deploy Lambda (handler.js must be bundled in lambda.zip)
zip -j /tmp/lambda.zip /etc/localstack/init/lambda/handler.js 2>/dev/null || true

awslocal lambda create-function \
  --function-name ev-schedule-optimizer \
  --runtime nodejs18.x \
  --handler handler.handler \
  --zip-file fileb:///tmp/lambda.zip \
  --role arn:aws:iam::000000000000:role/lambda-role \
  --environment "Variables={DYNAMO_TABLE=charging_events,DYNAMO_ENDPOINT=http://localhost:4566}" \
  2>/dev/null || echo "Lambda already exists or zip missing — skipping"

QUEUE_ARN=$(awslocal sqs get-queue-attributes \
  --queue-url http://localhost:4566/000000000000/ev-schedule-queue \
  --attribute-names QueueArn \
  --query Attributes.QueueArn --output text 2>/dev/null || echo "")

if [ -n "$QUEUE_ARN" ]; then
  awslocal lambda create-event-source-mapping \
    --function-name ev-schedule-optimizer \
    --event-source-arn "$QUEUE_ARN" \
    --batch-size 1 \
    2>/dev/null || echo "Event source mapping already exists"
fi

echo "==> [localstack-init] Done."
