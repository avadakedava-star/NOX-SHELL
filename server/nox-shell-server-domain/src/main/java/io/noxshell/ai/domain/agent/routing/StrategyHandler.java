package io.noxshell.ai.domain.agent.routing;

@FunctionalInterface
public interface StrategyHandler<T, C, R> {
    R apply(T request, C context) throws Exception;
}
