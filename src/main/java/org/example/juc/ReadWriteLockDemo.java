package org.example.juc;

import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.concurrent.locks.StampedLock;

/**
 * 读写锁示例
 * - ReentrantReadWriteLock: 读读并发，读写/写写互斥
 * - StampedLock: 乐观读锁
 */
public class ReadWriteLockDemo {

    // ========== ReentrantReadWriteLock ==========
    static class DataContainer {
        private Object data;
        private final ReentrantReadWriteLock rwLock = new ReentrantReadWriteLock();
        private final ReentrantReadWriteLock.ReadLock readLock = rwLock.readLock();
        private final ReentrantReadWriteLock.WriteLock writeLock = rwLock.writeLock();

        public Object read() {
            readLock.lock();
            try {
                System.out.println(Thread.currentThread().getName() + " 读取开始...");
                try { Thread.sleep(500); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                System.out.println(Thread.currentThread().getName() + " 读取完成: " + data);
                return data;
            } finally {
                readLock.unlock();
            }
        }

        public void write(Object newData) {
            writeLock.lock();
            try {
                System.out.println(Thread.currentThread().getName() + " 写入开始...");
                try { Thread.sleep(1000); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                this.data = newData;
                System.out.println(Thread.currentThread().getName() + " 写入完成: " + data);
            } finally {
                writeLock.unlock();
            }
        }
    }

    // ========== StampedLock 乐观读 ==========
    static class StampedData {
        private int x, y;
        private final StampedLock sl = new StampedLock();

        public void move(int deltaX, int deltaY) {
            long stamp = sl.writeLock();
            try {
                x += deltaX;
                y += deltaY;
            } finally {
                sl.unlockWrite(stamp);
            }
        }

        public double distanceFromOrigin() {
            // 乐观读
            long stamp = sl.tryOptimisticRead();
            int currentX = x, currentY = y;
            // 检查乐观读期间是否有写操作
            if (!sl.validate(stamp)) {
                // 升级为悲观读锁
                stamp = sl.readLock();
                try {
                    currentX = x;
                    currentY = y;
                } finally {
                    sl.unlockRead(stamp);
                }
            }
            return Math.sqrt(currentX * currentX + currentY * currentY);
        }
    }

    public static void main(String[] args) throws InterruptedException {
        // 1. ReentrantReadWriteLock 测试
        System.out.println("===== ReentrantReadWriteLock =====");
        DataContainer container = new DataContainer();
        container.write("初始数据");

        // 多个读线程可以并发
        System.out.println("\n--- 读读并发 ---");
        long start = System.currentTimeMillis();
        Thread r1 = new Thread(() -> container.read(), "Reader-1");
        Thread r2 = new Thread(() -> container.read(), "Reader-2");
        Thread r3 = new Thread(() -> container.read(), "Reader-3");
        r1.start(); r2.start(); r3.start();
        r1.join(); r2.join(); r3.join();
        System.out.println("3个读线程总耗时: " + (System.currentTimeMillis() - start) + "ms (接近500ms说明并发)");

        // 读写互斥
        System.out.println("\n--- 读写互斥 ---");
        Thread w1 = new Thread(() -> container.write("新数据"), "Writer-1");
        Thread r4 = new Thread(() -> container.read(), "Reader-4");
        w1.start();
        Thread.sleep(100);
        r4.start();
        w1.join(); r4.join();

        // 2. StampedLock 测试
        System.out.println("\n===== StampedLock 乐观读 =====");
        StampedData point = new StampedData();

        Thread writer = new Thread(() -> {
            for (int i = 0; i < 5; i++) {
                point.move(1, 1);
                try { Thread.sleep(100); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            }
        });

        Thread reader = new Thread(() -> {
            for (int i = 0; i < 5; i++) {
                double dist = point.distanceFromOrigin();
                System.out.println("距离原点: " + String.format("%.2f", dist));
                try { Thread.sleep(100); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            }
        });

        writer.start();
        reader.start();
        writer.join();
        reader.join();
    }
}
