package it.pagopa.pn.campaign.middleware.dao.campaign.dao;

import it.pagopa.pn.campaign.AbstractTestConfiguration;
import it.pagopa.pn.campaign.LocalStackTestConfig;
import it.pagopa.pn.campaign.MockAWSObjectsTestConfig;
import it.pagopa.pn.campaign.config.PnCampaignConfigs;
import it.pagopa.pn.campaign.middleware.dao.campaign.CampaignDaoDynamo;
import it.pagopa.pn.campaign.middleware.dao.campaign.entities.*;
import it.pagopa.pn.campaign.model.PnLastEvaluatedKey;
import it.pagopa.pn.commons.utils.qr.models.RecipientTypeInt;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.model.Page;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.ConditionalCheckFailedException;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.fail;

@Import({LocalStackTestConfig.class, MockAWSObjectsTestConfig.class})
@TestPropertySource(properties = {
        "pn.campaign.campaignDAO.campaignsTableName=pn-Campaigns"
})
public class CampaignDaoDynamoIT extends AbstractTestConfiguration {

    private static final String SENDER_ID = "sender-it-1";
    private static final String OTHER_SENDER_ID = "sender-it-2";

    @Autowired
    private CampaignDaoDynamo campaignDao;

    @Autowired
    private DynamoDbEnhancedClient dynamoDbEnhancedClient;

    @Autowired
    private PnCampaignConfigs config;

    private DynamoDbTable<CampaignEntity> testTable;

    @BeforeEach
    void setup() {
        testTable = dynamoDbEnhancedClient.table(
                config.getCampaignDAO().getCampaignsTableName(),
                TableSchema.fromBean(CampaignEntity.class));
    }

    // ------------------------------------------------------------------
    // getBySenderId
    // ------------------------------------------------------------------

    @Test
    void getBySenderIdFirstPage() {
        //Given
        CampaignEntity campaign1 = newCampaign(SENDER_ID, "campaign-1");
        CampaignEntity campaign2 = newCampaign(SENDER_ID, "campaign-2");
        CampaignEntity campaign3 = newCampaign(SENDER_ID, "campaign-3");
        cleanAndInsert(campaign1, campaign2, campaign3);

        //When
        try {
            Page<CampaignEntity> result = campaignDao.getBySenderId(SENDER_ID, 2, null);

            //Then
            Assertions.assertNotNull(result);
            Assertions.assertEquals(2, result.items().size());
            Assertions.assertEquals(campaign1, result.items().get(0));
            Assertions.assertEquals(campaign2, result.items().get(1));
            Assertions.assertNotNull(result.lastEvaluatedKey());
        } finally {
            cleanup(campaign1, campaign2, campaign3);
        }
    }

    @Test
    void getBySenderIdAllInOnePage() {
        //Given
        CampaignEntity campaign1 = newCampaign(SENDER_ID, "campaign-1");
        CampaignEntity campaign2 = newCampaign(SENDER_ID, "campaign-2");
        CampaignEntity campaign3 = newCampaign(SENDER_ID, "campaign-3");
        cleanAndInsert(campaign1, campaign2, campaign3);

        //When
        try {
            Page<CampaignEntity> result = campaignDao.getBySenderId(SENDER_ID, 10, null);

            //Then
            Assertions.assertNotNull(result);
            Assertions.assertEquals(3, result.items().size());
            Assertions.assertTrue(result.items().contains(campaign1));
            Assertions.assertTrue(result.items().contains(campaign2));
            Assertions.assertTrue(result.items().contains(campaign3));
            Assertions.assertNull(result.lastEvaluatedKey());
        } finally {
            cleanup(campaign1, campaign2, campaign3);
        }
    }

    @Test
    void getBySenderIdOrderedByCampaignIdAscending() {
        //Given (inserite in ordine sparso)
        CampaignEntity campaign3 = newCampaign(SENDER_ID, "campaign-3");
        CampaignEntity campaign1 = newCampaign(SENDER_ID, "campaign-1");
        CampaignEntity campaign2 = newCampaign(SENDER_ID, "campaign-2");
        cleanAndInsert(campaign3, campaign1, campaign2);

        //When
        try {
            Page<CampaignEntity> result = campaignDao.getBySenderId(SENDER_ID, 10, null);

            //Then
            Assertions.assertNotNull(result);
            Assertions.assertEquals(
                    List.of("campaign-1", "campaign-2", "campaign-3"),
                    result.items().stream().map(CampaignEntity::getCampaignId).toList());
        } finally {
            cleanup(campaign1, campaign2, campaign3);
        }
    }

