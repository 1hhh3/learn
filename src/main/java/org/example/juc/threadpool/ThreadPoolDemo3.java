package org.example.juc.threadpool;

import java.util.concurrent.*;

/**
 * 线程池参数详解与调优
 * 7大核心参数
 */
public class ThreadPoolDemo3 {

    public static void main(String[] args) throws InterruptedException {
        /*
         * ThreadPoolExecutor 7大参数:
         * 1. corePoolSize    - 核心线程数（始终存活）
         * 2. maximumPoolSize - 最大线程数
         * 3. keepAliveTime   - 救急线程存活时间
         * 4. unit            - 时间单位
         * 5. workQueue       - 阻塞队列
         * 6. threadFactory   - 线程工厂
         * 7. handler         - 拒绝策略
         */

        // 自定义线程工厂
        ThreadFactory factory = new ThreadFactory() {
            private int counter = 0;
            @Override
            public Thread newThread(Runnable r) {
                Thread t = new Thread(r, "MyPool-" + (++counter));
                t.setDaemon(false);
                return t;
            }
        };

        ThreadPoolExecutor pool = new ThreadPoolExecutor(
                2,                      // 核心线程数
                4,                      // 最大线程数（核心2 + 救急2）
                3, TimeUnit.SECONDS,    // 救急线程空闲3秒后回收
                new ArrayBlockingQueue<>(2), // 阻塞队列容量2
                factory,
                new ThreadPoolExecutor.CallerRunsPolicy() // 拒绝策略
        );

        // 提交7个任务，观察线程池行为：
        // - 任务1,2: 核心线程执行
        // - 任务3,4: 进入队列等待
        // - 任务5,6: 创建救急线程执行
        // - 任务7: 触发拒绝策略（CallerRunsPolicy，由主线程执行）
        for (int i = 1; i <= 7; i++) {
            int id = i;
            try {
                pool.execute(() -> {
                    System.out.println(Thread.currentThread().getName() + " 执行任务" + id
                            + " [核心:" + pool.getCorePoolSize()
                            + " 活跃:" + pool.getActiveCount()
                            + " 队列:" + pool.getQueue().size()
                            + " 池大小:" + pool.getPoolSize() + "]");
                    try { Thread.sleep(2000); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                });
            } catch (RejectedExecutionException e) {
                System.out.println("任务" + id + " 被拒绝");
            }
        }

        // 等待所有任务完成
        pool.shutdown();
        pool.awaitTermination(30, TimeUnit.SECONDS);

        System.out.println("\n===== 线程池参数调优建议 =====");
        System.out.println("CPU密集型: 核心线程数 = CPU核心数 + 1");
        System.out.println("IO密集型: 核心线程数 = CPU核心数 * 2 或 CPU核心数 / (1 - 阻塞系数)");
        System.out.println("当前CPU核心数: " + Runtime.getRuntime().availableProcessors());
    }
}
