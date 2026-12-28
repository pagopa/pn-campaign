package it.pagopa.pn.campaign.rest;

import it.pagopa.pn.campaign.model.CampaignInt;
import it.pagopa.pn.campaign.model.WorkflowDesiredFeedbackType;
import it.pagopa.pn.campaign.model.WorkflowInt;
import it.pagopa.pn.campaign.model.WorkflowStepInt;
import it.pagopa.pn.campaign.rest.v1.api.CampaignApi;
import it.pagopa.pn.campaign.rest.v1.dto.*;
import it.pagopa.pn.campaign.service.CampaignService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
public class CampaignController implements CampaignApi {

    private final CampaignService campaignService;

    @Override
    public Mono<ResponseEntity<NewCampaignResponseV1>> createNewCampaignV1(String xPagopaPnCxId,
                                                                           Mono<NewCampaignRequestV1> newCampaignRequestV1,
                                                                           ServerWebExchange exchange) {
        return newCampaignRequestV1
                .flatMap(request -> Mono.fromCallable(() ->
                                campaignService.createCampaign(xPagopaPnCxId, toCampaignInt(xPagopaPnCxId, request), request.getWorkflowId()))
                        .subscribeOn(Schedulers.boundedElastic()))
                .map(created -> ResponseEntity.status(HttpStatus.CREATED).body(toResponse(created)));
    }

    private static CampaignInt toCampaignInt(String senderId, NewCampaignRequestV1 request) {
        IOInfo ioInfo = request.getIoInfo();
        return CampaignInt.builder()
                .senderId(senderId)
                .title(request.getTitle())
                .descriptionScope(request.getDescriptionScope())
                .taxonomyCode(request.getTaxonomyCode())
                .serviceId(ioInfo == null ? null : ioInfo.getServiceId())
                .serviceName(ioInfo == null ? null : ioInfo.getServiceName())
                .build();
    }

    private static NewCampaignResponseV1 toResponse(CampaignInt campaign) {
        NewCampaignResponseV1 response = new NewCampaignResponseV1();
        response.setSenderId(UUID.fromString(campaign.getSenderId()));
        response.setCampaignId(campaign.getCampaignId());
        response.setTitle(campaign.getTitle());
        response.setDescriptionScope(campaign.getDescriptionScope());
        response.setStartDate(campaign.getStartDate() == null ? null : campaign.getStartDate().toInstant());
        response.setEndDate(campaign.getEndDate() == null ? null : campaign.getEndDate().toInstant());
        response.setStatus(campaign.getStatus() == null ? null : CampaignStatus.valueOf(campaign.getStatus().name()));
        response.setServiceId(campaign.getServiceId());
        response.setTaxonomyCode(campaign.getTaxonomyCode());
        response.setCreatedAt(campaign.getCreatedAt());
        if (campaign.getServiceId() != null) {
            IOInfo ioInfo = new IOInfo();
            ioInfo.setServiceId(campaign.getServiceId());
            ioInfo.setServiceName(campaign.getServiceName());
            response.setIoInfo(ioInfo);
        }
        if (campaign.getWorkflow() != null && !campaign.getWorkflow().isEmpty()) {
            response.setWorkflow(toWorkflow(campaign.getWorkflow().get(0)));
        }
        return response;
    }

    private static Workflow toWorkflow(WorkflowInt workflow) {
        Workflow dto = new Workflow();
        dto.setWorkflowId(workflow.getWorkflowId());
        dto.setStopOnViewed(workflow.getDesiredFeedback() != null
                && workflow.getDesiredFeedback().contains(WorkflowDesiredFeedbackType.VIEWED));
        dto.setStopOnPaid(workflow.getDesiredFeedback() != null
                && workflow.getDesiredFeedback().contains(WorkflowDesiredFeedbackType.PAID));
        List<WorkflowStepInt> steps = workflow.getSteps() == null ? Collections.emptyList() : workflow.getSteps();
        dto.setSteps(steps.stream().map(CampaignController::toStep).toList());
        return dto;
    }

    private static WorkflowStep toStep(WorkflowStepInt step) {
        WorkflowStep dto = new WorkflowStep();
        dto.setChannel(step.getChannel() == null ? null : ChannelType.valueOf(step.getChannel().name()));
        dto.setRecipientType(step.getRecipientType() == null ? new LinkedHashSet<>()
                : step.getRecipientType().stream()
                .map(r -> RecipientType.valueOf(r.name()))
                .collect(Collectors.toCollection(LinkedHashSet::new)));
        dto.setTimeout(step.getTimeout() == null ? null : step.getTimeout().toString());
        dto.setDesiredFeedback(step.getDesiredFeedback() == null ? new LinkedHashSet<>()
                : step.getDesiredFeedback().stream()
                .map(f -> DesiredFeedbackType.valueOf(f.name()))
                .collect(Collectors.toCollection(LinkedHashSet::new)));
        dto.setSensitiveContent(step.getSensitiveContent());
        return dto;
    }
}
