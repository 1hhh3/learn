package org.example.juc.reentrantlock;

import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

/**
 * ReentrantLock 可重入锁示例
 */
public class ReentrantLockDemo {

    private static final ReentrantLock lock = new ReentrantLock();
    private static final Condition condition1 = lock.newCondition();
    private static final Condition condition2 = lock.newCondition();
    private static int count = 0;

    public static void main(String[] args) throws InterruptedException {
        // 1. 基本使用
        System.out.println("===== 基本使用 =====");
        Thread t1 = new Thread(() -> {
            lock.lock();
            try {
                System.out.println("t1 获得锁");
                count++;
                // 可重入：同一线程可以多次获取锁
                lock.lock();
                try {
                    System.out.println("t1 重入锁");
                    count++;
                } finally {
                    lock.unlock();
                }
            } finally {
                lock.unlock();
            }
        }, "t1");
        t1.start();
        t1.join();
        System.out.println("count = " + count);

        // 2. 可打断
        System.out.println("\n===== 可打断 =====");
        lock.lock();
        Thread t2 = new Thread(() -> {
            try {
                System.out.println("t2 尝试获取锁（可打断）...");
                lock.lockInterruptibly();
                try {
                    System.out.println("t2 获得锁");
                } finally {
                    lock.unlock();
                }
            } catch (InterruptedException e) {
                System.out.println("t2 被打断，放弃获取锁");
            }
        }, "t2");
        t2.start();
        Thread.sleep(500);
        t2.interrupt();
        t2.join();
        lock.unlock();

        // 3. tryLock 尝试获取锁
        System.out.println("\n===== tryLock =====");
        lock.lock();
        Thread t3 = new Thread(() -> {
            if (lock.tryLock()) {
                try {
                    System.out.println("t3 获得锁");
                } finally {
                    lock.unlock();
                }
            } else {
                System.out.println("t3 获取锁失败");
            }
        }, "t3");
        t3.start();
        t3.join();
        lock.unlock();

        // 4. Condition 条件变量
        System.out.println("\n===== Condition 条件变量 =====");
        Thread waiter1 = new Thread(() -> {
            lock.lock();
            try {
                System.out.println("waiter1 等待 condition1...");
                condition1.await();
                System.out.println("waiter1 被唤醒");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                lock.unlock();
            }
        }, "waiter1");

        Thread waiter2 = new Thread(() -> {
            lock.lock();
            try {
                System.out.println("waiter2 等待 condition2...");
                condition2.await();
                System.out.println("waiter2 被唤醒");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                lock.unlock();
            }
        }, "waiter2");

        waiter1.start();
        waiter2.start();
        Thread.sleep(500);

        // 只唤醒 condition1
        lock.lock();
        try {
            System.out.println("唤醒 condition1");
            condition1.signal();
        } finally {
            lock.unlock();
        }

        Thread.sleep(500);

        // 唤醒 condition2
        lock.lock();
        try {
            System.out.println("唤醒 condition2");
            condition2.signal();
        } finally {
            lock.unlock();
        }

        waiter1.join();
        waiter2.join();

        // 5. 公平锁
        System.out.println("\n===== 公平锁 =====");
        ReentrantLock fairLock = new ReentrantLock(true); // true = 公平锁
        for (int i = 0; i < 5; i++) {
            int id = i;
            new Thread(() -> {
                fairLock.lock();
                try {
                    System.out.println("线程" + id + " 获得公平锁");
                } finally {
                    fairLock.unlock();
                }
            }).start();
        }
    }
}
