package it.pagopa.pn.campaign.model;

import lombok.*;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
@DynamoDbBean
public class IoIonfoInt {

    @Getter(onMethod=@__({@DynamoDbAttribute("serviceId")}))
    private String serviceId;

    @Getter(onMethod_ = {@DynamoDbAttribute("serviceName")})
    private String serviceName;
}
