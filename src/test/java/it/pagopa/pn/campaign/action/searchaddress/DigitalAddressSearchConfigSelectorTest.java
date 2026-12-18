package it.pagopa.pn.campaign.action.searchaddress;

import it.pagopa.pn.campaign.exception.SearchDigitalDomicileConfigUnavailableException;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DigitalAddressSearchConfigSelectorTest {

    private static final Instant NOW = Instant.parse("2026-12-18T10:00:00Z");

    private final SearchDigitalDomicileConfig oldConfig = config("1970-01-01T00:00:00Z");
    private final SearchDigitalDomicileConfig currentConfig = config("2026-10-01T00:00:00Z");
    private final SearchDigitalDomicileConfig futureConfig = config("2027-01-01T00:00:00Z");

    @Test
    void selectsLatestConfigNotAfterReferenceInstant() {
        DigitalAddressSearchConfigSelector selector = selector(List.of(futureConfig, oldConfig, currentConfig));

        assertSame(currentConfig, selector.selectConfigAt(NOW));
    }

    @Test
    void selectsConfigWhenValidFromEqualsReferenceInstant() {
        DigitalAddressSearchConfigSelector selector = selector(List.of(oldConfig, currentConfig));

        assertSame(currentConfig, selector.selectConfigAt(currentConfig.getValidFrom()));
    }

    @Test
    void selectActiveConfigUsesClock() {
        DigitalAddressSearchConfigSelector selector = selector(List.of(oldConfig, currentConfig, futureConfig));

        assertSame(currentConfig, selector.selectActiveConfig());
    }

    @Test
    void ignoresNullConfigsAndNullValidFrom() {
        SearchDigitalDomicileConfig withoutValidFrom = new SearchDigitalDomicileConfig();
        DigitalAddressSearchConfigSelector selector =
                selector(Arrays.asList(null, withoutValidFrom, oldConfig));

        assertSame(oldConfig, selector.selectConfigAt(NOW));
    }

    @Test
    void throwsWhenNoConfigAvailable() {
        assertThrows(SearchDigitalDomicileConfigUnavailableException.class,
                () -> selector(Collections.emptyList()).selectConfigAt(NOW));
        assertThrows(SearchDigitalDomicileConfigUnavailableException.class,
                () -> selector(null).selectConfigAt(NOW));
    }

    @Test
    void throwsWhenNoConfigValidAtReferenceInstant() {
        DigitalAddressSearchConfigSelector selector = selector(List.of(futureConfig));

        assertThrows(SearchDigitalDomicileConfigUnavailableException.class,
                () -> selector.selectConfigAt(NOW));
    }

    @Test
    void throwsWhenReferenceInstantIsNull() {
        DigitalAddressSearchConfigSelector selector = selector(List.of(oldConfig));

        assertThrows(NullPointerException.class, () -> selector.selectConfigAt(null));
    }

    private DigitalAddressSearchConfigSelector selector(List<SearchDigitalDomicileConfig> configs) {
        return new DigitalAddressSearchConfigSelector(() -> configs, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    private static SearchDigitalDomicileConfig config(String validFrom) {
        SearchDigitalDomicileConfig config = new SearchDigitalDomicileConfig();
        config.setValidFrom(Instant.parse(validFrom));
        return config;
    }
}
