package it.pagopa.pn.campaign.service;

import io.netty.util.internal.StringUtil;
import it.pagopa.pn.campaign.middleware.dao.campaign.CampaignDao;
import it.pagopa.pn.campaign.middleware.dao.campaign.CampaignWorkflowTemplateDao;
import it.pagopa.pn.campaign.middleware.dao.campaign.entities.CampaignEntity;
import it.pagopa.pn.campaign.middleware.dao.campaign.mapper.CampaignMapper;
import it.pagopa.pn.campaign.middleware.dao.campaign.mapper.CampaignWorkflowTemplateMapper;
import it.pagopa.pn.campaign.model.CampaignInt;
import it.pagopa.pn.campaign.model.CampaignStatus;
import it.pagopa.pn.campaign.model.CampaignWorkflowTemplateInt;
import it.pagopa.pn.campaign.model.ChannelType;
import it.pagopa.pn.campaign.model.WorkflowInt;
import it.pagopa.pn.campaign.model.WorkflowStepInt;
import it.pagopa.pn.commons.exceptions.PnRuntimeException;
import it.pagopa.pn.commons.utils.qr.models.RecipientTypeInt;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@lombok.CustomLog
public class CampaignService {

    static final String ERROR_CODE_WORKFLOW_NOT_FOUND = "PN_CAMPAIGN_WORKFLOW_NOT_FOUND";
    static final String ERROR_CODE_SERVICE_ID_REQUIRED = "PN_CAMPAIGN_SERVICE_ID_REQUIRED";
    static final String ERROR_CODE_INVALID_WORKFLOW_ORDER = "PN_CAMPAIGN_INVALID_WORKFLOW_ORDER";
    static final String ERROR_CODE_FORBIDDEN = "PN_CAMPAIGN_FORBIDDEN";

    private static final Map<RecipientTypeInt, List<ChannelType>> CHANNELS_ORDER = Map.of(
            RecipientTypeInt.PF, List.of(ChannelType.IO, ChannelType.EMAIL, ChannelType.PEC, ChannelType.SMS, ChannelType.ANALOG),
            RecipientTypeInt.PG, List.of(ChannelType.PEC, ChannelType.EMAIL, ChannelType.SMS, ChannelType.ANALOG)
    );

    private final CampaignDao campaignDao;
    private final CampaignWorkflowTemplateDao workflowTemplateDao;

    public CampaignService(CampaignDao campaignDao, CampaignWorkflowTemplateDao workflowTemplateDao) {
        this.campaignDao = campaignDao;
        this.workflowTemplateDao = workflowTemplateDao;
    }

    public CampaignInt createCampaign(String cxId, CampaignInt campaign, String workflowId) {
        log.info("createCampaign senderId={} workflowId={}", cxId, workflowId);

        CampaignWorkflowTemplateInt template = workflowTemplateDao.getByWorkflowId(workflowId);
        if (template == null) {
            throw error("Workflow not found", "Workflow " + workflowId + " not found",
                    HttpStatus.BAD_REQUEST, ERROR_CODE_WORKFLOW_NOT_FOUND);
        }

        validateStepsOrder(template);

        boolean hasIoStep = template.getSteps().stream().anyMatch(s -> s.getChannel() == ChannelType.IO);
        if (hasIoStep && (StringUtil.isNullOrEmpty(campaign.getServiceId()) || StringUtil.isNullOrEmpty(campaign.getServiceName()))) {
            throw error("Invalid input", "serviceId and serviceName are required when the workflow has an IO step",
                    HttpStatus.BAD_REQUEST, ERROR_CODE_SERVICE_ID_REQUIRED);
        }

        campaign.setCampaignId(UUID.randomUUID().toString());
        campaign.setCreatedAt(Instant.now());
        campaign.setStatus(CampaignStatus.DRAFT);
        campaign.setSenderId(cxId);
        campaign.setWorkflow(List.of(WorkflowInt.builder()
                .workflowId(template.getWorkflowId())
                .desiredFeedback(template.getWorkflowDesiredFeedback())
                .steps(template.getSteps())
                .build()));

        CampaignEntity created = campaignDao.create(CampaignMapper.toEntity(campaign));
        return CampaignMapper.toDto(created);
    }

    private void validateStepsOrder(CampaignWorkflowTemplateInt template) {
        for (Map.Entry<RecipientTypeInt, List<ChannelType>> entry : CHANNELS_ORDER.entrySet()) {
            int previous = -1;
            for (WorkflowStepInt step : template.getSteps()) {
                if (step.getRecipientType() == null || !step.getRecipientType().contains(entry.getKey())) {
                    continue;
                }
                int position = entry.getValue().indexOf(step.getChannel());
                if (position <= previous) {
                    log.fatal("FATAL: invalid steps order in workflow {} for recipient type {}, channel {}",
                            template.getWorkflowId(), entry.getKey(), step.getChannel());
                    throw error("Internal Server Error", "Invalid workflow steps order",
                            HttpStatus.INTERNAL_SERVER_ERROR, ERROR_CODE_INVALID_WORKFLOW_ORDER);
                }
                previous = position;
            }
        }
    }

    private static PnRuntimeException error(String message, String description, HttpStatus status, String code) {
        return new PnRuntimeException(message, description, status.value(), code, null, null);
    }
}
