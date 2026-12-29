package it.pagopa.pn.campaign.middleware.dao.campaign.dao;

import it.pagopa.pn.campaign.config.PnCampaignConfigs;
import it.pagopa.pn.campaign.middleware.dao.campaign.CampaignDaoDynamo;
import it.pagopa.pn.campaign.middleware.dao.campaign.entities.CampaignEntity;
import it.pagopa.pn.campaign.middleware.dao.campaign.entities.CampaignStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.model.UpdateItemEnhancedRequest;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.DynamoDbException;
import software.amazon.awssdk.services.dynamodb.model.ProvisionedThroughputExceededException;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CampaignDaoDynamoTest {

    @Mock
    private DynamoDbEnhancedClient enhancedClient;

    @Mock
    private DynamoDbTable<CampaignEntity> campaignTable;

    @Captor
    private ArgumentCaptor<UpdateItemEnhancedRequest<CampaignEntity>> updateRequest;

    private CampaignDaoDynamo campaignDao;

    @BeforeEach
    void setUp() {
        PnCampaignConfigs.Dao daoConfig = new PnCampaignConfigs.Dao();
        daoConfig.setCampaignsTableName("pn-Campaigns");
        PnCampaignConfigs config = new PnCampaignConfigs();
        config.setCampaignDAO(daoConfig);
        when(enhancedClient.<CampaignEntity>table(eq(daoConfig.getCampaignsTableName()), any()))
                .thenReturn(campaignTable);
        campaignDao = new CampaignDaoDynamo(enhancedClient, config);
    }

    @Test
    void partialUpdateCampaignUsesExpectedStatusAndIgnoresNullFields() {
        CampaignEntity patch = campaignUpdate();
        patch.setStatus(CampaignStatus.IN_PROGRESS);
        CampaignEntity updated = campaignUpdate();
        updated.setStatus(CampaignStatus.IN_PROGRESS);
        updated.setDescriptionScope("Existing description");
        when(campaignTable.updateItem(ArgumentMatchers.<UpdateItemEnhancedRequest<CampaignEntity>>any()))
                .thenReturn(updated);

        assertSame(updated, campaignDao.partialUpdateCampaign(patch, CampaignStatus.DRAFT));

        verify(campaignTable).updateItem(updateRequest.capture());
        var request = updateRequest.getValue();
        assertEquals(patch, request.item());
        assertTrue(request.ignoreNulls());
        var condition = request.conditionExpression();
        assertEquals("attribute_exists(campaignId) AND #status = :currentStatus", condition.expression());
        assertEquals(Map.of("#status", "status"), condition.expressionNames());
        assertEquals(Map.of(":currentStatus", AttributeValue.builder().s("DRAFT").build()),
                condition.expressionValues());
    }

    @Test
    void updateCampaignRequiresStoredDraftStatusRegardlessOfRequestedStatus() {
        CampaignEntity campaign = campaignUpdate();
        campaign.setStatus(CampaignStatus.IN_PROGRESS);

        campaignDao.updateCampaign(campaign);

        verify(campaignTable).updateItem(updateRequest.capture());
        assertEquals(AttributeValue.builder().s("DRAFT").build(),
                updateRequest.getValue().conditionExpression().expressionValues().get(":currentStatus"));
    }

    @Test
    void updateCampaignPropagatesDynamoDbFailure() {
        DynamoDbException failure = ProvisionedThroughputExceededException.builder()
                .message("Update failed")
                .build();
        when(campaignTable.updateItem(ArgumentMatchers.<UpdateItemEnhancedRequest<CampaignEntity>>any()))
                .thenThrow(failure);

        assertSame(failure, assertThrows(DynamoDbException.class,
                () -> campaignDao.updateCampaign(campaignUpdate())));
    }

    private static CampaignEntity campaignUpdate() {
        return CampaignEntity.builder()
                .senderId("sender-1")
                .campaignId("campaign-1")
                .title("Updated title")
                .build();
    }
}
