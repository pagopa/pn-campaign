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

echo " - Create pn-CampaignWorkflowTemplates TABLE"
aws --profile default --region us-east-1 --endpoint-url=http://localstack:4566 \
    dynamodb create-table \
    --table-name pn-CampaignWorkflowTemplates \
    --attribute-definitions \
        AttributeName=workflowId,AttributeType=S \
    --key-schema \
        AttributeName=workflowId,KeyType=HASH \
    --provisioned-throughput \
        ReadCapacityUnits=10,WriteCapacityUnits=5

echo "Initialization terminated"