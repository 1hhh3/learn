package org.example.juc.threadpool;

import java.util.concurrent.*;

/**
 * 线程池4种拒绝策略
 */
public class ThreadPoolDemo4 {

    public static void main(String[] args) {
        System.out.println("===== 1. AbortPolicy (默认: 抛异常) =====");
        testRejectPolicy(new ThreadPoolExecutor.AbortPolicy(), "AbortPolicy");

        System.out.println("\n===== 2. CallerRunsPolicy (调用者执行) =====");
        testRejectPolicy(new ThreadPoolExecutor.CallerRunsPolicy(), "CallerRunsPolicy");

        System.out.println("\n===== 3. DiscardPolicy (静默丢弃) =====");
        testRejectPolicy(new ThreadPoolExecutor.DiscardPolicy(), "DiscardPolicy");

        System.out.println("\n===== 4. DiscardOldestPolicy (丢弃队列最老任务) =====");
        testRejectPolicy(new ThreadPoolExecutor.DiscardOldestPolicy(), "DiscardOldestPolicy");
    }

    private static void testRejectPolicy(RejectedExecutionHandler policy, String name) {
        ThreadPoolExecutor pool = new ThreadPoolExecutor(
                1, 1, 0, TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(1),
                policy
        );

        for (int i = 1; i <= 4; i++) {
            int id = i;
            try {
                pool.execute(() -> {
                    System.out.println("  " + Thread.currentThread().getName() + " 执行任务" + id);
                    try { Thread.sleep(500); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                });
            } catch (RejectedExecutionException e) {
                System.out.println("  任务" + id + " 被拒绝: " + e.getMessage());
            }
        }

        pool.shutdown();
        try { pool.awaitTermination(10, TimeUnit.SECONDS); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
