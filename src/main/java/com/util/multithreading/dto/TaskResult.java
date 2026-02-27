package com.sb.cm.ufs.cash.util.multithreading.dto;

import java.util.concurrent.Callable;

/**
 * Результат выполнения задания
 */
public class TaskResult<V> {

    /**
     * Исходное задание для выполения
     */
    private final Callable<V> request;

    /**
     * Результат выполнения
     */
    private V response;

    /**
     * Возникшая ошибка, если выполнение закончилось исключительной ситуацией
     */
    private Throwable error;

    public TaskResult(Callable<V> request) {
        this.request = request;
    }

    public Callable<V> getRequest() {
        return request;
    }

    public V getResponse() {
        return response;
    }

    public void setResponse(V response) {
        this.response = response;
    }

    public Throwable getError() {
        return error;
    }

    public void setError(Throwable error) {
        this.error = error;
    }

    /**
     * Выполенение задания закончилось исключительной ситуацией
     */
    public boolean isCompletedWithError(){
        return error != null;
    }

    @Override
    public String toString() {
        return "TaskResult{" +
                "request=" + request +
                ", response=" + response +
                ", error=" + error +
                '}';
    }
}

