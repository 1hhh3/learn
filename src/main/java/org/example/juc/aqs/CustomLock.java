package org.example.juc.aqs;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.AbstractQueuedSynchronizer;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;

/**
 * 基于AQS自定义不可重入锁
 */
public class CustomLock implements Lock {

    // 自定义同步器
    private static class Sync extends AbstractQueuedSynchronizer {

        // 尝试获取锁
        @Override
        protected boolean tryAcquire(int arg) {
            if (compareAndSetState(0, 1)) {
                setExclusiveOwnerThread(Thread.currentThread());
                return true;
            }
            return false;
        }

        // 尝试释放锁
        @Override
        protected boolean tryRelease(int arg) {
            if (getState() == 0) {
                throw new IllegalMonitorStateException();
            }
            setExclusiveOwnerThread(null);
            setState(0);
            return true;
        }

        // 是否持有独占锁
        @Override
        protected boolean isHeldExclusively() {
            return getState() == 1;
        }

        Condition newCondition() {
            return new ConditionObject();
        }
    }

    private final Sync sync = new Sync();

    @Override
    public void lock() {
        sync.acquire(1);
    }

    @Override
    public void lockInterruptibly() throws InterruptedException {
        sync.acquireInterruptibly(1);
    }

    @Override
    public boolean tryLock() {
        return sync.tryAcquire(1);
    }

    @Override
    public boolean tryLock(long time, TimeUnit unit) throws InterruptedException {
        return sync.tryAcquireNanos(1, unit.toNanos(time));
    }

    @Override
    public void unlock() {
        sync.release(1);
    }

    @Override
    public Condition newCondition() {
        return sync.newCondition();
    }

    // ========== 测试 ==========
    public static void main(String[] args) throws InterruptedException {
        CustomLock lock = new CustomLock();
        int[] count = {0};

        // 多线程竞争自定义锁
        Thread[] threads = new Thread[10];
        for (int i = 0; i < 10; i++) {
            threads[i] = new Thread(() -> {
                lock.lock();
                try {
                    for (int j = 0; j < 1000; j++) {
                        count[0]++;
                    }
                } finally {
                    lock.unlock();
                }
            });
            threads[i].start();
        }

        for (Thread t : threads) t.join();
        System.out.println("count = " + count[0] + " (预期 10000)");

        // 测试 Condition
        System.out.println("\n===== Condition 测试 =====");
        Condition condition = lock.newCondition();

        Thread waiter = new Thread(() -> {
            lock.lock();
            try {
                System.out.println("waiter: 等待信号...");
                condition.await();
                System.out.println("waiter: 收到信号");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                lock.unlock();
            }
        });

        waiter.start();
        Thread.sleep(1000);

        lock.lock();
        try {
            System.out.println("main: 发送信号");
            condition.signal();
        } finally {
            lock.unlock();
        }

        waiter.join();

        // 测试不可重入性
        System.out.println("\n===== 不可重入测试 =====");
        System.out.println("tryLock第一次: " + lock.tryLock());
        System.out.println("tryLock第二次(重入): " + lock.tryLock() + " (不可重入锁，重入失败)");
        lock.unlock();
    }
}
