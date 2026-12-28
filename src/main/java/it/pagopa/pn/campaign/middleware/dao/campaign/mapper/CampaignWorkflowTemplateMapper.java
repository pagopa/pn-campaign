package it.pagopa.pn.campaign.middleware.dao.campaign.mapper;

import it.pagopa.pn.campaign.middleware.dao.campaign.entities.*;
import it.pagopa.pn.campaign.middleware.dao.campaign.entities.CampaignStatus;
import it.pagopa.pn.campaign.model.*;

import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

public final class CampaignWorkflowTemplateMapper {

    private CampaignWorkflowTemplateMapper() {
    }

    private static WorkflowDto toWorkflowDto(WorkflowEntity entity) {
        return WorkflowDto.builder()
                .workflowId(entity.getWorkflowId())
                .desiredFeedback(entity.getDesiredFeedback() == null
                        ? Collections.emptySet()
                        : entity.getDesiredFeedback().stream()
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

    private static WorkflowStepDto toStepDto(WorkflowStepEntity entity) {
        return WorkflowStepDto.builder()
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

    public static CampaignEntity toEntity(Campaign dto) {
        if (dto == null) {
            return null;
        }

        return CampaignEntity.builder()
                .campaignId(dto.getCampaignId())
                .senderId(dto.getSenderId())
                .title(dto.getTitle())
                .descriptionScope(dto.getDescriptionScope())
                .startDate(dto.getStartDate() != null ? dto.getStartDate().toInstant() : null)
                .endDate(dto.getEndDate() != null ? dto.getEndDate().toInstant() : null)
                .status(dto.getStatus() == null
                        ? null
                        : CampaignStatus.valueOf(dto.getStatus().name()))
                .serviceId(dto.getServiceId())
                .taxonomyCode(dto.getTaxonomyCode())
                .workflow(dto.getWorkflow() == null
                        ? null
                        : dto.getWorkflow().stream()
                        .filter(Objects::nonNull)
                        .map(CampaignWorkflowTemplateMapper::toWorkflowEntity)
                        .toList())
                .build();
    }

    private static WorkflowEntity toWorkflowEntity(WorkflowDto dto) {
        return WorkflowEntity.builder()
                .workflowId(dto.getWorkflowId())
                .desiredFeedback(dto.getDesiredFeedback() == null
                        ? null
                        : dto.getDesiredFeedback().stream()
                        .filter(Objects::nonNull)
                        .map(df -> WorkflowDesiredFeedback.valueOf(df.name()))
                        .collect(Collectors.toSet()))
                .steps(dto.getSteps() == null
                        ? null
                        : dto.getSteps().stream()
                        .filter(Objects::nonNull)
                        .map(CampaignWorkflowTemplateMapper::toStepEntity)
                        .toList())
                .build();
    }

    private static WorkflowStepEntity toStepEntity(WorkflowStepDto dto) {
        return WorkflowStepEntity.builder()
                .channel(dto.getChannel() == null
                        ? null
                        : CampaignChannel.valueOf(dto.getChannel().name()))
                .recipientType(emptyToNull(dto.getRecipientType() == null
                        ? null
                        : new HashSet<>(dto.getRecipientType())))
                .timeout(dto.getTimeout())
                .desiredFeedback(emptyToNull(dto.getDesiredFeedback() == null
                        ? null
                        : dto.getDesiredFeedback().stream()
                        .filter(Objects::nonNull)
                        .map(df -> StepDesiredFeedback.valueOf(df.name()))
                        .collect(Collectors.toSet())))
                .sensitiveContent(dto.getSensitiveContent())
                .build();
    }
    private static <T> Set<T> emptyToNull(Set<T> set) {
        return (set == null || set.isEmpty()) ? null : set;
    }
}