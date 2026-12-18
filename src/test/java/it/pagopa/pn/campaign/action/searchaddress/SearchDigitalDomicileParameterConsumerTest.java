package it.pagopa.pn.campaign.action.searchaddress;

import it.pagopa.pn.campaign.exception.SearchDigitalDomicileConfigNotFoundException;
import it.pagopa.pn.commons.abstractions.ParameterConsumer;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SearchDigitalDomicileParameterConsumerTest {

    private static final String PARAMETER_NAME = "/config/campaign/search-digital-domicile";

    private final ParameterConsumer parameterConsumer = Mockito.mock(ParameterConsumer.class);
    private final SearchDigitalDomicileParameterConsumer consumer =
            new SearchDigitalDomicileParameterConsumer(parameterConsumer);

    @Test
    void returnsConfigsReadFromParameterStore() {
        SearchDigitalDomicileConfig first = new SearchDigitalDomicileConfig();
        SearchDigitalDomicileConfig second = new SearchDigitalDomicileConfig();
        Mockito.when(parameterConsumer.getParameterValue(PARAMETER_NAME, SearchDigitalDomicileConfig[].class))
                .thenReturn(Optional.of(new SearchDigitalDomicileConfig[]{first, second}));

        List<SearchDigitalDomicileConfig> result = consumer.getSearchDigitalDomicileConfigs();

        assertEquals(List.of(first, second), result);
    }

    @Test
    void throwsWhenParameterNotFound() {
        Mockito.when(parameterConsumer.getParameterValue(PARAMETER_NAME, SearchDigitalDomicileConfig[].class))
                .thenReturn(Optional.empty());

        assertThrows(SearchDigitalDomicileConfigNotFoundException.class,
                consumer::getSearchDigitalDomicileConfigs);
    }
}
