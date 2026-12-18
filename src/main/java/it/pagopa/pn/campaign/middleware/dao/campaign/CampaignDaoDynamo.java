package it.pagopa.pn.campaign.middleware.dao.campaign;

import it.pagopa.pn.campaign.config.PnCampaignConfigs;
import it.pagopa.pn.campaign.middleware.dao.campaign.entities.CampaignEntity;
import it.pagopa.pn.campaign.model.PnLastEvaluatedKey;
import jakarta.annotation.Nullable;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbAsyncTable;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedAsyncClient;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.model.Page;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryEnhancedRequest;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import java.util.HashMap;
import java.util.Map;

@Repository
@lombok.CustomLog
public class CampaignDaoDynamo implements CampaignDao {

    private final DynamoDbAsyncTable<CampaignEntity> campaignTable;

    public CampaignDaoDynamo(DynamoDbEnhancedAsyncClient dynamoDbEnhancedAsyncClient,
                             PnCampaignConfigs config) {
        this.campaignTable = dynamoDbEnhancedAsyncClient.table(
                config.getCampaignDAO().getCampaignsTableName(),
                TableSchema.fromBean(CampaignEntity.class));
    }

    @Override
    public Mono<Page<CampaignEntity>> getBySenderId(String senderId,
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

        return Mono.from(campaignTable.query(queryEnhancedRequest));
    }

    @Override
    public Mono<CampaignEntity> getByCampaignIdAndSenderId(String campaignId, String senderId) {
        Key key = Key.builder().partitionValue(senderId).sortValue(campaignId).build();
        return Mono.fromFuture(campaignTable.getItem(key));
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