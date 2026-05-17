package org.example.juc;

/**
 * 线程安全测试 - 多线程对共享变量的并发访问
 */
public class Test {

    private static int count = 0;

    public static void main(String[] args) throws InterruptedException {
        // 测试1: 不安全的自增
        System.out.println("===== 线程不安全测试 =====");
        count = 0;
        Thread[] threads = new Thread[10];
        for (int i = 0; i < 10; i++) {
            threads[i] = new Thread(() -> {
                for (int j = 0; j < 10000; j++) {
                    count++;
                }
            });
            threads[i].start();
        }
        for (Thread t : threads) t.join();
        System.out.println("不安全: count = " + count + " (预期100000, 实际可能小于100000)");

        // 测试2: synchronized 安全的自增
        System.out.println("\n===== synchronized 安全测试 =====");
        count = 0;
        Object lock = new Object();
        for (int i = 0; i < 10; i++) {
            threads[i] = new Thread(() -> {
                for (int j = 0; j < 10000; j++) {
                    synchronized (lock) {
                        count++;
                    }
                }
            });
            threads[i].start();
        }
        for (Thread t : threads) t.join();
        System.out.println("安全: count = " + count + " (预期100000)");

        // 测试3: 线程状态观察
        System.out.println("\n===== 线程状态 =====");
        Thread t = new Thread(() -> {
            try {
                Thread.sleep(2000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "观察线程");

        System.out.println("NEW: " + t.getState());
        t.start();
        System.out.println("RUNNABLE: " + t.getState());
        Thread.sleep(100);
        System.out.println("TIMED_WAITING: " + t.getState());
        t.join();
        System.out.println("TERMINATED: " + t.getState());
    }
}
