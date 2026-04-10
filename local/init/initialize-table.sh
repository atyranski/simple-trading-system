#!/bin/sh

DYNAMODB_REGION=us-central-1
DYNAMODB_ENDPOINT=http://aws-dynamodb-local:8000

echo "=== Local AWS DynamoDB initialization ==="

echo "Waiting for AWS DynamoDB Local to start..."

until curl -s $DYNAMODB_ENDPOINT > /dev/null
do
  echo "AWS DynamoDB Local is not yet ready..."
  sleep 2
done

echo "DynamoDB is ready. Proceeding to initialization."

echo "--- Stage #1: Creating tables ---------------------"
echo "▶ [1/2] Creating 'TradingTable' table..."
aws dynamodb create-table \
  --table-name TradingTable \
  --attribute-definitions \
    AttributeName=PK,AttributeType=S \
    AttributeName=SK,AttributeType=S \
    AttributeName=GSI_PortfolioPK,AttributeType=S \
    AttributeName=GSI_PortfolioSK,AttributeType=S \
  --key-schema \
    AttributeName=PK,KeyType=HASH \
    AttributeName=SK,KeyType=RANGE \
  --global-secondary-index \
    '[
      {
        "IndexName": "PortfolioIndex",
        "KeySchema": [
          {"AttributeName": "GSI_PortfolioPK", "KeyType": "HASH"},
          {"AttributeName": "GSI_PortfolioSK", "KeyType": "RANGE"}
        ],
        "Projection": {
          "ProjectionType": "ALL"
        }
      }
    ]' \
  --billing-mode PAY_PER_REQUEST \
  --provisioned-throughput \
    ReadCapacityUnits=5,WriteCapacityUnits=5 \
  --table-class STANDARD \
  --region $DYNAMODB_REGION \
  --endpoint-url $DYNAMODB_ENDPOINT

echo "▶ [2/2] Populating 'TradingTable' with test data..."
aws dynamodb batch-write-item \
  --request-items file:///init/trading-table-dump.json \
  --endpoint-url $DYNAMODB_ENDPOINT

echo "=== Initialization completed successfully ==="