    @Test
    void getBySenderIdSecondPageWithLastEvaluatedKey() {
        //Given
        CampaignEntity campaign1 = newCampaign(SENDER_ID, "campaign-1");
        CampaignEntity campaign2 = newCampaign(SENDER_ID, "campaign-2");
        CampaignEntity campaign3 = newCampaign(SENDER_ID, "campaign-3");
        cleanAndInsert(campaign1, campaign2, campaign3);

        try {
            //When
            Page<CampaignEntity> result1 = campaignDao.getBySenderId(SENDER_ID, 2, null);
            Assertions.assertNotNull(result1);
            Assertions.assertNotNull(result1.lastEvaluatedKey());
            Assertions.assertEquals(2, result1.items().size());

            PnLastEvaluatedKey lastEvaluatedKey = new PnLastEvaluatedKey();
            lastEvaluatedKey.setInternalLastEvaluatedKey(result1.lastEvaluatedKey());
            Page<CampaignEntity> result2 = campaignDao.getBySenderId(SENDER_ID, 2, lastEvaluatedKey);

            //Then
            Assertions.assertNotNull(result2);
            Assertions.assertEquals(1, result2.items().size());
            Assertions.assertEquals(campaign3, result2.items().getFirst());
            Assertions.assertNull(result2.lastEvaluatedKey());
        } finally {
            cleanup(campaign1, campaign2, campaign3);
        }
    }

    @Test
    void getBySenderIdLastEvaluatedKeyContainsPartitionAndSortKey() {
        //Given
        CampaignEntity campaign1 = newCampaign(SENDER_ID, "campaign-1");
        CampaignEntity campaign2 = newCampaign(SENDER_ID, "campaign-2");
        cleanAndInsert(campaign1, campaign2);

        //When
        try {
            Page<CampaignEntity> result = campaignDao.getBySenderId(SENDER_ID, 1, null);

            //Then
            Assertions.assertNotNull(result);
            Assertions.assertNotNull(result.lastEvaluatedKey());
            Assertions.assertEquals(SENDER_ID, result.lastEvaluatedKey().get(CampaignEntity.COL_SENDER_ID).s());
            Assertions.assertEquals("campaign-1", result.lastEvaluatedKey().get(CampaignEntity.COL_CAMPAIGN_ID).s());
        } finally {
            cleanup(campaign1, campaign2);
        }
    }

    @Test
    void getBySenderIdFullTraversalOneItemPerPage() {
        //Given
        CampaignEntity campaign1 = newCampaign(SENDER_ID, "campaign-1");
        CampaignEntity campaign2 = newCampaign(SENDER_ID, "campaign-2");
        CampaignEntity campaign3 = newCampaign(SENDER_ID, "campaign-3");
        cleanAndInsert(campaign1, campaign2, campaign3);

        //When
        List<String> collectedIds = new ArrayList<>();
        try {
            PnLastEvaluatedKey lastEvaluatedKey = null;
            int guard = 0;
            do {
                Page<CampaignEntity> page = campaignDao.getBySenderId(SENDER_ID, 1, lastEvaluatedKey);
                Assertions.assertNotNull(page);
                page.items().forEach(item -> collectedIds.add(item.getCampaignId()));

                if (page.lastEvaluatedKey() != null) {
                    lastEvaluatedKey = new PnLastEvaluatedKey();
                    lastEvaluatedKey.setInternalLastEvaluatedKey(page.lastEvaluatedKey());
                } else {
                    lastEvaluatedKey = null;
                }
                guard++;
            } while (lastEvaluatedKey != null && guard < 10);

            //Then
            Assertions.assertEquals(List.of("campaign-1", "campaign-2", "campaign-3"), collectedIds);
        } finally {
            cleanup(campaign1, campaign2, campaign3);
        }
    }

