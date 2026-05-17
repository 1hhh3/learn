package org.example.juc.other;

/**
 * volatile 关键字示例
 * - 保证可见性
 * - 禁止指令重排
 * - 不保证原子性
 */
public class VolatileDemo {

    // 不加 volatile，线程可能看不到 flag 的变化
    private static volatile boolean flag = true;
    private static volatile int num = 0;

    public static void main(String[] args) throws InterruptedException {
        // 1. 可见性测试
        System.out.println("===== volatile 可见性测试 =====");
        Thread t1 = new Thread(() -> {
            while (flag) {
                // 如果不加 volatile，这个循环可能永远不会结束
            }
            System.out.println("t1 检测到 flag 变为 false，退出循环");
        }, "t1");

        t1.start();
        Thread.sleep(1000);
        flag = false;
        System.out.println("main 设置 flag = false");
        t1.join(2000);

        // 2. 不保证原子性测试
        System.out.println("\n===== volatile 不保证原子性 =====");
        num = 0;
        Thread[] threads = new Thread[10];
        for (int i = 0; i < 10; i++) {
            threads[i] = new Thread(() -> {
                for (int j = 0; j < 1000; j++) {
                    num++; // 非原子操作，即使有 volatile 也不安全
                }
            });
            threads[i].start();
        }
        for (Thread t : threads) {
            t.join();
        }
        System.out.println("预期: 10000, 实际: " + num + " (volatile不保证原子性)");

        // 3. 指令重排序示例
        System.out.println("\n===== 指令重排序 =====");
        System.out.println("volatile 可以防止指令重排序");
        System.out.println("经典场景: 双重检查锁的单例模式中需要 volatile 防止半初始化对象");

        // DCL 单例示例
        for (int i = 0; i < 5; i++) {
            new Thread(() -> {
                System.out.println(Thread.currentThread().getName() + " -> " + Singleton.getInstance());
            }).start();
        }
    }

    // DCL 双重检查锁单例
    static class Singleton {
        // volatile 防止指令重排导致未初始化完成就赋值
        private static volatile Singleton INSTANCE;

        private Singleton() {
            System.out.println("Singleton 构造");
        }

        public static Singleton getInstance() {
            if (INSTANCE == null) {
                synchronized (Singleton.class) {
                    if (INSTANCE == null) {
                        INSTANCE = new Singleton();
                    }
                }
            }
            return INSTANCE;
        }
    }
}
