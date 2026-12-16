package it.pagopa.pn.campaign.middleware.dao.campaign.entities;

import lombok.*;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;

import java.util.List;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
@DynamoDbBean
public class WorkflowEntity {
    @Getter(onMethod=@__({@DynamoDbAttribute("workflowId")}))
    private String workflowId;

    @Getter(onMethod=@__({@DynamoDbAttribute("stopOnViewed")}))
    private Boolean stopOnViewed;

    @Getter(onMethod=@__({@DynamoDbAttribute("stopOnPaid")}))
    private Boolean stopOnPaid;

    @Getter(onMethod=@__({@DynamoDbAttribute("steps")}))
    private List<WorkflowStepEntity> steps;
}
