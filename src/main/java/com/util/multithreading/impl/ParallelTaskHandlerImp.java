package com.sb.cm.ufs.cash.util.multithreading.impl;

import com.sb.cm.ufs.cash.util.multithreading.TaskHandler;
import com.sb.cm.ufs.cash.util.multithreading.dto.TaskResult;
import com.sb.cm.ufs.platform.logger.LoggerServices;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.springframework.stereotype.Component;
import ru.sbrf.ufs.platform.core.env.ThreadPoolWrapper;

import java.io.InterruptedIOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * Обработчик заданий в параллели
 */
@Component
@RequiredArgsConstructor
public class ParallelTaskHandlerImp implements TaskHandler {

    private final LoggerServices loggerServices;

    /**
     * Запускает Callable таски в параллельных потоках,
     * возвращает результат в виде списка TaskResult.
     * Если включен exitOnFirstError - выбросит CompletionException в случае первой же ошибки
     */
    private List<TaskResult> internalCallParallel(int nThreads, boolean exitOnFirstError, List<Callable> tasks, Long delay, int maxRetries, Long retriesDelay) {
        ExecutorService executorService = getExecutorService(nThreads, delay);
        if (retriesDelay == null || retriesDelay < 0) {
            retriesDelay = 0L;
        }
        if (maxRetries < 0) {
            maxRetries = 0;
        }
        int finalMaxRetries = maxRetries;
        long finalRetriesDelay = retriesDelay;
        // мапа с тасками и результатами их выполнения
        Map<CompletableFuture, TaskResult> tasksMap = tasks
                .stream()
                .collect(Collectors.toMap(
                        callable -> CompletableFuture.supplyAsync(getSupplier(callable, finalMaxRetries, finalRetriesDelay), executorService),
                        TaskResult::new,
                        (a, b) -> b,
                        LinkedHashMap::new
                ));

        executorService.shutdown();

        // композиция из всех тасок
        CompletableFuture<Void> allTasksCompletableFuture = CompletableFuture.allOf(
                tasksMap.keySet().toArray(new CompletableFuture[0])
        );

        if (exitOnFirstError) {
            // если включено throwOnFirstError, любая ошибка должна быть триггером к завершению allOfTasks
            tasksMap.keySet().forEach(task ->
                            task.exceptionally((tt) -> {
                                allTasksCompletableFuture.completeExceptionally((Throwable) tt);
                                return null;
                            })
                    );
        }

        allTasksCompletableFuture.handle((allOfTasksVoidResult, allOfTasksException) -> {
                    if (exitOnFirstError && allOfTasksException != null) {
                        throw new CompletionException(allOfTasksException.getCause());
                    }
                    tasksMap.forEach((task, taskResult) -> task
                            .whenComplete((response, exception) -> {
                                taskResult.setResponse(response);
                                taskResult.setError(((Exception) exception).getCause());
                            }));
                    return null;
                })
                .join();

        return new ArrayList(tasksMap.values());
    }


    @Override
    public final List<TaskResult> call(int nThreads, boolean exitOnFirstError, Long delay, int maxRetries, Long retriesDelay, Callable... tasks) throws ExecutionException {
        try {
            return internalCallParallel(nThreads, exitOnFirstError, Arrays.asList(tasks), delay, maxRetries, retriesDelay );
        } catch (CompletionException ex) {
            throw new ExecutionException(ex.getCause());
        }
    }

    @Override
    public final List<TaskResult> call(int nThreads, Long delay, int maxRetries, Long retriesDelay, Callable... tasks) {
        return internalCallParallel(nThreads, false, Arrays.asList(tasks), delay, maxRetries, retriesDelay );
    }

    @Override
    public List<TaskResult> call(int nThreads, Long delay, boolean exitOnFirstError, int maxRetries, Long retriesDelay, List<Callable> tasks) throws ExecutionException {
        try {
            return internalCallParallel(nThreads, exitOnFirstError, tasks, delay, maxRetries, retriesDelay);
        } catch (CompletionException ex) {
            throw new ExecutionException(ex.getCause());
        }
    }

