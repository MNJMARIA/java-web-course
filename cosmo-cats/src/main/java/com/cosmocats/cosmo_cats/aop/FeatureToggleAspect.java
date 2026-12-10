package com.cosmocats.cosmo_cats.aop;

import com.cosmocats.cosmo_cats.exception.FeatureNotAvailableException;
import com.cosmocats.cosmo_cats.service.FeatureToggleService;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class FeatureToggleAspect {

    private final FeatureToggleService featureToggleService;

    public FeatureToggleAspect(FeatureToggleService featureToggleService) {
        this.featureToggleService = featureToggleService;
    }

    // Перед кожним методом з @FeatureToggle перевіряємо флаг: увімкнений - виконуємо метод, вимкнений - виняток
    @Around("@annotation(featureToggle)")
    public Object checkFeature(ProceedingJoinPoint joinPoint, FeatureToggle featureToggle) throws Throwable {
        if (!featureToggleService.isEnabled(featureToggle.value())) {
            throw new FeatureNotAvailableException(featureToggle.value());
        }
        return joinPoint.proceed();
    }
}
