package org.example.juc.other;

/**
 * synchronized 关键字示例
 * - 同步方法
 * - 同步代码块
 * - 类锁与对象锁
 * - wait/notify
 */
public class SynchronizedDemo {

    private int count = 0;
    private static int staticCount = 0;

    // 同步实例方法 - 锁的是 this
    public synchronized void increment() {
        count++;
    }

    // 同步静态方法 - 锁的是 Class 对象
    public static synchronized void staticIncrement() {
        staticCount++;
    }

    // 同步代码块
    public void blockIncrement() {
        synchronized (this) {
            count++;
        }
    }

    public static void main(String[] args) throws InterruptedException {
        SynchronizedDemo demo = new SynchronizedDemo();

        // 1. 同步方法测试
        System.out.println("===== 同步方法 =====");
        Thread[] threads = new Thread[10];
        for (int i = 0; i < 10; i++) {
            threads[i] = new Thread(() -> {
                for (int j = 0; j < 1000; j++) {
                    demo.increment();
                }
            });
            threads[i].start();
        }
        for (Thread t : threads) t.join();
        System.out.println("count = " + demo.count + " (预期 10000)");

        // 2. 类锁测试
        System.out.println("\n===== 类锁 =====");
        staticCount = 0;
        for (int i = 0; i < 10; i++) {
            threads[i] = new Thread(() -> {
                for (int j = 0; j < 1000; j++) {
                    staticIncrement();
                }
            });
            threads[i].start();
        }
        for (Thread t : threads) t.join();
        System.out.println("staticCount = " + staticCount + " (预期 10000)");

        // 3. wait/notify 示例
        System.out.println("\n===== wait/notify =====");
        Object lock = new Object();

        Thread waiter = new Thread(() -> {
            synchronized (lock) {
                System.out.println("waiter: 开始等待...");
                try {
                    lock.wait();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                System.out.println("waiter: 被唤醒，继续执行");
            }
        }, "waiter");

        Thread notifier = new Thread(() -> {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            synchronized (lock) {
                System.out.println("notifier: 唤醒等待线程");
                lock.notify();
            }
        }, "notifier");

        waiter.start();
        notifier.start();
        waiter.join();
        notifier.join();

        // 4. 可重入性
        System.out.println("\n===== 可重入性 =====");
        synchronized (demo) {
            System.out.println("外层获得锁");
            synchronized (demo) {
                System.out.println("内层重入成功（可重入锁）");
            }
        }
    }
}
