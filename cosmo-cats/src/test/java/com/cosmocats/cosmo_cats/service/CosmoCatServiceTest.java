package com.cosmocats.cosmo_cats.service;

import com.cosmocats.cosmo_cats.aop.FeatureToggleAspect;
import com.cosmocats.cosmo_cats.config.FeatureToggleConfiguration;
import com.cosmocats.cosmo_cats.exception.FeatureNotAvailableException;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

// Піднімаємо маленький Spring-контекст: аспект працює тільки через Spring-проксі, тому звичайний new не підходить
class CosmoCatServiceTest {

    @EnableAspectJAutoProxy
    @EnableConfigurationProperties
    @Import({FeatureToggleConfiguration.class, FeatureToggleService.class,
            FeatureToggleAspect.class, CosmoCatService.class})
    static class Config {
    }

    @Nested
    @SpringJUnitConfig(Config.class)
    @TestPropertySource(properties = "feature.cosmoCats.enabled=true")
    class WhenFeatureEnabled {

        @Autowired
        private CosmoCatService service;

        @Test
        void shouldReturnCosmoCats() {
            assertThat(service.getCosmoCats()).containsExactly("Luna", "Orion", "Nebula");
        }
    }

    @Nested
    @SpringJUnitConfig(Config.class)
    @TestPropertySource(properties = "feature.cosmoCats.enabled=false")
    class WhenFeatureDisabled {

        @Autowired
        private CosmoCatService service;

        @Test
        void shouldThrowFeatureNotAvailable() {
            assertThatThrownBy(() -> service.getCosmoCats())
                    .isInstanceOf(FeatureNotAvailableException.class)
                    .hasMessageContaining("cosmoCats");
        }
    }

    // у конфігурації немає флага зовсім -> функція вважається вимкненою
    @Nested
    @SpringJUnitConfig(Config.class)
    class WhenFeatureMissing {

        @Autowired
        private CosmoCatService service;

        @Test
        void shouldThrowFeatureNotAvailable() {
            assertThatThrownBy(() -> service.getCosmoCats())
                    .isInstanceOf(FeatureNotAvailableException.class);
        }
    }
}
