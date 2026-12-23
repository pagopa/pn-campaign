package it.pagopa.pn.campaign.middleware.dao.campaign.entities;

import lombok.*;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;

import java.util.List;
import java.util.Set;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
@DynamoDbBean
public class WorkflowEntity {
    @Getter(onMethod=@__({@DynamoDbAttribute("workflowId")}))
    private String workflowId;

    @Getter(onMethod=@__({@DynamoDbAttribute("desiredFeedback")}))
    private Set<WorkflowDesiredFeedback> desiredFeedback;

    @Getter(onMethod=@__({@DynamoDbAttribute("steps")}))
    private List<WorkflowStepEntity> steps;
}
