package it.pagopa.pn.campaign.middleware.dao.campaign;

import it.pagopa.pn.campaign.config.PnCampaignConfigs;
import it.pagopa.pn.campaign.middleware.dao.campaign.entities.CampaignEntity;
import it.pagopa.pn.campaign.middleware.dao.campaign.entities.CampaignStatus;
import it.pagopa.pn.campaign.model.PnLastEvaluatedKey;
import it.pagopa.pn.campaign.rest.v1.dto.Campaign;
import jakarta.annotation.Nullable;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.*;
import software.amazon.awssdk.enhanced.dynamodb.model.*;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.ConditionalCheckFailedException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Repository
@lombok.CustomLog
public class CampaignDaoDynamo implements CampaignDao {

    private final DynamoDbTable<CampaignEntity> campaignTable;

    public CampaignDaoDynamo(DynamoDbEnhancedClient dynamoDbEnhancedClient,
                             PnCampaignConfigs config) {
        this.campaignTable = dynamoDbEnhancedClient.table(
                config.getCampaignDAO().getCampaignsTableName(),
                TableSchema.fromBean(CampaignEntity.class));
    }

    @Override
    public CampaignEntity create(CampaignEntity campaign) {
        PutItemEnhancedRequest<CampaignEntity> request = PutItemEnhancedRequest.builder(CampaignEntity.class)
                .item(campaign)
                .conditionExpression(Expression.builder()
                        .expression("attribute_not_exists(campaignId)")
                        .build())
                .build();

        try {
            campaignTable.putItem(request);
        } catch (ConditionalCheckFailedException e) {
            log.warn("campaignId {} already exists, retrying once with a new one", campaign.getCampaignId());
            campaign.setCampaignId(UUID.randomUUID().toString());
            campaignTable.putItem(request);
        }
        return campaign;
    }

    @Override
    public CampaignEntity updateCampaign(CampaignEntity campaign) {
        UpdateItemEnhancedRequest<CampaignEntity> updateItemEnhancedRequest =
                UpdateItemEnhancedRequest.builder(CampaignEntity.class)
                        .item(campaign)
                        .conditionExpression(existingCampaignWithStatus(CampaignStatus.DRAFT))
                        .ignoreNulls(false)
                        .build();
        return campaignTable.updateItem(updateItemEnhancedRequest);
    }

    @Override
    public CampaignEntity partialUpdateCampaign(CampaignEntity campaign, CampaignStatus currentStatus) {
        UpdateItemEnhancedRequest<CampaignEntity> updateItemEnhancedRequest =
                UpdateItemEnhancedRequest.builder(CampaignEntity.class)
                        .item(campaign)
                        .conditionExpression(existingCampaignWithStatus(currentStatus))
                        .ignoreNulls(true)
                        .build();
        return campaignTable.updateItem(updateItemEnhancedRequest);
    }

    private static Expression existingCampaignWithStatus(CampaignStatus status) {
        return Expression.builder()
                .expression("attribute_exists(campaignId) AND #status = :currentStatus")
                .expressionNames(Map.of("#status", "status"))
                .expressionValues(Map.of(":currentStatus", AttributeValue.builder().s(status.name()).build()))
                .build();
    }

    @Override
    public Page<CampaignEntity> getBySenderId(String senderId,
                                              int size,
                                              @Nullable PnLastEvaluatedKey lastEvaluatedKey) {
        log.debug("getBySenderId {}, size: {}, lek: {}", senderId, size, lastEvaluatedKey);

        Key key = Key.builder().partitionValue(senderId).build();
        QueryConditional queryConditional = QueryConditional.keyEqualTo(key);
        log.debug("query conditional PK: {}", key.partitionKeyValue());

        QueryEnhancedRequest queryEnhancedRequest = QueryEnhancedRequest.builder()
                .queryConditional(queryConditional)
                .scanIndexForward(true)
                .limit(size)
                .exclusiveStartKey(lastEvaluatedKeyGetBySenderId(lastEvaluatedKey))
                .build();

        return campaignTable.query(queryEnhancedRequest)
                .stream()
                .findFirst()
                .orElseGet(() -> Page.create(List.of()));
    }

    @Override
    public CampaignEntity getByCampaignIdAndSenderId(String campaignId, String senderId) {
        log.debug("getByCampaignIdAndSenderId campaignId: {}, senderId: {}", campaignId, senderId);

        Key key = Key.builder().partitionValue(senderId).sortValue(campaignId).build();
        return campaignTable.getItem(key);
    }

    private @Nullable Map<String, AttributeValue> lastEvaluatedKeyGetBySenderId(@Nullable PnLastEvaluatedKey lastEvaluatedKey) {
        if (lastEvaluatedKey != null
                && lastEvaluatedKey.getInternalLastEvaluatedKey() != null
                && !lastEvaluatedKey.getInternalLastEvaluatedKey().isEmpty()) {
            var map = new HashMap<>(lastEvaluatedKey.getInternalLastEvaluatedKey());
            log.debug("lastEvaluatedKey: {}", map);
            return map;
        }
        return null;
    }
}