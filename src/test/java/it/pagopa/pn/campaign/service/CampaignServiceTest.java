package it.pagopa.pn.campaign.service;

import it.pagopa.pn.campaign.middleware.dao.campaign.CampaignWorkflowTemplateDao;
import it.pagopa.pn.campaign.model.CampaignInt;
import it.pagopa.pn.campaign.model.CampaignWorkflowTemplateInt;
import it.pagopa.pn.campaign.model.ChannelType;
import it.pagopa.pn.campaign.model.WorkflowStepInt;
import it.pagopa.pn.commons.exceptions.PnRuntimeException;
import it.pagopa.pn.commons.utils.qr.models.RecipientTypeInt;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CampaignServiceTest {

    @Test
    void createCampaignThrowsWhenPfChannelIsRepeated() {
        CampaignWorkflowTemplateInt template = template(
                step(ChannelType.IO, RecipientTypeInt.PF),
                step(ChannelType.IO, RecipientTypeInt.PF));

        assertInvalidWorkflowOrder(template);
    }

    @Test
    void createCampaignThrowsWhenPfChannelsAreOutOfOrder() {
        CampaignWorkflowTemplateInt template = template(
                step(ChannelType.EMAIL, RecipientTypeInt.PF),
                step(ChannelType.IO, RecipientTypeInt.PF));

        assertInvalidWorkflowOrder(template);
    }

    @Test
    void createCampaignThrowsWhenPgChannelsAreOutOfOrder() {
        CampaignWorkflowTemplateInt template = template(
                step(ChannelType.EMAIL, RecipientTypeInt.PG),
                step(ChannelType.PEC, RecipientTypeInt.PG));

        assertInvalidWorkflowOrder(template);
    }

    @Test
    void createCampaignThrowsWhenChannelIsNotAllowedForRecipient() {
        CampaignWorkflowTemplateInt template = template(
                step(ChannelType.IO, RecipientTypeInt.PG));

        assertInvalidWorkflowOrder(template);
    }

    private static void assertInvalidWorkflowOrder(CampaignWorkflowTemplateInt template) {
        CampaignWorkflowTemplateDao workflowTemplateDao = workflowId -> template;
        CampaignService campaignService = new CampaignService(null, workflowTemplateDao);

        PnRuntimeException exception = assertThrows(PnRuntimeException.class, () -> campaignService.createCampaign(
                "sender-1", CampaignInt.builder().build(), "workflow-1"));

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), exception.getProblem().getStatus());
        assertEquals("Internal Server Error", exception.getProblem().getTitle());
        assertEquals("Invalid workflow steps order", exception.getProblem().getDetail());
        assertEquals(CampaignService.ERROR_CODE_INVALID_WORKFLOW_ORDER,
                exception.getProblem().getErrors().get(0).getCode());
    }

    private static CampaignWorkflowTemplateInt template(WorkflowStepInt... steps) {
        return CampaignWorkflowTemplateInt.builder()
                .workflowId("workflow-1")
                .steps(List.of(steps))
                .build();
    }

    private static WorkflowStepInt step(ChannelType channel, RecipientTypeInt recipientType) {
        return WorkflowStepInt.builder()
                .channel(channel)
                .recipientType(Set.of(recipientType))
                .build();
    }
}
