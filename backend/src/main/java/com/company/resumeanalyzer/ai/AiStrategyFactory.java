package com.company.resumeanalyzer.ai;

import com.company.resumeanalyzer.exception.BadRequestException;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Component
public class AiStrategyFactory {
    private final Map<AiProvider, AiProviderStrategy> strategies;
    public AiStrategyFactory(List<AiProviderStrategy> strategies) {
        this.strategies = new EnumMap<>(AiProvider.class);
        strategies.forEach(strategy -> this.strategies.put(strategy.provider(), strategy));
    }
    public AiProviderStrategy resolve(AiProvider provider) {
        AiProviderStrategy strategy = strategies.get(provider);
        if (strategy == null) throw new BadRequestException("AI provider not configured:" + provider);
        return strategy;
    }
}
