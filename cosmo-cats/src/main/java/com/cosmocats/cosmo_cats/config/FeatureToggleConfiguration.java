package com.cosmocats.cosmo_cats.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class FeatureToggleConfiguration {

    // Spring заповнює мапу флагами feature.<назва>.enabled з application.properties:
    // ключ - назва функції (cosmoCats), значення - чи вона увімкнена
    @Bean
    @ConfigurationProperties(prefix = "feature")
    public Map<String, Toggle> featureToggles() {
        return new HashMap<>();
    }

    public static class Toggle {
        private boolean enabled;

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }
    }
}
