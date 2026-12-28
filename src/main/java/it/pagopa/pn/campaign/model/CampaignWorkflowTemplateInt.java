package it.pagopa.pn.campaign.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Set;

@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Data
public class CampaignWorkflowTemplateInt {

    private String workflowId;
    private Set<WorkflowDesiredFeedbackType> workflowDesiredFeedback;
    private List<WorkflowStepInt> steps;

}
