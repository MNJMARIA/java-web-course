package com.cosmocats.cosmo_cats.aop;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

// Позначає метод, який працює тільки коли увімкнений флаг feature.<name>.enabled
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface FeatureToggle {

    // назва флага без префікса і суфікса, наприклад "cosmoCats"
    String value();
}
