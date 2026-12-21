package it.pagopa.pn.campaign.model;

import it.pagopa.pn.commons.utils.qr.models.RecipientTypeInt;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Duration;
import java.util.Set;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class WorkFlowStepDto {
    private ChannelType channel;
    private Set<RecipientTypeInt> recipientType;
    private Duration timeout;
    private Set<StepDesiredFeedbackType> desiredFeedback;
    private Boolean sensitiveContent;
}
