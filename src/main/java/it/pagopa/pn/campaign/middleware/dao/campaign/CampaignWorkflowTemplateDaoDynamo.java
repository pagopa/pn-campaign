package it.pagopa.pn.campaign.middleware.dao.campaign;

import it.pagopa.pn.campaign.config.PnCampaignConfigs;
import it.pagopa.pn.campaign.middleware.dao.campaign.entities.CampaignWorkflowTemplateEntity;
import it.pagopa.pn.campaign.middleware.dao.campaign.mapper.CampaignWorkflowTemplateMapper;
import it.pagopa.pn.campaign.model.CampaignWorkflowTemplateInt;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbAsyncTable;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedAsyncClient;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;

@Repository
@lombok.CustomLog
public class CampaignWorkflowTemplateDaoDynamo implements CampaignWorkflowTemplateDao {

    private final DynamoDbAsyncTable<CampaignWorkflowTemplateEntity> campaignTable;

    public CampaignWorkflowTemplateDaoDynamo(DynamoDbEnhancedAsyncClient dynamoDbEnhancedAsyncClient,
                                             PnCampaignConfigs config) {
        this.campaignTable = dynamoDbEnhancedAsyncClient.table(
                config.getCampaignDAO().getCampaignWorkflowTemplatesTableName(),
                TableSchema.fromBean(CampaignWorkflowTemplateEntity.class));
    }

    @Override
    public CampaignWorkflowTemplateInt getByWorkflowId(String workflowId) {
        log.debug("getByWorkflowId {}", workflowId);

        Key key = Key.builder()
                .partitionValue(workflowId)
                .build();
        return CampaignWorkflowTemplateMapper.toDto(campaignTable.getItem(key).join());
    }
}