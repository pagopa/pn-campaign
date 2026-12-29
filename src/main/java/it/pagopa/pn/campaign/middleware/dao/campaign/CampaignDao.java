package it.pagopa.pn.campaign.middleware.dao.campaign;

import it.pagopa.pn.campaign.middleware.dao.campaign.entities.CampaignEntity;
import it.pagopa.pn.campaign.middleware.dao.campaign.entities.CampaignStatus;
import it.pagopa.pn.campaign.model.PnLastEvaluatedKey;
import jakarta.annotation.Nullable;
import software.amazon.awssdk.enhanced.dynamodb.model.Page;

public interface CampaignDao {

    Page<CampaignEntity> getBySenderId(String senderId,
                                             int size,
                                             @Nullable PnLastEvaluatedKey lastEvaluatedKey);

    CampaignEntity getByCampaignIdAndSenderId(String campaignId, String senderId);

    CampaignEntity create(CampaignEntity campaign);

    /**
     * Updates the campaign only if its stored status is {@link CampaignStatus#DRAFT}.
     * @throws software.amazon.awssdk.services.dynamodb.model.ConditionalCheckFailedException
     *         if the campaign does not exist or is not in DRAFT
     */
    CampaignEntity updateCampaign(CampaignEntity campaign);

    /**
     * Updates non-null fields only if the stored campaign has the expected status.
     * @throws software.amazon.awssdk.services.dynamodb.model.ConditionalCheckFailedException
     *         if the campaign does not exist or its status does not match
     */
    CampaignEntity partialUpdateCampaign(CampaignEntity campaign, CampaignStatus currentStatus);

}