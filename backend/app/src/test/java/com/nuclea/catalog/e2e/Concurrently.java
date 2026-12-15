package com.nuclea.catalog.e2e;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.Supplier;

public final class Concurrently {
    private static final int TIMEOUT_SECONDS = 30;

    private Concurrently() {
    }

    public static List<Integer> statuses(Supplier<ApiResponse> call, int times) {
        ExecutorService executor = Executors.newFixedThreadPool(times);
        try {
            return run(executor, call, times).stream().map(ApiResponse::status).sorted().toList();
        } finally {
            executor.shutdownNow();
        }
    }

    private static List<ApiResponse> run(ExecutorService executor, Supplier<ApiResponse> call, int times) {
        CountDownLatch start = new CountDownLatch(1);
        List<Future<ApiResponse>> futures = new ArrayList<>();
        for (int attempt = 0; attempt < times; attempt++) {
            futures.add(executor.submit(() -> {
                start.await();
                return call.get();
            }));
        }
        start.countDown();
        return futures.stream().map(Concurrently::await).toList();
    }

    private static ApiResponse await(Future<ApiResponse> future) {
        try {
            return future.get(TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Espera interrompida", interrupted);
        } catch (ExecutionException | TimeoutException failure) {
            throw new IllegalStateException("Chamada simultânea falhou", failure);
        }
    }
}
