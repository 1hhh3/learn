package org.example.juc.threadpool;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * 线程池基础 - JDK内置线程池
 */
public class ThreadPoolDemo {

    public static void main(String[] args) throws InterruptedException {
        // 1. newFixedThreadPool - 固定大小线程池
        System.out.println("===== FixedThreadPool =====");
        ExecutorService fixed = Executors.newFixedThreadPool(3);
        for (int i = 0; i < 5; i++) {
            int id = i;
            fixed.submit(() -> {
                System.out.println(Thread.currentThread().getName() + " 执行任务" + id);
                try { Thread.sleep(500); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            });
        }
        fixed.shutdown();
        fixed.awaitTermination(10, TimeUnit.SECONDS);

        // 2. newCachedThreadPool - 可缓存线程池
        System.out.println("\n===== CachedThreadPool =====");
        ExecutorService cached = Executors.newCachedThreadPool();
        for (int i = 0; i < 5; i++) {
            int id = i;
            cached.submit(() -> {
                System.out.println(Thread.currentThread().getName() + " 执行任务" + id);
            });
        }
        cached.shutdown();
        cached.awaitTermination(10, TimeUnit.SECONDS);

        // 3. newSingleThreadExecutor - 单线程线程池
        System.out.println("\n===== SingleThreadExecutor =====");
        ExecutorService single = Executors.newSingleThreadExecutor();
        for (int i = 0; i < 3; i++) {
            int id = i;
            single.submit(() -> {
                System.out.println(Thread.currentThread().getName() + " 执行任务" + id);
            });
        }
        single.shutdown();
        single.awaitTermination(10, TimeUnit.SECONDS);

        // 4. newScheduledThreadPool - 定时线程池
        System.out.println("\n===== ScheduledThreadPool =====");
        ScheduledExecutorService scheduled = Executors.newScheduledThreadPool(2);

        // 延迟1秒执行
        scheduled.schedule(() -> {
            System.out.println("延迟1秒执行");
        }, 1, TimeUnit.SECONDS);

        // 固定速率执行（每2秒）
        scheduled.scheduleAtFixedRate(() -> {
            System.out.println("固定速率: " + System.currentTimeMillis() / 1000);
        }, 0, 2, TimeUnit.SECONDS);

        Thread.sleep(5000);
        scheduled.shutdown();
    }
}
