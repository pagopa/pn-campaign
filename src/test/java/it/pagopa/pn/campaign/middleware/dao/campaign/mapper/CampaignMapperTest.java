package it.pagopa.pn.campaign.middleware.dao.campaign.mapper;

import it.pagopa.pn.campaign.middleware.dao.campaign.entities.CampaignChannel;
import it.pagopa.pn.campaign.middleware.dao.campaign.entities.CampaignEntity;
import it.pagopa.pn.campaign.middleware.dao.campaign.entities.CampaignStatus;
import it.pagopa.pn.campaign.middleware.dao.campaign.entities.DesiredFeedback;
import it.pagopa.pn.campaign.middleware.dao.campaign.entities.WorkflowEntity;
import it.pagopa.pn.campaign.middleware.dao.campaign.entities.WorkflowStepEntity;
import it.pagopa.pn.campaign.model.Campaign;
import it.pagopa.pn.campaign.model.ChannelType;
import it.pagopa.pn.campaign.model.DesiredFeedbackType;
import it.pagopa.pn.campaign.model.WorkFlowDto;
import it.pagopa.pn.campaign.model.WorkFlowStepDto;
import it.pagopa.pn.commons.utils.qr.models.RecipientTypeInt;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class CampaignMapperTest {

    private static final Instant START = Instant.parse("2026-01-01T10:00:00Z");
    private static final Instant END = Instant.parse("2026-12-31T10:00:00Z");

    // ---------- null ----------

    @Test
    void toDtoNullEntityReturnsNull() {
        assertNull(CampaignMapper.toDto(null));
    }

    @Test
    void toEntityNullDtoReturnsNull() {
        assertNull(CampaignMapper.toEntity(null));
    }

    // ---------- Entity -> DTO ----------

    @Test
    void toDtoMapsAllFields() {
        Campaign dto = CampaignMapper.toDto(buildEntity());

        assertEquals("camp-1", dto.getCampaignId());
        assertEquals("sender-1", dto.getSenderId());
        assertEquals("title", dto.getTitle());
        assertEquals("scope", dto.getDescriptionScope());
        assertEquals(START.atOffset(ZoneOffset.UTC), dto.getStartDate());
        assertEquals(END.atOffset(ZoneOffset.UTC), dto.getEndDate());
        assertEquals(it.pagopa.pn.campaign.model.CampaignStatus.IN_PROGRESS, dto.getStatus());
        assertEquals("service-1", dto.getServiceId());
        assertEquals("TAX-1", dto.getTaxonomyCode());

        assertEquals(1, dto.getWorkflow().size());
        WorkFlowDto workflow = dto.getWorkflow().getFirst();
        assertEquals("wf-1", workflow.getWorkflowId());
        assertEquals(Boolean.TRUE, workflow.getStopOnViewed());
        assertEquals(Boolean.FALSE, workflow.getStopOnPaid());

        assertEquals(1, workflow.getSteps().size());
        WorkFlowStepDto step = workflow.getSteps().getFirst();
        assertEquals(ChannelType.EMAIL, step.getChannel());
        assertEquals(Set.of(RecipientTypeInt.PF, RecipientTypeInt.PG), step.getRecipientType());
        assertEquals(Duration.ofHours(48), step.getTimeout());
        assertEquals(Set.of(DesiredFeedbackType.READ, DesiredFeedbackType.SENT), step.getDesiredFeedback());
        assertEquals(Boolean.TRUE, step.getSensitiveContent());
    }

    @Test
    void toDtoStartAndEndDateAreInUtc() {
        Campaign dto = CampaignMapper.toDto(buildEntity());

        assertEquals(ZoneOffset.UTC, dto.getStartDate().getOffset());
        assertEquals(ZoneOffset.UTC, dto.getEndDate().getOffset());
    }

    @Test
    void toDtoNullOptionalFields() {
        CampaignEntity entity = buildEntity();
        entity.setStartDate(null);
        entity.setEndDate(null);
        entity.setStatus(null);

        Campaign dto = CampaignMapper.toDto(entity);

        assertNull(dto.getStartDate());
        assertNull(dto.getEndDate());
        assertNull(dto.getStatus());
    }

    @Test
    void toDtoNullWorkflowBecomesEmptyList() {
        CampaignEntity entity = buildEntity();
        entity.setWorkflow(null);

        Campaign dto = CampaignMapper.toDto(entity);

        assertNotNull(dto.getWorkflow());
        assertTrue(dto.getWorkflow().isEmpty());
    }

    @Test
    void toDtoNullStepsBecomesEmptyList() {
        CampaignEntity entity = buildEntity();
        entity.getWorkflow().getFirst().setSteps(null);

        Campaign dto = CampaignMapper.toDto(entity);

        assertNotNull(dto.getWorkflow().getFirst().getSteps());
        assertTrue(dto.getWorkflow().getFirst().getSteps().isEmpty());
    }

    @Test
    void toDtoFiltersNullWorkflowsAndSteps() {
        CampaignEntity entity = buildEntity();
        List<WorkflowEntity> workflows = new ArrayList<>();
        workflows.add(null);
        workflows.add(entity.getWorkflow().getFirst());
        entity.setWorkflow(workflows);

        List<WorkflowStepEntity> steps = new ArrayList<>();
        steps.add(null);
        steps.add(entity.getWorkflow().get(1).getSteps().getFirst());
        entity.getWorkflow().get(1).setSteps(steps);

        Campaign dto = CampaignMapper.toDto(entity);

        assertEquals(1, dto.getWorkflow().size());
        assertEquals(1, dto.getWorkflow().getFirst().getSteps().size());
    }

    @Test
    void toDtoStepWithNullFields() {
        CampaignEntity entity = buildEntity();
        WorkflowStepEntity step = entity.getWorkflow().getFirst().getSteps().getFirst();
        step.setChannel(null);
        step.setRecipientType(null);
        step.setDesiredFeedback(null);
        step.setTimeout(null);
        step.setSensitiveContent(null);

        WorkFlowStepDto dto = CampaignMapper.toDto(entity).getWorkflow().getFirst().getSteps().getFirst();

        assertNull(dto.getChannel());
        assertNull(dto.getTimeout());
        assertNull(dto.getSensitiveContent());
        assertTrue(dto.getRecipientType().isEmpty());
        assertTrue(dto.getDesiredFeedback().isEmpty());
    }

    // ---------- DTO -> Entity ----------

    @Test
    void toEntityMapsAllFields() {
        CampaignEntity entity = CampaignMapper.toEntity(buildDto());

        assertEquals("camp-1", entity.getCampaignId());
        assertEquals("sender-1", entity.getSenderId());
        assertEquals("title", entity.getTitle());
        assertEquals("scope", entity.getDescriptionScope());
        assertEquals(START, entity.getStartDate());
        assertEquals(END, entity.getEndDate());
        assertEquals(CampaignStatus.IN_PROGRESS, entity.getStatus());
        assertEquals("service-1", entity.getServiceId());
        assertEquals("TAX-1", entity.getTaxonomyCode());

        assertEquals(1, entity.getWorkflow().size());
        WorkflowEntity workflow = entity.getWorkflow().getFirst();
        assertEquals("wf-1", workflow.getWorkflowId());
        assertEquals(Boolean.TRUE, workflow.getStopOnViewed());
        assertEquals(Boolean.FALSE, workflow.getStopOnPaid());

        assertEquals(1, workflow.getSteps().size());
        WorkflowStepEntity step = workflow.getSteps().getFirst();
        assertEquals(CampaignChannel.EMAIL, step.getChannel());
        assertEquals(Set.of(RecipientTypeInt.PF, RecipientTypeInt.PG), step.getRecipientType());
        assertEquals(Duration.ofHours(48), step.getTimeout());
        assertEquals(Set.of(DesiredFeedback.READ, DesiredFeedback.SENT), step.getDesiredFeedback());
        assertEquals(Boolean.TRUE, step.getSensitiveContent());
    }

    @Test
    void toEntityConvertsOffsetDateTimeWithNonUtcOffsetToSameInstant() {
        Campaign dto = buildDto();
        dto.setStartDate(OffsetDateTime.parse("2026-01-01T11:00:00+01:00"));

        CampaignEntity entity = CampaignMapper.toEntity(dto);

        assertEquals(Instant.parse("2026-01-01T10:00:00Z"), entity.getStartDate());
    }

    @Test
    void toEntityNullOptionalFields() {
        Campaign dto = buildDto();
        dto.setStartDate(null);
        dto.setEndDate(null);
        dto.setStatus(null);

        CampaignEntity entity = CampaignMapper.toEntity(dto);

        assertNull(entity.getStartDate());
        assertNull(entity.getEndDate());
        assertNull(entity.getStatus());
    }

    @Test
    void toEntityNullWorkflowStaysNull() {
        Campaign dto = buildDto();
        dto.setWorkflow(null);

        assertNull(CampaignMapper.toEntity(dto).getWorkflow());
    }

    @Test
    void toEntityNullStepsStaysNull() {
        Campaign dto = buildDto();
        dto.getWorkflow().getFirst().setSteps(null);

        assertNull(CampaignMapper.toEntity(dto).getWorkflow().getFirst().getSteps());
    }

    @Test
    void toEntityEmptySetsBecomeNull() {
        Campaign dto = buildDto();
        WorkFlowStepDto step = dto.getWorkflow().getFirst().getSteps().getFirst();
        step.setRecipientType(Collections.emptySet());
        step.setDesiredFeedback(Collections.emptySet());

        WorkflowStepEntity entityStep = CampaignMapper.toEntity(dto).getWorkflow().getFirst().getSteps().getFirst();

        assertNull(entityStep.getRecipientType());
        assertNull(entityStep.getDesiredFeedback());
    }

    @Test
    void toEntityNullSetsStayNull() {
        Campaign dto = buildDto();
        WorkFlowStepDto step = dto.getWorkflow().getFirst().getSteps().getFirst();
        step.setRecipientType(null);
        step.setDesiredFeedback(null);

        WorkflowStepEntity entityStep = CampaignMapper.toEntity(dto).getWorkflow().getFirst().getSteps().getFirst();

        assertNull(entityStep.getRecipientType());
        assertNull(entityStep.getDesiredFeedback());
    }

    @Test
    void toEntityFiltersNullWorkflowsStepsAndFeedbacks() {
        Campaign dto = buildDto();
        WorkFlowDto workflow = dto.getWorkflow().getFirst();

        List<WorkFlowStepDto> steps = new ArrayList<>();
        steps.add(null);
        steps.add(workflow.getSteps().getFirst());
        workflow.setSteps(steps);

        List<WorkFlowDto> workflows = new ArrayList<>();
        workflows.add(null);
        workflows.add(workflow);
        dto.setWorkflow(workflows);

        CampaignEntity entity = CampaignMapper.toEntity(dto);

        assertEquals(1, entity.getWorkflow().size());
        assertEquals(1, entity.getWorkflow().getFirst().getSteps().size());
    }

    // ---------- round trip ----------

    @Test
    void roundTripEntityDtoEntityKeepsData() {
        CampaignEntity original = buildEntity();

        CampaignEntity result = CampaignMapper.toEntity(CampaignMapper.toDto(original));

        assertEquals(original, result);
    }

    @Test
    void roundTripDtoEntityDtoKeepsData() {
        Campaign original = buildDto();

        Campaign result = CampaignMapper.toDto(CampaignMapper.toEntity(original));

        assertEquals(original, result);
    }

    // ---------- enum ----------

    @Test
    void campaignStatusEnumsHaveSameValues() {
        Arrays.stream(CampaignStatus.values()).forEach(value ->
                assertDoesNotThrow(() -> it.pagopa.pn.campaign.model.CampaignStatus.valueOf(value.name())));
        Arrays.stream(it.pagopa.pn.campaign.model.CampaignStatus.values()).forEach(value ->
                assertDoesNotThrow(() -> CampaignStatus.valueOf(value.name())));
    }

    @Test
    void channelEnumsHaveSameValues() {
        Arrays.stream(CampaignChannel.values()).forEach(value ->
                assertDoesNotThrow(() -> ChannelType.valueOf(value.name())));
        Arrays.stream(ChannelType.values()).forEach(value ->
                assertDoesNotThrow(() -> CampaignChannel.valueOf(value.name())));
    }

    @Test
    void desiredFeedbackEnumsHaveSameValues() {
        Arrays.stream(DesiredFeedback.values()).forEach(value ->
                assertDoesNotThrow(() -> DesiredFeedbackType.valueOf(value.name())));
        Arrays.stream(DesiredFeedbackType.values()).forEach(value ->
                assertDoesNotThrow(() -> DesiredFeedback.valueOf(value.name())));
    }

    // ---------- helper ----------

    private static CampaignEntity buildEntity() {
        WorkflowStepEntity step = WorkflowStepEntity.builder()
                .channel(CampaignChannel.EMAIL)
                .recipientType(Set.of(RecipientTypeInt.PF, RecipientTypeInt.PG))
                .timeout(Duration.ofHours(48))
                .desiredFeedback(Set.of(DesiredFeedback.READ, DesiredFeedback.SENT))
                .sensitiveContent(true)
                .build();

        WorkflowEntity workflow = WorkflowEntity.builder()
                .workflowId("wf-1")
                .stopOnViewed(true)
                .stopOnPaid(false)
                .steps(List.of(step))
                .build();

        return CampaignEntity.builder()
                .campaignId("camp-1")
                .senderId("sender-1")
                .title("title")
                .descriptionScope("scope")
                .startDate(START)
                .endDate(END)
                .status(CampaignStatus.IN_PROGRESS)
                .serviceId("service-1")
                .taxonomyCode("TAX-1")
                .workflow(List.of(workflow))
                .build();
    }

    private static Campaign buildDto() {
        WorkFlowStepDto step = WorkFlowStepDto.builder()
                .channel(ChannelType.EMAIL)
                .recipientType(Set.of(RecipientTypeInt.PF, RecipientTypeInt.PG))
                .timeout(Duration.ofHours(48))
                .desiredFeedback(Set.of(DesiredFeedbackType.READ, DesiredFeedbackType.SENT))
                .sensitiveContent(true)
                .build();

        WorkFlowDto workflow = WorkFlowDto.builder()
                .workflowId("wf-1")
                .stopOnViewed(true)
                .stopOnPaid(false)
                .steps(List.of(step))
                .build();

        return Campaign.builder()
                .campaignId("camp-1")
                .senderId("sender-1")
                .title("title")
                .descriptionScope("scope")
                .startDate(START.atOffset(ZoneOffset.UTC))
                .endDate(END.atOffset(ZoneOffset.UTC))
                .status(it.pagopa.pn.campaign.model.CampaignStatus.IN_PROGRESS)
                .serviceId("service-1")
                .taxonomyCode("TAX-1")
                .workflow(List.of(workflow))
                .build();
    }
}