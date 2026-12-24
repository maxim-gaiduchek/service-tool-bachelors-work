#!/bin/sh
# Runs in LocalStack when it is ready: the bucket, the queue and the S3 -> SQS notifications the services expect.
set -e

rm -f /tmp/service-tool-ready

REGION=eu-central-1
BUCKET=service-tool
QUEUE=service-tool-s3-events
QUEUE_ARN="arn:aws:sqs:$REGION:000000000000:$QUEUE"

export AWS_DEFAULT_REGION="$REGION"

awslocal sqs create-queue --queue-name "$QUEUE"

awslocal s3api create-bucket --bucket "$BUCKET" \
    --create-bucket-configuration "LocationConstraint=$REGION"

# Only for the services started from the IDE: their links go straight to LocalStack, not through nginx.
awslocal s3api put-bucket-cors --bucket "$BUCKET" --cors-configuration '{
  "CORSRules": [{
    "AllowedOrigins": ["http://localhost:3000"],
    "AllowedMethods": ["GET", "PUT", "HEAD"],
    "AllowedHeaders": ["*"],
    "ExposeHeaders": ["ETag"]
  }]
}'

awslocal s3api put-bucket-notification-configuration --bucket "$BUCKET" --notification-configuration "{
  \"QueueConfigurations\": [{
    \"QueueArn\": \"$QUEUE_ARN\",
    \"Events\": [\"s3:ObjectCreated:Put\", \"s3:ObjectCreated:CompleteMultipartUpload\"]
  }]
}"

touch /tmp/service-tool-ready
