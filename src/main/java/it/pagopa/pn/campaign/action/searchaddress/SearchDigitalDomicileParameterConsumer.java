package it.pagopa.pn.campaign.action.searchaddress;

import it.pagopa.pn.campaign.exception.SearchDigitalDomicileConfigNotFoundException;
import it.pagopa.pn.commons.abstractions.ParameterConsumer;
import lombok.AllArgsConstructor;
import lombok.CustomLog;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@AllArgsConstructor
@CustomLog
public class SearchDigitalDomicileParameterConsumer
        implements SearchDigitalDomicileConfigProvider {

    private static final String PARAMETER_NAME =
            "/config/campaign/search-digital-domicile";

    private final ParameterConsumer parameterConsumer;

    @Override
    public List<SearchDigitalDomicileConfig> getSearchDigitalDomicileConfigs() {
        log.debug("Reading parameter {}", PARAMETER_NAME);

        Optional<SearchDigitalDomicileConfig[]> parameter = parameterConsumer.getParameterValue(
                PARAMETER_NAME,
                SearchDigitalDomicileConfig[].class);

        SearchDigitalDomicileConfig[] configs = parameter.orElseThrow(() ->
                new SearchDigitalDomicileConfigNotFoundException(
                        "Parameter " + PARAMETER_NAME + " not found on parameter store"));

        return Arrays.asList(configs);
    }
}
