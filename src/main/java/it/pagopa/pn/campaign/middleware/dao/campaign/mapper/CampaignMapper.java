package it.pagopa.pn.campaign.middleware.dao.campaign.mapper;

import it.pagopa.pn.campaign.middleware.dao.campaign.entities.*;
import it.pagopa.pn.campaign.middleware.dao.campaign.entities.CampaignStatus;
import it.pagopa.pn.campaign.model.*;

import java.time.ZoneOffset;
import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

public final class CampaignMapper {

    private CampaignMapper() {
    }

    public static CampaignInt toDto(CampaignEntity entity) {
        if (entity == null) {
            return null;
        }

        return CampaignInt.builder()
                .campaignId(entity.getCampaignId())
                .senderId(entity.getSenderId())
                .title(entity.getTitle())
                .descriptionScope(entity.getDescriptionScope())
                .startDate(entity.getStartDate() != null ? entity.getStartDate().atOffset(ZoneOffset.UTC) : null)
                .endDate(entity.getEndDate() != null ? entity.getEndDate().atOffset(ZoneOffset.UTC) : null)
                .status(entity.getStatus() == null
                        ? null
                        : it.pagopa.pn.campaign.model.CampaignStatus.valueOf(entity.getStatus().name()))
                .ioIonfo(entity.getIoIonfo() == null
                        ? null
                        : IoIonfoInt.builder()
                        .serviceId(entity.getIoIonfo().getServiceId())
                        .serviceName(entity.getIoIonfo().getServiceName())
                        .build())
                .taxonomyCode(entity.getTaxonomyCode())
                .workflow(entity.getWorkflow() == null
                        ? Collections.emptyList()
                        : entity.getWorkflow().stream()
                        .filter(Objects::nonNull)
                        .map(CampaignMapper::toWorkflowDto)
                        .toList())
                .build();
    }

    private static WorkflowInt toWorkflowDto(WorkflowEntity entity) {
        return WorkflowInt.builder()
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
                        .map(CampaignMapper::toStepDto)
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
                        .map(df -> it.pagopa.pn.campaign.model.StepDesiredFeedbackType.valueOf(df.name()))
                        .collect(Collectors.toSet()))
                .sensitiveContent(entity.getSensitiveContent())
                .build();
    }

    public static CampaignEntity toEntity(CampaignInt dto) {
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
                .ioIonfo(dto.getIoIonfo() == null
                        ? null
                        : IoIonfoEntity.builder()
                .serviceId(dto.getIoIonfo().getServiceId())
                .serviceName(dto.getIoIonfo().getServiceName())
                .build())
                .taxonomyCode(dto.getTaxonomyCode())
                .workflow(dto.getWorkflow() == null
                        ? null
                        : dto.getWorkflow().stream()
                        .filter(Objects::nonNull)
                        .map(CampaignMapper::toWorkflowEntity)
                        .toList())
                .build();
    }

    private static WorkflowEntity toWorkflowEntity(WorkflowInt dto) {
        return WorkflowEntity.builder()
                .workflowId(dto.getWorkflowId())
                .desiredFeedback(emptyToNull(dto.getDesiredFeedback() == null
                        ? null
                        : dto.getDesiredFeedback().stream()
                        .filter(Objects::nonNull)
                        .map(df -> WorkflowDesiredFeedback.valueOf(df.name()))
                        .collect(Collectors.toSet())))
                .steps(dto.getSteps() == null
                        ? null
                        : dto.getSteps().stream()
                        .filter(Objects::nonNull)
                        .map(CampaignMapper::toStepEntity)
                        .toList())
                .build();
    }

    private static WorkflowStepEntity toStepEntity(WorkflowStepInt dto) {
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