package com.sb.cm.ufs.cash.util.multithreading;

import com.sb.cm.ufs.cash.util.multithreading.dto.TaskResult;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;

/**
 * Обработчик заданий в параллели
 */
public interface TaskHandler {
    /**
     * Выполнение заданий {@code tasks}.
     *
     * @param nThreads         количество потоков
     * @param exitOnFirstError прерывать выполнение, если получена ошибка
     * @param delay            время задержки на исполнение сервиса
     * @param maxRetries       максимальное количество попыток выполнения задания
     * @param retriesDelay     время задержки между попытками выполнения задания
     * @param tasks            массив заданий
     * @return список результатов выполнения заданий
     * @throws ExecutionException полученная ошибка в случае установленного {@code exitOnFirstError}.
     *                            Исходное исключение получать методом {@link ExecutionException#getCause()}
     */
    List<TaskResult> call(int nThreads, boolean exitOnFirstError, Long delay, int maxRetries, Long retriesDelay, Callable... tasks) throws ExecutionException;

    /**
     * Гарантированное выполнение всех заданий из списка {@code tasks}.
     *
     * @param nThreads количество потоков
     * @param delay    время задержки на исполнение сервиса
     * @param maxRetries       максимальное количество попыток выполнения задания
     * @param retriesDelay     время задержки между попытками выполнения задания
     * @param tasks    массив заданий
     * @return список результатов выполнения заданий
     */
    List<TaskResult> call(int nThreads, Long delay, int maxRetries, Long retriesDelay, Callable... tasks);

    /**
     * Выполнение заданий {@code tasks}.
     *
     * @param nThreads         количество потоков
     * @param delay            время задержки на исполнение сервиса
     * @param exitOnFirstError прерывать выполнение, если получена ошибка
     * @param maxRetries       максимальное количество попыток выполнения задания
     * @param retriesDelay     время задержки между попытками выполнения задания
     * @param tasks            массив заданий
     * @return список результатов выполнения заданий
     * @throws ExecutionException полученная ошибка в случае установленного {@code exitOnFirstError}.
     *                            Исходное исключение получать методом {@link ExecutionException#getCause()}
     */
    List<TaskResult> call(int nThreads, Long delay, boolean exitOnFirstError, int maxRetries, Long retriesDelay, List<Callable> tasks) throws ExecutionException;

    /**
     * Гарантированное выполнение всех заданий из списка {@code tasks}.
     *
     * @param nThreads количество потоков
     * @param delay    время задержки на исполнение сервиса
     * @param maxRetries       максимальное количество попыток выполнения задания
     * @param retriesDelay     время задержки между попытками выполнения задания
     * @param tasks    массив заданий
     * @return список результатов выполнения заданий
     */
    List<TaskResult> call(int nThreads, Long delay, int maxRetries, Long retriesDelay, List<Callable> tasks);

    /**
     * Гарантированное выполнение всех заданий из списка, отпускает поток выполнения {@code tasks}.
     *
     * @param nThreads количество потоков
     * @param delay    время задержки на исполнение сервиса
     * @param tasks    массив заданий
     */
    void runAsync(int nThreads, Long delay, Runnable... tasks);

    /**
     * Гарантированное выполнение всех заданий из списка, отпускает поток выполнения {@code tasks}.
     *
     * @param nThreads количество потоков
     * @param delay    время задержки на исполнение сервиса
     * @param tasks    массив заданий
     */
    void runAsync(int nThreads, Long delay, List<Runnable> tasks);
}

