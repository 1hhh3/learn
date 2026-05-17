package org.example.juc;

/**
 * Thread.join() 用法示例
 * join: 等待线程运行结束
 */
public class Join {

    static int result = 0;

    public static void main(String[] args) throws InterruptedException {
        // 1. 基本 join
        System.out.println("===== 基本join =====");
        Thread t1 = new Thread(() -> {
            try {
                Thread.sleep(1000);
                result = 42;
                System.out.println("t1 计算完成, result = " + result);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "t1");

        t1.start();
        System.out.println("join前 result = " + result);
        t1.join(); // 等待t1完成
        System.out.println("join后 result = " + result);

        // 2. 带超时的join
        System.out.println("\n===== 带超时的join =====");
        Thread t2 = new Thread(() -> {
            try {
                Thread.sleep(5000); // 睡5秒
                System.out.println("t2 完成");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "t2");

        t2.start();
        t2.join(2000); // 最多等2秒
        System.out.println("join(2000)后, t2是否存活: " + t2.isAlive());
        t2.interrupt();

        // 3. 多个线程的join - 并行执行，同步等待
        System.out.println("\n===== 多线程join =====");
        long start = System.currentTimeMillis();

        Thread taskA = new Thread(() -> {
            try { Thread.sleep(1000); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            System.out.println("任务A完成 (1s)");
        });
        Thread taskB = new Thread(() -> {
            try { Thread.sleep(2000); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            System.out.println("任务B完成 (2s)");
        });
        Thread taskC = new Thread(() -> {
            try { Thread.sleep(1500); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            System.out.println("任务C完成 (1.5s)");
        });

        taskA.start();
        taskB.start();
        taskC.start();

        taskA.join();
        taskB.join();
        taskC.join();

        long elapsed = System.currentTimeMillis() - start;
        System.out.println("总耗时: " + elapsed + "ms (并行执行，约等于最长任务的时间)");
    }
}
