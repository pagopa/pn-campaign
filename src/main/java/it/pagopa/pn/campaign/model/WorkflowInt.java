package it.pagopa.pn.campaign.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Set;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class WorkflowInt {
    private String workflowId;
    private Set<WorkflowDesiredFeedbackType> desiredFeedback;
    private List<WorkflowStepInt> steps;
}
