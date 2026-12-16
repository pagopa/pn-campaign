package it.pagopa.pn.campaign.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class WorkFlowDto {
    private String workflowId;
    private Boolean stopOnViewed;
    private Boolean stopOnPaid;
    private List<WorkFlowStepDto> steps;
}
