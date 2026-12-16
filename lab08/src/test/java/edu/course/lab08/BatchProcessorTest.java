package edu.course.lab08;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * BatchProcessorTest
 */
class BatchProcessorTest {

    // Подготовительная часть: три Callable (10, 20, 30) через пул из 2 потоков
    @Test
    void testPreparatoryPartThreeCallables() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<Callable<Integer>> tasks = List.of(
                    () -> 10,
                    () -> 20,
                    () -> 30
            );

            List<Future<Integer>> futures = new ArrayList<>();
            for (Callable<Integer> task : tasks) {
                futures.add(executor.submit(task));
            }

            List<Integer> results = new ArrayList<>();
            for (Future<Integer> future : futures) {
                results.add(future.get());
            }

            assertEquals(List.of(10, 20, 30), results);
        } finally {
            executor.shutdown();
            assertTrue(executor.awaitTermination(2, TimeUnit.SECONDS));
        }
        assertTrue(executor.isShutdown());
    }

    // Обязательный тест 1: пустой набор
    @Test
    void testEmptyInput() throws InterruptedException {
        BatchProcessor<double[], DatasetChunkStats> processor = new BatchProcessor<>();
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<TaskResult<DatasetChunkStats>> seqResults =
                    processor.processSequentially(List.of(), DatasetChunkStats::compute);
            List<TaskResult<DatasetChunkStats>> concResults =
                    processor.processConcurrently(List.of(), DatasetChunkStats::compute, executor);

            assertTrue(seqResults.isEmpty());
            assertTrue(concResults.isEmpty());
        } finally {
            executor.shutdown();
            assertTrue(executor.awaitTermination(2, TimeUnit.SECONDS));
        }
    }

    // Обязательный тест 2: несколько успешных задач (профиль ИСИИ: сумма и среднее по частям датасета)
    @Test
    void testMultipleSuccessfulDatasetChunks() throws InterruptedException {
        BatchProcessor<double[], DatasetChunkStats> processor = new BatchProcessor<>();
        List<double[]> chunks = List.of(
                new double[]{1.0, 2.0, 3.0},
                new double[]{10.0, 20.0},
                new double[]{5.0, 5.0, 5.0, 5.0}
        );

        ExecutorService executor = Executors.newFixedThreadPool(3);
        try {
            List<TaskResult<DatasetChunkStats>> seqResults =
                    processor.processSequentially(chunks, DatasetChunkStats::compute);
            List<TaskResult<DatasetChunkStats>> concResults =
                    processor.processConcurrently(chunks, DatasetChunkStats::compute, executor);

            assertEquals(3, seqResults.size());
            assertEquals(3, concResults.size());

            assertEquals(new DatasetChunkStats(6.0, 2.0), concResults.get(0).value());
            assertEquals(new DatasetChunkStats(30.0, 15.0), concResults.get(1).value());
            assertEquals(new DatasetChunkStats(20.0, 5.0), concResults.get(2).value());

            for (int i = 0; i < 3; i++) {
                assertTrue(concResults.get(i).isSuccess());
                assertEquals(i, concResults.get(i).index());
                assertEquals(seqResults.get(i).value(), concResults.get(i).value());
            }
        } finally {
            executor.shutdown();
            assertTrue(executor.awaitTermination(2, TimeUnit.SECONDS));
        }
    }

    // Обязательный тест 3: сохранение порядка при разном времени завершения (без Thread.sleep, через CountDownLatch)
    @Test
    void testOrderPreservedDespiteOutOfOrderCompletion() throws InterruptedException {
        BatchProcessor<Integer, String> processor = new BatchProcessor<>();
        CountDownLatch fastTasksDone = new CountDownLatch(2);

        ExecutorService executor = Executors.newFixedThreadPool(3);
        try {
            List<TaskResult<String>> results = processor.processConcurrently(
                    List.of(0, 1, 2),
                    index -> {
                        if (index == 0) {
                            // Задача 0 ждёт завершения задач 1 и 2, но должна остаться на позиции 0
                            assertTrue(fastTasksDone.await(2, TimeUnit.SECONDS));
                            return "chunk-0-slow";
                        } else {
                            fastTasksDone.countDown();
                            return "chunk-" + index + "-fast";
                        }
                    },
                    executor
            );

            assertEquals(3, results.size());
            assertEquals(0, results.get(0).index());
            assertEquals("chunk-0-slow", results.get(0).value());
            assertEquals(1, results.get(1).index());
            assertEquals("chunk-1-fast", results.get(1).value());
            assertEquals(2, results.get(2).index());
            assertEquals("chunk-2-fast", results.get(2).value());
        } finally {
            executor.shutdown();
            assertTrue(executor.awaitTermination(2, TimeUnit.SECONDS));
        }
    }

    // Обязательный тест 4: одна ошибочная задача (некорректная часть датасета не ломает остальные)
    @Test
    void testPartialFailureDoesNotDiscardOtherResults() throws InterruptedException {
        BatchProcessor<double[], DatasetChunkStats> processor = new BatchProcessor<>();
        List<double[]> chunks = List.of(
                new double[]{2.0, 4.0},
                new double[]{}, // некорректная (пустая) часть набора данных
                new double[]{10.0, 30.0}
        );

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<TaskResult<DatasetChunkStats>> results =
                    processor.processConcurrently(chunks, DatasetChunkStats::compute, executor);

            assertEquals(3, results.size());

            assertTrue(results.get(0).isSuccess());
            assertEquals(new DatasetChunkStats(6.0, 3.0), results.get(0).value());

            assertFalse(results.get(1).isSuccess());
            assertEquals(1, results.get(1).index());
            assertInstanceOf(IllegalArgumentException.class, results.get(1).error());

            assertTrue(results.get(2).isSuccess());
            assertEquals(new DatasetChunkStats(40.0, 20.0), results.get(2).value());
        } finally {
            executor.shutdown();
            assertTrue(executor.awaitTermination(2, TimeUnit.SECONDS));
        }
    }

    // Обязательный тест 5: отсутствие изменения входного списка и массивов внутри
    @Test
    void testInputNotModified() throws InterruptedException {
        BatchProcessor<double[], DatasetChunkStats> processor = new BatchProcessor<>();
        double[] c0 = new double[]{1.5, 2.5};
        double[] c1 = new double[]{4.0, 6.0};
        List<double[]> originalList = new ArrayList<>(List.of(c0, c1));

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            processor.processConcurrently(originalList, DatasetChunkStats::compute, executor);

            assertEquals(2, originalList.size());
            assertArrayEquals(new double[]{1.5, 2.5}, originalList.get(0));
            assertArrayEquals(new double[]{4.0, 6.0}, originalList.get(1));
        } finally {
            executor.shutdown();
            assertTrue(executor.awaitTermination(2, TimeUnit.SECONDS));
        }
    }

    // Обязательный тест 6: BatchProcessor не закрывает executor, его завершает владелец
    @Test
    void testExecutorShutdownByOwnerOnly() throws InterruptedException {
        BatchProcessor<Integer, Integer> processor = new BatchProcessor<>();
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            processor.processConcurrently(List.of(1, 2), x -> x * 2, executor);
            assertFalse(executor.isShutdown(), "BatchProcessor не должен закрывать переданный executor");
        } finally {
            executor.shutdown();
            assertTrue(executor.awaitTermination(2, TimeUnit.SECONDS));
        }
        assertTrue(executor.isShutdown(), "Владелец должен завершить executor");
    }

       // Дополнительная часть: корректная отмена незавершённых futures при InterruptedException
    @Test
    void testCancellationOnInterruption() throws Exception {
        BatchProcessor<Integer, Integer> processor = new BatchProcessor<>();
        CountDownLatch taskStarted = new CountDownLatch(1);
        CountDownLatch taskCancelledLatch = new CountDownLatch(1);
        java.util.concurrent.atomic.AtomicReference<Thread> callerThreadRef =
                new java.util.concurrent.atomic.AtomicReference<>();

        ExecutorService workerExecutor = Executors.newSingleThreadExecutor();
        ExecutorService callerExecutor = Executors.newSingleThreadExecutor();

        try {
            Future<?> callerFuture = callerExecutor.submit(() -> {
                callerThreadRef.set(Thread.currentThread());
                assertThrows(InterruptedException.class, () ->
                        processor.processConcurrently(
                                List.of(1),
                                x -> {
                                    taskStarted.countDown();
                                    try {
                                        new CountDownLatch(1).await();
                                    } catch (InterruptedException ie) {
                                        taskCancelledLatch.countDown();
                                        throw ie;
                                    }
                                    return x;
                                },
                                workerExecutor
                        )
                );
            });

            assertTrue(taskStarted.await(2, TimeUnit.SECONDS));
            // Ждём, пока callerThread перейдёт в состояние WAITING внутри future.get()
            Thread callerThread = callerThreadRef.get();
            while (callerThread.getState() != Thread.State.WAITING) {
                Thread.onSpinWait();
            }

            callerThread.interrupt();
            callerFuture.get(2, TimeUnit.SECONDS);

            assertTrue(taskCancelledLatch.await(2, TimeUnit.SECONDS),
                    "Незавершённая задача должна быть отменена при прерывании");
        } finally {
            workerExecutor.shutdownNow();
            callerExecutor.shutdownNow();
        }
    }
}