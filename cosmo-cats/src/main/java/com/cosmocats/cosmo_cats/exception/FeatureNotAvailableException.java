package com.cosmocats.cosmo_cats.exception;

public class FeatureNotAvailableException extends RuntimeException {

    public FeatureNotAvailableException(String featureName) {
        super("Feature '" + featureName + "' is not available.");
    }
}