    @Test
    void getBySenderIdOnlyReturnsCampaignsOfTheSender() {
        //Given
        CampaignEntity campaignOfSender = newCampaign(SENDER_ID, "campaign-1");
        CampaignEntity campaignOfOtherSender = newCampaign(OTHER_SENDER_ID, "campaign-2");
        cleanAndInsert(campaignOfSender, campaignOfOtherSender);

        //When
        try {
            Page<CampaignEntity> result = campaignDao.getBySenderId(SENDER_ID, 10, null);

            //Then
            Assertions.assertNotNull(result);
            Assertions.assertEquals(1, result.items().size());
            Assertions.assertTrue(result.items().contains(campaignOfSender));
            Assertions.assertFalse(result.items().contains(campaignOfOtherSender));
        } finally {
            cleanup(campaignOfSender, campaignOfOtherSender);
        }
    }

    @Test
    void getBySenderIdNoCampaigns() {
        //Given
        CampaignEntity campaign = newCampaign(SENDER_ID, "campaign-1");
        cleanup(campaign);

        //When
        Page<CampaignEntity> result = campaignDao.getBySenderId(SENDER_ID, 10, null);

        //Then
        Assertions.assertNotNull(result);
        Assertions.assertTrue(result.items().isEmpty());
        Assertions.assertNull(result.lastEvaluatedKey());
    }

    @Test
    void getBySenderIdEmptyInternalKeyBehavesAsFirstPage() {
        //Given
        CampaignEntity campaign1 = newCampaign(SENDER_ID, "campaign-1");
        CampaignEntity campaign2 = newCampaign(SENDER_ID, "campaign-2");
        cleanAndInsert(campaign1, campaign2);

        PnLastEvaluatedKey lastEvaluatedKey = new PnLastEvaluatedKey();
        lastEvaluatedKey.setInternalLastEvaluatedKey(new HashMap<>());

        //When
        try {
            Page<CampaignEntity> result = campaignDao.getBySenderId(SENDER_ID, 10, lastEvaluatedKey);

            //Then
            Assertions.assertNotNull(result);
            Assertions.assertEquals(2, result.items().size());
            Assertions.assertTrue(result.items().contains(campaign1));
            Assertions.assertTrue(result.items().contains(campaign2));
        } finally {
            cleanup(campaign1, campaign2);
        }
    }

    @Test
    void getBySenderIdNullInternalKeyBehavesAsFirstPage() {
        //Given
        CampaignEntity campaign1 = newCampaign(SENDER_ID, "campaign-1");
        cleanAndInsert(campaign1);

        PnLastEvaluatedKey lastEvaluatedKey = new PnLastEvaluatedKey();
        lastEvaluatedKey.setInternalLastEvaluatedKey(null);

        //When
        try {
            Page<CampaignEntity> result = campaignDao.getBySenderId(SENDER_ID, 10, lastEvaluatedKey);

            //Then
            Assertions.assertNotNull(result);
            Assertions.assertEquals(1, result.items().size());
            Assertions.assertEquals(campaign1, result.items().getFirst());
        } finally {
            cleanup(campaign1);
        }
    }

    @Test
    void getBySenderIdStartKeyAfterLastItemReturnsEmptyPage() {
        //Given
        CampaignEntity campaign1 = newCampaign(SENDER_ID, "campaign-1");
        CampaignEntity campaign2 = newCampaign(SENDER_ID, "campaign-2");
        cleanAndInsert(campaign1, campaign2);

        Map<String, AttributeValue> key = new HashMap<>();
        key.put(CampaignEntity.COL_SENDER_ID, AttributeValue.builder().s(SENDER_ID).build());
        key.put(CampaignEntity.COL_CAMPAIGN_ID, AttributeValue.builder().s("campaign-2").build());
        PnLastEvaluatedKey lastEvaluatedKey = new PnLastEvaluatedKey();
        lastEvaluatedKey.setInternalLastEvaluatedKey(key);

        //When
        try {
            Page<CampaignEntity> result = campaignDao.getBySenderId(SENDER_ID, 10, lastEvaluatedKey);

            //Then
            Assertions.assertNotNull(result);
            Assertions.assertTrue(result.items().isEmpty());
            Assertions.assertNull(result.lastEvaluatedKey());
        } finally {
            cleanup(campaign1, campaign2);
        }
    }

    // ------------------------------------------------------------------
    // getByCampaignIdAndSenderId
    // ------------------------------------------------------------------

