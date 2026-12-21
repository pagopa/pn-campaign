package it.pagopa.pn.campaign.middleware.dao.campaign.entities;

import it.pagopa.pn.campaign.middleware.dao.campaign.converter.DurationAsStringAttributeConverter;
import it.pagopa.pn.commons.utils.qr.models.RecipientTypeInt;
import lombok.*;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbConvertedBy;

import java.time.Duration;
import java.util.Set;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
@DynamoDbBean
public class WorkflowStepEntity {
    @Getter(onMethod=@__({@DynamoDbAttribute("channel")}))
    private CampaignChannel channel;

    @Getter(onMethod=@__({@DynamoDbAttribute("recipientType")}))
    private Set<RecipientTypeInt> recipientType;

    @Getter(onMethod=@__({@DynamoDbAttribute("timeout"), @DynamoDbConvertedBy(DurationAsStringAttributeConverter.class)}))
    private Duration timeout;

    @Getter(onMethod=@__({@DynamoDbAttribute("desiredFeedback")}))
    private Set<StepDesiredFeedback> desiredFeedback;

    @Getter(onMethod=@__({@DynamoDbAttribute("sensitiveContent")}))
    private Boolean sensitiveContent;
}