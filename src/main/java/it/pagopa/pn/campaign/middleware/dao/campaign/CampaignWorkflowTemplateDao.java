package it.pagopa.pn.campaign.middleware.dao.campaign;

import it.pagopa.pn.campaign.middleware.dao.campaign.entities.CampaignWorkflowTemplateEntity;

public interface CampaignWorkflowTemplateDao {

    CampaignWorkflowTemplateEntity getByWorkflowId(String workflowId);
}