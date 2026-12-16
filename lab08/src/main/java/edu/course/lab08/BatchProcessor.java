package edu.course.lab08;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;


public final class BatchProcessor<T, R> {

    public List<TaskResult<R>> processSequentially(
            List<T> inputs,
            TaskFunction<T, R> function) {
        Objects.requireNonNull(inputs, "inputs");
        Objects.requireNonNull(function, "function");

        List<TaskResult<R>> results = new ArrayList<>(inputs.size());
        for (int i = 0; i < inputs.size(); i++) {
            T input = inputs.get(i);
            try {
                R value = function.apply(input);
                results.add(TaskResult.success(i, value));
            } catch (Exception e) {
                results.add(TaskResult.failure(i, e));
            }
        }
        return Collections.unmodifiableList(results);
    }

    public List<TaskResult<R>> processConcurrently(
            List<T> inputs,
            TaskFunction<T, R> function,
            ExecutorService executor) throws InterruptedException {
        Objects.requireNonNull(inputs, "inputs");
        Objects.requireNonNull(function, "function");
        Objects.requireNonNull(executor, "executor");

        List<Future<R>> futures = new ArrayList<>(inputs.size());
        for (T input : inputs) {
            Callable<R> task = () -> function.apply(input);
            futures.add(executor.submit(task));
        }

        List<TaskResult<R>> results = new ArrayList<>(inputs.size());
        for (int i = 0; i < futures.size(); i++) {
            try {
                R value = futures.get(i).get();
                results.add(TaskResult.success(i, value));
            } catch (ExecutionException e) {
                Throwable cause = e.getCause();
                Exception error = (cause instanceof Exception ex)
                        ? ex
                        : new RuntimeException(cause);
                results.add(TaskResult.failure(i, error));
            } catch (InterruptedException e) {
                
                for (Future<R> future : futures) {
                    future.cancel(true);
                }
                throw e;
            }
        }
        return Collections.unmodifiableList(results);
    }
}
