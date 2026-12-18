#!/bin/bash
echo " - Create pn-Campaigns TABLE"
aws --profile default --region us-east-1 --endpoint-url=http://localstack:4566 \
    dynamodb create-table \
    --table-name pn-Campaigns \
    --attribute-definitions \
        AttributeName=senderId,AttributeType=S \
        AttributeName=campaignId,AttributeType=S \
    --key-schema \
        AttributeName=senderId,KeyType=HASH \
        AttributeName=campaignId,KeyType=RANGE \
    --provisioned-throughput \
        ReadCapacityUnits=10,WriteCapacityUnits=5

echo "Create parameter ssm search-digital-domicile"
aws --profile default --region us-east-1 --endpoint-url=http://localstack:4566 \
  ssm put-parameter \
  --name "/config/campaign/search-digital-domicile" \
  --value "[{\"validFrom\": \"1970-01-01T00:00:00.000Z\",\"pec\": [],\"sms\": [],\"email\": [],\"sercqEnabled\": false},{\"validFrom\": \"2026-10-01T00:00:00.000Z\",\"pec\": [],\"sms\": [\"PLATFORM\", \"SPECIAL\"],\"email\": [\"PLATFORM\", \"SPECIAL\"],\"sercqEnabled\": true}]"\
  --type String \

echo "Initialization terminated"