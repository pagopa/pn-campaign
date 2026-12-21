package it.pagopa.pn.campaign.middleware.dao.campaign.dao;

import it.pagopa.pn.campaign.AbstractTestConfiguration;
import it.pagopa.pn.campaign.LocalStackTestConfig;
import it.pagopa.pn.campaign.MockAWSObjectsTestConfig;
import it.pagopa.pn.campaign.config.PnCampaignConfigs;
import it.pagopa.pn.campaign.middleware.dao.campaign.CampaignWorkflowTemplateDaoDynamo;
import it.pagopa.pn.campaign.middleware.dao.campaign.entities.CampaignChannel;
import it.pagopa.pn.campaign.middleware.dao.campaign.entities.CampaignWorkflowTemplateEntity;
import it.pagopa.pn.campaign.middleware.dao.campaign.entities.StepDesiredFeedback;
import it.pagopa.pn.campaign.middleware.dao.campaign.entities.WorkflowDesiredFeedback;
import it.pagopa.pn.campaign.middleware.dao.campaign.entities.WorkflowStepEntity;
import it.pagopa.pn.commons.utils.qr.models.RecipientTypeInt;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbAsyncTable;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedAsyncClient;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;

import java.time.Duration;
import java.util.List;
import java.util.Set;

@Import({LocalStackTestConfig.class, MockAWSObjectsTestConfig.class})
@TestPropertySource(properties = {
        "pn.campaign.campaignDAO.campaignWorkflowTemplatesTableName=pn-CampaignWorkflowTemplates"
})
public class CampaignWorkflowTemplateDaoDynamoIT extends AbstractTestConfiguration {

    private static final Duration TIMEOUT = Duration.ofMillis(60000);
    private static final String WORKFLOW_ID = "workflow-template-it-1";

    @Autowired
    private CampaignWorkflowTemplateDaoDynamo campaignWorkflowTemplateDao;

    @Autowired
    private DynamoDbEnhancedAsyncClient dynamoDbEnhancedAsyncClient;

    @Autowired
    private PnCampaignConfigs config;

    private DynamoDbAsyncTable<CampaignWorkflowTemplateEntity> testTable;

    @BeforeEach
    void setup() {
        testTable = dynamoDbEnhancedAsyncClient.table(
                config.getCampaignDAO().getCampaignWorkflowTemplatesTableName(),
                TableSchema.fromBean(CampaignWorkflowTemplateEntity.class));
    }

    @Test
    void getByWorkflowIdReturnsTemplate() {
        CampaignWorkflowTemplateEntity template = newTemplate(WORKFLOW_ID);
        cleanAndInsert(template);

        try {
            CampaignWorkflowTemplateEntity result =
                    campaignWorkflowTemplateDao.getByWorkflowId(WORKFLOW_ID).block(TIMEOUT);

            Assertions.assertNotNull(result);
            Assertions.assertEquals(template, result);
        } finally {
            cleanup(template);
        }
    }

    @Test
    void getByWorkflowIdReturnsEmptyWhenTemplateDoesNotExist() {
        CampaignWorkflowTemplateEntity template = newTemplate(WORKFLOW_ID);
        cleanAndInsert(template);

        try {
            CampaignWorkflowTemplateEntity result =
                    campaignWorkflowTemplateDao.getByWorkflowId("missing-workflow").block(TIMEOUT);

            Assertions.assertNull(result);
        } finally {
            cleanup(template);
        }
    }

    private CampaignWorkflowTemplateEntity newTemplate(String workflowId) {
        WorkflowStepEntity step = WorkflowStepEntity.builder()
                .channel(CampaignChannel.IO)
                .recipientType(Set.of(RecipientTypeInt.PF))
                .timeout(Duration.ofHours(48))
                .desiredFeedback(Set.of(StepDesiredFeedback.READ))
                .sensitiveContent(false)
                .build();

        return CampaignWorkflowTemplateEntity.builder()
                .workflowId(workflowId)
                .workflowDesiredFeedback(Set.of(WorkflowDesiredFeedback.VIEWED, WorkflowDesiredFeedback.PAID))
                .steps(List.of(step))
                .build();
    }

    private void cleanAndInsert(CampaignWorkflowTemplateEntity... templates) {
        cleanup(templates);
        for (CampaignWorkflowTemplateEntity template : templates) {
            testTable.putItem(template).join();
        }
    }

    private void cleanup(CampaignWorkflowTemplateEntity... templates) {
        for (CampaignWorkflowTemplateEntity template : templates) {
            Key key = Key.builder().partitionValue(template.getWorkflowId()).build();
            testTable.deleteItem(key).join();
        }
    }
}
