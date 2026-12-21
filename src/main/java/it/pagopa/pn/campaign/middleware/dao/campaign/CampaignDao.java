package it.pagopa.pn.campaign.middleware.dao.campaign;

import it.pagopa.pn.campaign.middleware.dao.campaign.entities.CampaignEntity;
import it.pagopa.pn.campaign.model.PnLastEvaluatedKey;
import jakarta.annotation.Nullable;
import reactor.core.publisher.Mono;
import software.amazon.awssdk.enhanced.dynamodb.model.Page;

public interface CampaignDao {

    /**
     * Creates a campaign, retrying once with a new UUID if its campaignId already exists.
     */
    CampaignEntity create(CampaignEntity campaign);

    /**
     * Esegue UNA query paginata sulle campagne del sender.
     * Il chiamante decide la dimensione di lettura (size) e gestisce
     * l'eventuale lettura di più pagine consecutive.
     */
    Mono<Page<CampaignEntity>> getBySenderId(String senderId,
                                             int size,
                                             @Nullable PnLastEvaluatedKey lastEvaluatedKey);

    Mono<CampaignEntity> getByCampaignIdAndSenderId(String campaignId, String senderId);
}