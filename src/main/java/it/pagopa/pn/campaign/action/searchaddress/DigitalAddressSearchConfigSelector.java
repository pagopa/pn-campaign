package it.pagopa.pn.campaign.action.searchaddress;

import it.pagopa.pn.campaign.exception.SearchDigitalDomicileConfigUnavailableException;
import lombok.AllArgsConstructor;

import java.time.Clock;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@AllArgsConstructor
public class DigitalAddressSearchConfigSelector {

    private final SearchDigitalDomicileConfigProvider configProvider;
    private final Clock clock;

    public SearchDigitalDomicileConfig selectActiveConfig() {
        return selectConfigAt(Instant.now(clock));
    }

    /**
     * Selects the configuration effective at the given instant: among configurations whose
     * {@code validFrom} is not after that instant, returns the one with the latest
     * {@code validFrom}.
     *
     * @param referenceInstant instant at which to select the configuration; must not be {@code null}
     * @return the effective configuration
     * @throws NullPointerException if {@code referenceInstant} is {@code null}
     * @throws IllegalStateException if no configuration is available or valid at that instant
     */
    protected SearchDigitalDomicileConfig selectConfigAt(Instant referenceInstant) {
        Objects.requireNonNull(referenceInstant, "referenceInstant must not be null");

        List<SearchDigitalDomicileConfig> configs = configProvider.getSearchDigitalDomicileConfigs();
        if (configs == null || configs.isEmpty()) {
            throw new SearchDigitalDomicileConfigUnavailableException("No digital address search configurations available");
        }

        return configs.stream()
                .filter(Objects::nonNull)
                .filter(config -> config.getValidFrom() != null)
                .filter(config -> !config.getValidFrom().isAfter(referenceInstant))
                .max(Comparator.comparing(SearchDigitalDomicileConfig::getValidFrom))
                .orElseThrow(() -> new SearchDigitalDomicileConfigUnavailableException("No digital address search configuration valid at " + referenceInstant));
    }
}