    @Test
    void getByCampaignIdAndSenderId() {
        //Given
        CampaignEntity campaign = newCampaign(SENDER_ID, "campaign-1");
        cleanAndInsert(campaign);

        //When
        try {
            CampaignEntity result = campaignDao.getByCampaignIdAndSenderId("campaign-1", SENDER_ID);

            //Then
            Assertions.assertNotNull(result);
            Assertions.assertEquals(campaign, result);
            Assertions.assertEquals(SENDER_ID, result.getSenderId());
            Assertions.assertEquals("campaign-1", result.getCampaignId());
            Assertions.assertEquals(campaign.getTitle(), result.getTitle());
            Assertions.assertEquals(campaign.getIoIonfo().getServiceName(), result.getIoIonfo().getServiceName());
            Assertions.assertEquals(CampaignStatus.DRAFT, result.getStatus());
        } catch (Exception e) {
            fail(e);
        } finally {
            cleanup(campaign);
        }
    }

    @Test
    void getByCampaignIdAndSenderIdNotFound() {
        //Given
        CampaignEntity campaign = newCampaign(SENDER_ID, "campaign-1");
        cleanup(campaign);

        //When
        CampaignEntity result = campaignDao.getByCampaignIdAndSenderId("campaign-1", SENDER_ID);

        //Then
        Assertions.assertNull(result);
    }

    @Test
    void createPersistsCampaign() {
        CampaignEntity campaign = newCampaign(SENDER_ID, "campaign-create");
        cleanup(campaign);

        try {
            CampaignEntity result = campaignDao.create(campaign);

            Assertions.assertNotNull(result);
            Assertions.assertEquals(campaign, result);
            Assertions.assertEquals(campaign,
                    campaignDao.getByCampaignIdAndSenderId(campaign.getCampaignId(), SENDER_ID));
        } finally {
            cleanup(campaign);
        }
    }

    @Test
    void createGeneratesNewIdWhenCampaignIdAlreadyExists() {
        String conflictingCampaignId = "campaign-create-conflict";
        CampaignEntity existingCampaign = newCampaign(SENDER_ID, conflictingCampaignId);
        CampaignEntity newCampaign = newCampaign(SENDER_ID, conflictingCampaignId);
        newCampaign.setTitle("new campaign");
        cleanAndInsert(existingCampaign);

        try {
            CampaignEntity result = campaignDao.create(newCampaign);

            Assertions.assertNotNull(result);
            Assertions.assertNotEquals(conflictingCampaignId, result.getCampaignId());
            Assertions.assertDoesNotThrow(() -> UUID.fromString(result.getCampaignId()));
            Assertions.assertEquals("new campaign", result.getTitle());
            Assertions.assertEquals(existingCampaign,
                    campaignDao.getByCampaignIdAndSenderId(conflictingCampaignId, SENDER_ID));
            Assertions.assertEquals(newCampaign,
                    campaignDao.getByCampaignIdAndSenderId(result.getCampaignId(), SENDER_ID));
        } finally {
            cleanup(existingCampaign, newCampaign);
        }
    }

    @Test
    void updateCampaignRejectsNonDraftStoredStatus() {
        String campaignId = "campaign-update-non-draft";
        CampaignEntity existing = newCampaign(SENDER_ID, campaignId);
        existing.setStatus(CampaignStatus.IN_PROGRESS);
        CampaignEntity replacement = newCampaign(SENDER_ID, campaignId);
        replacement.setTitle("Updated title");
        cleanAndInsert(existing);

        try {
            Assertions.assertThrows(ConditionalCheckFailedException.class,
                    () -> campaignDao.updateCampaign(replacement));
            Assertions.assertEquals(existing, campaignDao.getByCampaignIdAndSenderId(campaignId, SENDER_ID));
        } finally {
            cleanup(existing);
        }
    }

    @Test
    void partialUpdateCampaignPersistsChangesWhenStatusMatches() {
        String campaignId = "campaign-update";
        CampaignEntity existing = newCampaign(SENDER_ID, campaignId);
        CampaignEntity patch = CampaignEntity.builder()
                .senderId(SENDER_ID)
                .campaignId(campaignId)
                .title("Updated title")
                .status(CampaignStatus.IN_PROGRESS)
                .build();
        cleanAndInsert(existing);

        try {
            CampaignEntity updated = campaignDao.partialUpdateCampaign(patch, CampaignStatus.DRAFT);

            existing.setTitle(patch.getTitle());
            existing.setStatus(patch.getStatus());
            Assertions.assertEquals(existing, updated);
            Assertions.assertEquals(existing, campaignDao.getByCampaignIdAndSenderId(campaignId, SENDER_ID));
        } finally {
            cleanup(existing);
        }
    }

