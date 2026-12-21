package it.pagopa.pn.campaign.middleware.dao.campaign;

import it.pagopa.pn.campaign.middleware.dao.campaign.entities.CampaignWorkflowTemplateEntity;
import reactor.core.publisher.Mono;

public interface CampaignWorkflowTemplateDao {

    Mono<CampaignWorkflowTemplateEntity> getByWorkflowId(String workflowId);
}