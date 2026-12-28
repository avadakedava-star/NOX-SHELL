package io.noxshell.ai.domain.agent.routing;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;

public abstract class AbstractMultiThreadStrategyRouter<T, C, R> implements StrategyHandler<T, C, R> {
    protected StrategyHandler<T, C, R> defaultStrategyHandler = (request, context) -> null;

    @Override
    public R apply(T request, C context) throws Exception {
        multiThread(request, context);
        return doApply(request, context);
    }

    public R router(T request, C context) throws Exception {
        StrategyHandler<T, C, R> next = get(request, context);
        return (next == null ? defaultStrategyHandler : next).apply(request, context);
    }

    public abstract StrategyHandler<T, C, R> get(T request, C context) throws Exception;

    protected abstract void multiThread(T request, C context)
            throws ExecutionException, InterruptedException, TimeoutException;

    protected abstract R doApply(T request, C context) throws Exception;
}
