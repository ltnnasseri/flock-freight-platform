package com.flockfreight.platform.service.pooling;

import com.flockfreight.platform.domain.enums.PoolingStrategy;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Factory that selects the appropriate PoolingAlgorithm implementation.
 *
 * Design Pattern: Factory + Spring's dependency injection
 * - Spring injects all PoolingAlgorithm implementations via constructor.
 * - The factory maps each strategy enum to its implementation,
 *   allowing callers to obtain the correct algorithm without knowing
 *   the concrete class — open/closed principle satisfied.
 */
@Component
public class PoolingAlgorithmFactory {

    private final Map<PoolingStrategy, PoolingAlgorithm> algorithms;

    public PoolingAlgorithmFactory(List<PoolingAlgorithm> algorithmList) {
        this.algorithms = algorithmList.stream()
                .collect(Collectors.toMap(PoolingAlgorithm::getStrategy, Function.identity()));
    }

    public PoolingAlgorithm getAlgorithm(PoolingStrategy strategy) {
        PoolingAlgorithm algorithm = algorithms.get(strategy);
        if (algorithm == null) {
            throw new IllegalArgumentException("No pooling algorithm registered for strategy: " + strategy);
        }
        return algorithm;
    }
}
