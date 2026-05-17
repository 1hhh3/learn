package org.example.juc.interview;

import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.LockSupport;
import java.util.concurrent.locks.ReentrantLock;

/**
 * JUC面试题集合
 */
public class InterviewDemo {

    public static void main(String[] args) throws InterruptedException {
        // 面试题1: 两个线程交替打印奇偶数
        System.out.println("===== 交替打印奇偶数 (wait/notify) =====");
        alternatePrintWaitNotify();

        Thread.sleep(500);

        // 面试题2: 使用 ReentrantLock + Condition 交替打印 ABC
        System.out.println("\n===== 交替打印 ABC (ReentrantLock) =====");
        alternatePrintABC();

        Thread.sleep(500);

        // 面试题3: 使用 LockSupport 交替打印
        System.out.println("\n===== LockSupport 交替打印 =====");
        alternatePrintLockSupport();
    }

    // 方法1: wait/notify
    static void alternatePrintWaitNotify() throws InterruptedException {
        Object lock = new Object();
        int[] num = {1};

        Thread odd = new Thread(() -> {
            while (num[0] <= 10) {
                synchronized (lock) {
                    while (num[0] <= 10 && num[0] % 2 == 0) {
                        try { lock.wait(); } catch (InterruptedException e) { return; }
                    }
                    if (num[0] <= 10) {
                        System.out.println("奇数线程: " + num[0]++);
                        lock.notifyAll();
                    }
                }
            }
        }, "odd");

        Thread even = new Thread(() -> {
            while (num[0] <= 10) {
                synchronized (lock) {
                    while (num[0] <= 10 && num[0] % 2 != 0) {
                        try { lock.wait(); } catch (InterruptedException e) { return; }
                    }
                    if (num[0] <= 10) {
                        System.out.println("偶数线程: " + num[0]++);
                        lock.notifyAll();
                    }
                }
            }
        }, "even");

        odd.start();
        even.start();
        odd.join();
        even.join();
    }

    // 方法2: ReentrantLock + Condition 打印 ABC
    static void alternatePrintABC() throws InterruptedException {
        ReentrantLock lock = new ReentrantLock();
        Condition condA = lock.newCondition();
        Condition condB = lock.newCondition();
        Condition condC = lock.newCondition();
        int[] state = {0}; // 0=A, 1=B, 2=C

        Thread tA = new Thread(() -> {
            for (int i = 0; i < 3; i++) {
                lock.lock();
                try {
                    while (state[0] != 0) condA.await();
                    System.out.print("A");
                    state[0] = 1;
                    condB.signal();
                } catch (InterruptedException e) { return; } finally { lock.unlock(); }
            }
        });

        Thread tB = new Thread(() -> {
            for (int i = 0; i < 3; i++) {
                lock.lock();
                try {
                    while (state[0] != 1) condB.await();
                    System.out.print("B");
                    state[0] = 2;
                    condC.signal();
                } catch (InterruptedException e) { return; } finally { lock.unlock(); }
            }
        });

        Thread tC = new Thread(() -> {
            for (int i = 0; i < 3; i++) {
                lock.lock();
                try {
                    while (state[0] != 2) condC.await();
                    System.out.print("C");
                    state[0] = 0;
                    condA.signal();
                } catch (InterruptedException e) { return; } finally { lock.unlock(); }
            }
        });

        tA.start(); tB.start(); tC.start();
        tA.join(); tB.join(); tC.join();
        System.out.println();
    }

    // 方法3: LockSupport
    static void alternatePrintLockSupport() throws InterruptedException {
        Thread[] threads = new Thread[2];

        threads[0] = new Thread(() -> {
            for (int i = 1; i <= 10; i += 2) {
                LockSupport.park();
                System.out.println("线程A: " + i);
                LockSupport.unpark(threads[1]);
            }
        }, "A");

        threads[1] = new Thread(() -> {
            for (int i = 2; i <= 10; i += 2) {
                LockSupport.park();
                System.out.println("线程B: " + i);
                LockSupport.unpark(threads[0]);
            }
        }, "B");

        threads[0].start();
        threads[1].start();
        Thread.sleep(100);
        LockSupport.unpark(threads[0]); // 启动

        threads[0].join();
        threads[1].join();
    }
}
