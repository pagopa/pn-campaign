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
<<<<<<<< HEAD:src/main/java/it/pagopa/pn/campaign/model/WorkflowDto.java
public class WorkflowDto {
    private String workflowId;
    private Set<WorkflowDesiredFeedbackType> desiredFeedback;
    private List<WorkflowStepDto> steps;
========
public class WorkflowInt {
    private String workflowId;
    private Set<WorkflowDesiredFeedbackType> desiredFeedback;
    private List<WorkflowStepInt> steps;
>>>>>>>> origin/feature/PN-22589:src/main/java/it/pagopa/pn/campaign/model/WorkflowInt.java
}
