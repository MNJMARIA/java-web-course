package com.cosmocats.cosmo_cats.service;

import com.cosmocats.cosmo_cats.aop.FeatureToggle;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CosmoCatService {

    // Працює тільки коли feature.cosmoCats.enabled=true
    @FeatureToggle("cosmoCats")
    public List<String> getCosmoCats() {
        return List.of("Luna", "Orion", "Nebula");
    }
}