    @Test
    void partialUpdateCampaignLeavesCampaignUnchangedWhenStatusDoesNotMatch() {
        String campaignId = "campaign-update-stale-status";
        CampaignEntity existing = newCampaign(SENDER_ID, campaignId);
        CampaignEntity patch = CampaignEntity.builder()
                .senderId(SENDER_ID)
                .campaignId(campaignId)
                .title("Updated title")
                .build();
        cleanAndInsert(existing);

        try {
            Assertions.assertThrows(ConditionalCheckFailedException.class,
                    () -> campaignDao.partialUpdateCampaign(patch, CampaignStatus.IN_PROGRESS));
            Assertions.assertEquals(existing, campaignDao.getByCampaignIdAndSenderId(campaignId, SENDER_ID));
        } finally {
            cleanup(existing);
        }
    }

    @Test
    void getByCampaignIdAndSenderIdWrongSender() {
        //Given
        CampaignEntity campaign = newCampaign(SENDER_ID, "campaign-1");
        cleanAndInsert(campaign);

        //When
        try {
            CampaignEntity result = campaignDao.getByCampaignIdAndSenderId("campaign-1", OTHER_SENDER_ID);

            //Then
            Assertions.assertNull(result);
        } finally {
            cleanup(campaign);
        }
    }

    @Test
    void getByCampaignIdAndSenderIdSameCampaignIdDifferentSenders() {
        //Given
        CampaignEntity campaignOfSender = newCampaign(SENDER_ID, "campaign-1");
        campaignOfSender.setTitle("title of sender 1");
        CampaignEntity campaignOfOtherSender = newCampaign(OTHER_SENDER_ID, "campaign-1");
        campaignOfOtherSender.setTitle("title of sender 2");
        cleanAndInsert(campaignOfSender, campaignOfOtherSender);

        //When
        try {
            CampaignEntity result1 = campaignDao.getByCampaignIdAndSenderId("campaign-1", SENDER_ID);
            CampaignEntity result2 = campaignDao.getByCampaignIdAndSenderId("campaign-1", OTHER_SENDER_ID);

            //Then
            Assertions.assertNotNull(result1);
            Assertions.assertNotNull(result2);
            Assertions.assertEquals("title of sender 1", result1.getTitle());
            Assertions.assertEquals("title of sender 2", result2.getTitle());
        } finally {
            cleanup(campaignOfSender, campaignOfOtherSender);
        }
    }

    @Test
    void getByCampaignIdAndSenderIdWorkflowIsPersistedCorrectly() {
        //Given
        CampaignEntity campaign = newCampaign(SENDER_ID, "campaign-1");
        WorkflowStepEntity secondStep = WorkflowStepEntity.builder()
                .channel(CampaignChannel.EMAIL)
                .recipientType(Set.of(RecipientTypeInt.PF, RecipientTypeInt.PG))
                .timeout(Duration.ofDays(2))
                .desiredFeedback(Set.of(StepDesiredFeedback.RECEIVED, StepDesiredFeedback.SENT))
                .sensitiveContent(true)
                .build();
        WorkflowEntity workflow = campaign.getWorkflow().getFirst();
        workflow.setSteps(List.of(workflow.getSteps().getFirst(), secondStep));
        cleanAndInsert(campaign);

        //When
        try {
            CampaignEntity result = campaignDao.getByCampaignIdAndSenderId("campaign-1", SENDER_ID);

            //Then
            Assertions.assertNotNull(result);
            Assertions.assertEquals(1, result.getWorkflow().size());

            WorkflowEntity resultWorkflow = result.getWorkflow().getFirst();
            Assertions.assertEquals("workflow-campaign-1", resultWorkflow.getWorkflowId());
            Assertions.assertEquals(
                    Set.of(WorkflowDesiredFeedback.VIEWED, WorkflowDesiredFeedback.PAID),
                    resultWorkflow.getDesiredFeedback());
            Assertions.assertEquals(2, resultWorkflow.getSteps().size());

            WorkflowStepEntity step = resultWorkflow.getSteps().get(1);
            Assertions.assertEquals(CampaignChannel.EMAIL, step.getChannel());
            Assertions.assertEquals(Duration.ofDays(2), step.getTimeout());
            Assertions.assertEquals(Set.of(RecipientTypeInt.PF, RecipientTypeInt.PG), step.getRecipientType());
            Assertions.assertEquals(
                    Set.of(StepDesiredFeedback.RECEIVED, StepDesiredFeedback.SENT),
                    step.getDesiredFeedback());
            Assertions.assertEquals(Boolean.TRUE, step.getSensitiveContent());
        } finally {
            cleanup(campaign);
        }
    }

