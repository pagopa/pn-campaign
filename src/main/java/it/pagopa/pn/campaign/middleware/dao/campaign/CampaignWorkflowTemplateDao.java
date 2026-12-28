package it.pagopa.pn.campaign.middleware.dao.campaign;

import it.pagopa.pn.campaign.model.CampaignWorkflowTemplateInt;

public interface CampaignWorkflowTemplateDao {

    CampaignWorkflowTemplateInt getByWorkflowId(String workflowId);
}