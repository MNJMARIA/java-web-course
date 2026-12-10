package com.cosmocats.cosmo_cats.service;

import com.cosmocats.cosmo_cats.config.FeatureToggleConfiguration.Toggle;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class FeatureToggleServiceTest {

    @Test
    void shouldReturnTrueForEnabledFeature() {
        FeatureToggleService service = new FeatureToggleService(Map.of("cosmoCats", toggle(true)));

        assertThat(service.isEnabled("cosmoCats")).isTrue();
    }

    @Test
    void shouldReturnFalseForDisabledFeature() {
        FeatureToggleService service = new FeatureToggleService(Map.of("kittyProducts", toggle(false)));

        assertThat(service.isEnabled("kittyProducts")).isFalse();
    }

    @Test
    void shouldReturnFalseForUnknownFeature() {
        FeatureToggleService service = new FeatureToggleService(Map.of());

        assertThat(service.isEnabled("unknown")).isFalse();
    }

    private static Toggle toggle(boolean enabled) {
        Toggle toggle = new Toggle();
        toggle.setEnabled(enabled);
        return toggle;
    }
}
