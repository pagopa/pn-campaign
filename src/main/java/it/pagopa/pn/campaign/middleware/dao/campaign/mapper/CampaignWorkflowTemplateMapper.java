package it.pagopa.pn.campaign.middleware.dao.campaign.mapper;

import it.pagopa.pn.campaign.middleware.dao.campaign.entities.CampaignWorkflowTemplateEntity;
import it.pagopa.pn.campaign.middleware.dao.campaign.entities.WorkflowStepEntity;
import it.pagopa.pn.campaign.model.CampaignWorkflowTemplateInt;
import it.pagopa.pn.campaign.model.ChannelType;
import it.pagopa.pn.campaign.model.StepDesiredFeedbackType;
import it.pagopa.pn.campaign.model.WorkflowDesiredFeedbackType;
import it.pagopa.pn.campaign.model.WorkflowStepInt;

import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.stream.Collectors;

public final class CampaignWorkflowTemplateMapper {

    private CampaignWorkflowTemplateMapper() {
    }

    public static CampaignWorkflowTemplateInt toDto(CampaignWorkflowTemplateEntity entity) {
        if (entity == null) {
            return null;
        }

        return CampaignWorkflowTemplateInt.builder()
                .workflowId(entity.getWorkflowId())
                .workflowDesiredFeedback(entity.getWorkflowDesiredFeedback() == null
                        ? Collections.emptySet()
                        : entity.getWorkflowDesiredFeedback().stream()
                        .filter(Objects::nonNull)
                        .map(df -> WorkflowDesiredFeedbackType.valueOf(df.name()))
                        .collect(Collectors.toSet()))
                .steps(entity.getSteps() == null
                        ? Collections.emptyList()
                        : entity.getSteps().stream()
                        .filter(Objects::nonNull)
                        .map(CampaignWorkflowTemplateMapper::toStepDto)
                        .toList())
                .build();
    }

    private static WorkflowStepInt toStepDto(WorkflowStepEntity entity) {
        return WorkflowStepInt.builder()
                .channel(entity.getChannel() == null
                        ? null
                        : ChannelType.valueOf(entity.getChannel().name()))
                .recipientType(entity.getRecipientType() == null
                        ? Collections.emptySet()
                        : new HashSet<>(entity.getRecipientType()))
                .timeout(entity.getTimeout())
                .desiredFeedback(entity.getDesiredFeedback() == null
                        ? Collections.emptySet()
                        : entity.getDesiredFeedback().stream()
                        .filter(Objects::nonNull)
                        .map(df -> StepDesiredFeedbackType.valueOf(df.name()))
                        .collect(Collectors.toSet()))
                .sensitiveContent(entity.getSensitiveContent())
                .build();
    }
}
