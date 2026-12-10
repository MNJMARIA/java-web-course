package com.cosmocats.cosmo_cats.service;

import com.cosmocats.cosmo_cats.config.FeatureToggleConfiguration.Toggle;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class FeatureToggleService {

    private final Map<String, Toggle> featureToggles;

    public FeatureToggleService(@Qualifier("featureToggles") Map<String, Toggle> featureToggles) {
        this.featureToggles = featureToggles;
    }

    // Функції, якої немає в конфігурації, вважаємо вимкненою
    public boolean isEnabled(String featureName) {
        Toggle toggle = featureToggles.get(featureName);
        return toggle != null && toggle.isEnabled();
    }
}