    @Override
    public List<TaskResult> call(int nThreads, Long delay, int maxRetries, Long retriesDelay, List<Callable> tasks) {
        return internalCallParallel(nThreads, false, tasks, delay, maxRetries, retriesDelay);
    }


    /**
     * Запускает Runnable таски в параллельных потоках {@code runnables}.
     * В зависимости от флага async либо делает это асинхронно, либо Ждёт завершения выполнения.
     */
    private void internalRunParallelAsync(int nThreads, Long delay, List<Runnable> tasks) {
        ExecutorService executorService = getExecutorService(nThreads, delay);

        tasks.forEach(
                runnable -> CompletableFuture.runAsync(() -> {
                            try {
                                runnable.run();
                            } catch (Exception e) {
                                throw new CompletionException(e);
                            }
                        }, executorService)
                        .exceptionally(ex -> {
                            loggerServices.error(String.format("internalRunParallelAsync: не удалось вызвать сервис, %s \n", ex.getMessage()), ex);
                            return null;
                        })
        );

        executorService.shutdown();
    }

    @Override
    public final void runAsync(int nThreads, Long delay, Runnable... tasks) {
        internalRunParallelAsync(nThreads, delay, Arrays.asList(tasks));
    }

    @Override
    public void runAsync(int nThreads, Long delay, List<Runnable> tasks) {
        internalRunParallelAsync(nThreads, delay, tasks);
    }


    /*
     * Создаёт ExecutorService на нужное число потоков и оборачивает его в платформенный ThreadPoolWrapper -
     * только в этом случае внутри потоков не теряется контекст, который используют платформенные компоненты
     *
     * @param nThreads - число потоков
     * @param delay - задержка перед запуском
     */
    @Nullable
    private ExecutorService getExecutorService(int nThreads, Long delay) {
        ExecutorService executorService;
        if (delay != null && delay > 0) {
            executorService = (ExecutorService) CompletableFuture.delayedExecutor(delay, TimeUnit.MILLISECONDS);
        } else {
            executorService = Executors.newFixedThreadPool(
                    nThreads == 0 ? 10 : nThreads,
                    runnable -> {
                        Thread thread = new Thread(runnable);
                        thread.setName(String.format("%s:%s", Thread.currentThread().getName(), thread.getName()));
                        return thread;
                    });
        }

        ThreadPoolWrapper threadPoolWrapper = new ThreadPoolWrapper(executorService);
        ExecutorService wrappedExecutorService = threadPoolWrapper.getObject();

        return wrappedExecutorService;
    }

    private @NotNull Supplier<Object> getSupplier(Callable callable) {
        return getSupplier(callable, 0, 0L);
    }

    private @NotNull Supplier<Object> getSupplier(Callable callable, int maxRetries, long retriesDelay) {
        return retryFunction(new Supplier<Object>() {
            @Override
            public Object get() {
                try {
                    return callable.call();
                } catch (InterruptedException e) {
                    loggerServices.error(String.format("internalCallParallel: поток остановлен из-за ошибки сервиса, %s \n", e.getMessage()), e);
                    throw new CompletionException(e);
                } catch (Exception e) {
                    loggerServices.error(String.format("internalCallParallel: не удалось вызвать сервис, %s \n", e.getMessage()), e);
                    throw new CompletionException(e);
                }
            }
        }, maxRetries, retriesDelay);
    }

    private <T> Supplier<T> retryFunction(Supplier<T> supplier, int maxRetries, long retriesDelay) {
        return () -> {
            int retries = 0;
            int tries = 1;
            while (retries <= maxRetries) {
                try {
                    loggerServices.developInfoMod(String.format("Попытка вызвать сервис %s из %s", tries, maxRetries));
                    tries++;
                    if (retries > 1 && retriesDelay > 0) {
                        try {
                            loggerServices.developInfoMod(String.format("Ждем перед повторным вызовом %s ms ", retriesDelay));
                            Thread.sleep(retriesDelay);
                        } catch (final InterruptedException e) {
                            Thread.currentThread().interrupt();
                            throw new InterruptedIOException();
                        }
                    }
                    return supplier.get();
                } catch (Exception e) {
                    retries++;
                }
            }
            throw new IllegalStateException(String.format("Задача остановлена после %s попыток", maxRetries));
        };
    }
}
