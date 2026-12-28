package it.pagopa.pn.campaign.middleware.dao.campaign.entities;

import lombok.*;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSortKey;

import java.time.Instant;
import java.util.List;
import java.util.Set;


@DynamoDbBean
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class CampaignWorkflowTemplateEntity {
    public static final String COL_WORKFLOW_ID = "workflowId";

    @Getter(onMethod=@__({@DynamoDbPartitionKey, @DynamoDbAttribute("workflowId")}))
    private String workflowId;

    @Getter(onMethod=@__({@DynamoDbAttribute("workflowDesiredFeedback")}))
    private Set<WorkflowDesiredFeedback> workflowDesiredFeedback;

    @Getter(onMethod=@__({@DynamoDbAttribute("steps")}))
    private List<WorkflowStepEntity> steps;

}

