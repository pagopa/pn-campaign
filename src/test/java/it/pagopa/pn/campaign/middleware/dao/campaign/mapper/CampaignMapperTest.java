package it.pagopa.pn.campaign.middleware.dao.campaign.mapper;

import it.pagopa.pn.campaign.middleware.dao.campaign.entities.CampaignChannel;
import it.pagopa.pn.campaign.middleware.dao.campaign.entities.CampaignEntity;
import it.pagopa.pn.campaign.middleware.dao.campaign.entities.CampaignStatus;
import it.pagopa.pn.campaign.middleware.dao.campaign.entities.StepDesiredFeedback;
import it.pagopa.pn.campaign.middleware.dao.campaign.entities.WorkflowDesiredFeedback;
import it.pagopa.pn.campaign.middleware.dao.campaign.entities.WorkflowEntity;
import it.pagopa.pn.campaign.middleware.dao.campaign.entities.WorkflowStepEntity;
import it.pagopa.pn.campaign.model.Campaign;
import it.pagopa.pn.campaign.model.ChannelType;
import it.pagopa.pn.campaign.model.StepDesiredFeedbackType;
import it.pagopa.pn.campaign.model.WorkFlowDto;
import it.pagopa.pn.campaign.model.WorkFlowStepDto;
import it.pagopa.pn.commons.utils.qr.models.RecipientTypeInt;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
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

    // ---------- costruttore ----------

    @Test
    void constructorIsPrivate() throws Exception {
        Constructor<CampaignMapper> constructor = CampaignMapper.class.getDeclaredConstructor();
        assertTrue(Modifier.isPrivate(constructor.getModifiers()));
        constructor.setAccessible(true);
        assertNotNull(constructor.newInstance());
    }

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
        assertEquals("service name", dto.getServiceName());
        assertEquals("TAX-1", dto.getTaxonomyCode());

        assertEquals(1, dto.getWorkflow().size());
        WorkFlowDto workflow = dto.getWorkflow().getFirst();
        assertEquals("wf-1", workflow.getWorkflowId());
        assertEquals(
                Set.of(it.pagopa.pn.campaign.model.WorkflowDesiredFeedback.VIEWED,
                        it.pagopa.pn.campaign.model.WorkflowDesiredFeedback.PAID),
                workflow.getDesiredFeedback());

        assertEquals(1, workflow.getSteps().size());
        WorkFlowStepDto step = workflow.getSteps().getFirst();
        assertEquals(ChannelType.EMAIL, step.getChannel());
        assertEquals(Set.of(RecipientTypeInt.PF, RecipientTypeInt.PG), step.getRecipientType());
        assertEquals(Duration.ofHours(48), step.getTimeout());
        assertEquals(Set.of(StepDesiredFeedbackType.READ, StepDesiredFeedbackType.SENT), step.getDesiredFeedback());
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
        entity.setServiceName(null);

        Campaign dto = CampaignMapper.toDto(entity);

        assertNull(dto.getStartDate());
        assertNull(dto.getEndDate());
        assertNull(dto.getStatus());
        assertNull(dto.getServiceName());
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
    void toDtoNullWorkflowDesiredFeedbackBecomesEmptySet() {
        CampaignEntity entity = buildEntity();
        entity.getWorkflow().getFirst().setDesiredFeedback(null);

        Campaign dto = CampaignMapper.toDto(entity);

        assertNotNull(dto.getWorkflow().getFirst().getDesiredFeedback());
        assertTrue(dto.getWorkflow().getFirst().getDesiredFeedback().isEmpty());
    }

    @Test
    void toDtoFiltersNullWorkflowsAndSteps() {
        CampaignEntity entity = buildEntity();
        WorkflowEntity workflow = entity.getWorkflow().getFirst();

        List<WorkflowStepEntity> steps = new ArrayList<>();
        steps.add(null);
        steps.add(workflow.getSteps().getFirst());
        workflow.setSteps(steps);

        List<WorkflowEntity> workflows = new ArrayList<>();
        workflows.add(null);
        workflows.add(workflow);
        entity.setWorkflow(workflows);

        Campaign dto = CampaignMapper.toDto(entity);

        assertEquals(1, dto.getWorkflow().size());
        assertEquals(1, dto.getWorkflow().getFirst().getSteps().size());
    }

    @Test
    void toDtoFiltersNullDesiredFeedbackValues() {
        CampaignEntity entity = buildEntity();
        Set<WorkflowDesiredFeedback> workflowFeedback = new java.util.HashSet<>();
        workflowFeedback.add(null);
        workflowFeedback.add(WorkflowDesiredFeedback.PAID);
        entity.getWorkflow().getFirst().setDesiredFeedback(workflowFeedback);

        Set<StepDesiredFeedback> stepFeedback = new java.util.HashSet<>();
        stepFeedback.add(null);
        stepFeedback.add(StepDesiredFeedback.SKIP);
        entity.getWorkflow().getFirst().getSteps().getFirst().setDesiredFeedback(stepFeedback);

        WorkFlowDto workflow = CampaignMapper.toDto(entity).getWorkflow().getFirst();

        assertEquals(Set.of(it.pagopa.pn.campaign.model.WorkflowDesiredFeedback.PAID), workflow.getDesiredFeedback());
        assertEquals(Set.of(StepDesiredFeedbackType.SKIP), workflow.getSteps().getFirst().getDesiredFeedback());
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
        assertEquals("service name", entity.getServiceName());
        assertEquals("TAX-1", entity.getTaxonomyCode());

        assertEquals(1, entity.getWorkflow().size());
        WorkflowEntity workflow = entity.getWorkflow().getFirst();
        assertEquals("wf-1", workflow.getWorkflowId());
        assertEquals(Set.of(WorkflowDesiredFeedback.VIEWED, WorkflowDesiredFeedback.PAID),
                workflow.getDesiredFeedback());

        assertEquals(1, workflow.getSteps().size());
        WorkflowStepEntity step = workflow.getSteps().getFirst();
        assertEquals(CampaignChannel.EMAIL, step.getChannel());
        assertEquals(Set.of(RecipientTypeInt.PF, RecipientTypeInt.PG), step.getRecipientType());
        assertEquals(Duration.ofHours(48), step.getTimeout());
        assertEquals(Set.of(StepDesiredFeedback.READ, StepDesiredFeedback.SENT), step.getDesiredFeedback());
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
        dto.setServiceName(null);

        CampaignEntity entity = CampaignMapper.toEntity(dto);

        assertNull(entity.getStartDate());
        assertNull(entity.getEndDate());
        assertNull(entity.getStatus());
        assertNull(entity.getServiceName());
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
    void toEntityEmptyStepSetsBecomeNull() {
        Campaign dto = buildDto();
        WorkFlowStepDto step = dto.getWorkflow().getFirst().getSteps().getFirst();
        step.setRecipientType(Collections.emptySet());
        step.setDesiredFeedback(Collections.emptySet());

        WorkflowStepEntity entityStep = CampaignMapper.toEntity(dto).getWorkflow().getFirst().getSteps().getFirst();

        assertNull(entityStep.getRecipientType());
        assertNull(entityStep.getDesiredFeedback());
    }

    @Test
    void toEntityNullStepSetsStayNull() {
        Campaign dto = buildDto();
        WorkFlowStepDto step = dto.getWorkflow().getFirst().getSteps().getFirst();
        step.setRecipientType(null);
        step.setDesiredFeedback(null);

        WorkflowStepEntity entityStep = CampaignMapper.toEntity(dto).getWorkflow().getFirst().getSteps().getFirst();

        assertNull(entityStep.getRecipientType());
        assertNull(entityStep.getDesiredFeedback());
    }

    @Test
    void toEntityEmptyWorkflowDesiredFeedbackBecomesNull() {
        Campaign dto = buildDto();
        dto.getWorkflow().getFirst().setDesiredFeedback(Collections.emptySet());

        assertNull(CampaignMapper.toEntity(dto).getWorkflow().getFirst().getDesiredFeedback());
    }

    @Test
    void toEntityNullWorkflowDesiredFeedbackStaysNull() {
        Campaign dto = buildDto();
        dto.getWorkflow().getFirst().setDesiredFeedback(null);

        assertNull(CampaignMapper.toEntity(dto).getWorkflow().getFirst().getDesiredFeedback());
    }

    @Test
    void toEntityStepWithNullFields() {
        Campaign dto = buildDto();
        WorkFlowStepDto step = dto.getWorkflow().getFirst().getSteps().getFirst();
        step.setChannel(null);
        step.setTimeout(null);
        step.setSensitiveContent(null);

        WorkflowStepEntity entityStep = CampaignMapper.toEntity(dto).getWorkflow().getFirst().getSteps().getFirst();

        assertNull(entityStep.getChannel());
        assertNull(entityStep.getTimeout());
        assertNull(entityStep.getSensitiveContent());
    }

    @Test
    void toEntityFiltersNullWorkflowsAndSteps() {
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

    @Test
    void toEntityFiltersNullDesiredFeedbackValues() {
        Campaign dto = buildDto();
        Set<it.pagopa.pn.campaign.model.WorkflowDesiredFeedback> workflowFeedback = new java.util.HashSet<>();
        workflowFeedback.add(null);
        workflowFeedback.add(it.pagopa.pn.campaign.model.WorkflowDesiredFeedback.VIEWED);
        dto.getWorkflow().getFirst().setDesiredFeedback(workflowFeedback);

        Set<StepDesiredFeedbackType> stepFeedback = new java.util.HashSet<>();
        stepFeedback.add(null);
        stepFeedback.add(StepDesiredFeedbackType.RECEIVED);
        dto.getWorkflow().getFirst().getSteps().getFirst().setDesiredFeedback(stepFeedback);

        WorkflowEntity workflow = CampaignMapper.toEntity(dto).getWorkflow().getFirst();

        assertEquals(Set.of(WorkflowDesiredFeedback.VIEWED), workflow.getDesiredFeedback());
        assertEquals(Set.of(StepDesiredFeedback.RECEIVED), workflow.getSteps().getFirst().getDesiredFeedback());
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

    // ---------- enum: devono avere gli stessi valori nei due versi ----------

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
    void workflowDesiredFeedbackEnumsHaveSameValues() {
        Arrays.stream(WorkflowDesiredFeedback.values()).forEach(value ->
                assertDoesNotThrow(() ->
                        it.pagopa.pn.campaign.model.WorkflowDesiredFeedback.valueOf(value.name())));
        Arrays.stream(it.pagopa.pn.campaign.model.WorkflowDesiredFeedback.values()).forEach(value ->
                assertDoesNotThrow(() -> WorkflowDesiredFeedback.valueOf(value.name())));
    }

    @Test
    void stepDesiredFeedbackEnumsHaveSameValues() {
        Arrays.stream(StepDesiredFeedback.values()).forEach(value ->
                assertDoesNotThrow(() -> StepDesiredFeedbackType.valueOf(value.name())));
        Arrays.stream(StepDesiredFeedbackType.values()).forEach(value ->
                assertDoesNotThrow(() -> StepDesiredFeedback.valueOf(value.name())));
    }

    // ---------- helper ----------

    private static CampaignEntity buildEntity() {
        WorkflowStepEntity step = WorkflowStepEntity.builder()
                .channel(CampaignChannel.EMAIL)
                .recipientType(Set.of(RecipientTypeInt.PF, RecipientTypeInt.PG))
                .timeout(Duration.ofHours(48))
                .desiredFeedback(Set.of(StepDesiredFeedback.READ, StepDesiredFeedback.SENT))
                .sensitiveContent(true)
                .build();

        WorkflowEntity workflow = WorkflowEntity.builder()
                .workflowId("wf-1")
                .desiredFeedback(Set.of(WorkflowDesiredFeedback.VIEWED, WorkflowDesiredFeedback.PAID))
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
                .serviceName("service name")
                .taxonomyCode("TAX-1")
                .workflow(List.of(workflow))
                .build();
    }

    private static Campaign buildDto() {
        WorkFlowStepDto step = WorkFlowStepDto.builder()
                .channel(ChannelType.EMAIL)
                .recipientType(Set.of(RecipientTypeInt.PF, RecipientTypeInt.PG))
                .timeout(Duration.ofHours(48))
                .desiredFeedback(Set.of(StepDesiredFeedbackType.READ, StepDesiredFeedbackType.SENT))
                .sensitiveContent(true)
                .build();

        WorkFlowDto workflow = WorkFlowDto.builder()
                .workflowId("wf-1")
                .desiredFeedback(Set.of(
                        it.pagopa.pn.campaign.model.WorkflowDesiredFeedback.VIEWED,
                        it.pagopa.pn.campaign.model.WorkflowDesiredFeedback.PAID))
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
                .serviceName("service name")
                .taxonomyCode("TAX-1")
                .workflow(List.of(workflow))
                .build();
    }
}