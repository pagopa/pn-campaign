package it.pagopa.pn.campaign.model;

import it.pagopa.pn.campaign.middleware.dao.campaign.entities.WorkflowDesiredFeedback;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;

import java.util.List;
import java.util.Set;


@DynamoDbBean
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class CampaignWorkflowTemplateInt {

    private String workflowId;
    private Set<WorkflowDesiredFeedback> workflowDesiredFeedback;
    private List<WorkflowStepDto> steps;

}

