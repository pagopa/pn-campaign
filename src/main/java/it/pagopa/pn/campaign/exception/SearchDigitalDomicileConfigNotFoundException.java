package it.pagopa.pn.campaign.exception;

import static it.pagopa.pn.campaign.exception.PnCampaignExceptionCodes.ERROR_CODE_CAMPAIGN_SEARCHDIGITALDOMICILECONFIG_NOTFOUND;

public class SearchDigitalDomicileConfigNotFoundException extends PnNotFoundException {

    public SearchDigitalDomicileConfigNotFoundException(String description) {
        super("Parameter not found on parameter store", description, ERROR_CODE_CAMPAIGN_SEARCHDIGITALDOMICILECONFIG_NOTFOUND);
    }
}
