package it.pagopa.pn.campaign.middleware.dao.campaign;

import it.pagopa.pn.campaign.middleware.dao.campaign.entities.CampaignEntity;
import it.pagopa.pn.campaign.model.PnLastEvaluatedKey;
import jakarta.annotation.Nullable;
import software.amazon.awssdk.enhanced.dynamodb.model.Page;

public interface CampaignDao {

    Page<CampaignEntity> getBySenderId(String senderId,
                                             int size,
                                             @Nullable PnLastEvaluatedKey lastEvaluatedKey);

    CampaignEntity getByCampaignIdAndSenderId(String campaignId, String senderId);

    CampaignEntity create(CampaignEntity campaign);

}