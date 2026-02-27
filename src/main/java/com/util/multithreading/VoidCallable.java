package com.sb.cm.ufs.cash.util.multithreading;
import java.util.concurrent.Callable;

@FunctionalInterface
public interface VoidCallable extends Callable<Void> {

    @Override
    default Void call() throws Exception {
        callVoid();
        return null;
    }

    void callVoid() throws Exception;

}