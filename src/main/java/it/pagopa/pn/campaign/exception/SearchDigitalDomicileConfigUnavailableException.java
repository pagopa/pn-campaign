package it.pagopa.pn.campaign.exception;

import it.pagopa.pn.commons.exceptions.PnRuntimeException;
import org.springframework.http.HttpStatus;

import static it.pagopa.pn.campaign.exception.PnCampaignExceptionCodes.ERROR_CODE_CAMPAIGN_SEARCHDIGITALDOMICILECONFIG_UNAVAILABLE;

public class SearchDigitalDomicileConfigUnavailableException extends PnRuntimeException {

    public SearchDigitalDomicileConfigUnavailableException(String description) {
        super("Digital domicile search configuration unavailable", description, HttpStatus.SERVICE_UNAVAILABLE.value(),
                ERROR_CODE_CAMPAIGN_SEARCHDIGITALDOMICILECONFIG_UNAVAILABLE,
                null,
                null);
    }
}