    @Test
    void getByCampaignIdAndSenderIdWithoutWorkflow() {
        //Given
        CampaignEntity campaign = newCampaign(SENDER_ID, "campaign-1");
        campaign.setWorkflow(null);
        cleanAndInsert(campaign);

        //When
        try {
            CampaignEntity result = campaignDao.getByCampaignIdAndSenderId("campaign-1", SENDER_ID);

            //Then
            Assertions.assertNotNull(result);
            Assertions.assertNull(result.getWorkflow());
            Assertions.assertEquals(campaign.getTitle(), result.getTitle());
        } finally {
            cleanup(campaign);
        }
    }

    @Test
    void getByCampaignIdAndSenderIdWorkflowWithoutDesiredFeedback() {
        //Given
        CampaignEntity campaign = newCampaign(SENDER_ID, "campaign-1");
        campaign.getWorkflow().getFirst().setDesiredFeedback(null);
        cleanAndInsert(campaign);

        //When
        try {
            CampaignEntity result = campaignDao.getByCampaignIdAndSenderId("campaign-1", SENDER_ID);

            //Then
            Assertions.assertNotNull(result);
            Assertions.assertNull(result.getWorkflow().getFirst().getDesiredFeedback());
            Assertions.assertEquals(1, result.getWorkflow().getFirst().getSteps().size());
        } finally {
            cleanup(campaign);
        }
    }

    // ------------------------------------------------------------------
    // helper
    // ------------------------------------------------------------------

    public static CampaignEntity newCampaign(String senderId, String campaignId) {
        CampaignEntity c = new CampaignEntity();
        c.setSenderId(senderId);
        c.setCampaignId(campaignId);
        c.setTitle("title " + campaignId);
        c.setDescriptionScope("description " + campaignId);
        c.setStartDate(Instant.parse("2025-01-01T00:00:00Z"));
        c.setEndDate(Instant.parse("2025-12-31T00:00:00Z"));
        c.setStatus(CampaignStatus.DRAFT);
        c.setIoIonfo(new IoIonfoEntity("service-1", "service name"));
        c.setTaxonomyCode("010101P");
        c.setWorkflow(List.of(newWorkflow("workflow-" + campaignId)));
        return c;
    }

    public static WorkflowEntity newWorkflow(String workflowId) {
        WorkflowStepEntity step = WorkflowStepEntity.builder()
                .channel(CampaignChannel.IO)
                .recipientType(Set.of(RecipientTypeInt.PF))
                .timeout(Duration.ofHours(48))
                .desiredFeedback(Set.of(StepDesiredFeedback.READ))
                .sensitiveContent(false)
                .build();

        return WorkflowEntity.builder()
                .workflowId(workflowId)
                .desiredFeedback(Set.of(WorkflowDesiredFeedback.VIEWED, WorkflowDesiredFeedback.PAID))
                .steps(List.of(step))
                .build();
    }

    private void cleanAndInsert(CampaignEntity... campaigns) {
        for (CampaignEntity campaign : campaigns) {
            try {
                delete(campaign);
            } catch (Exception e) {
                System.out.println("Nothing to remove");
            }
        }
        for (CampaignEntity campaign : campaigns) {
            testTable.putItem(campaign);
        }
    }

    private void cleanup(CampaignEntity... campaigns) {
        for (CampaignEntity campaign : campaigns) {
            try {
                delete(campaign);
            } catch (Exception e) {
                System.out.println("Nothing to remove");
            }
        }
    }

    private void delete(CampaignEntity campaign) {
        Key key = Key.builder()
                .partitionValue(campaign.getSenderId())
                .sortValue(campaign.getCampaignId())
                .build();
        testTable.deleteItem(key);
    }
}