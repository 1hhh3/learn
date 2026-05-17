package org.example.juc.cache;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * 手写线程安全缓存
 * - 读写锁保证并发安全
 * - 支持过期时间
 * - 支持缓存淘汰
 */
public class MyCache {

    private final Map<String, CacheEntry> cache = new HashMap<>();
    private final ReentrantReadWriteLock rwLock = new ReentrantReadWriteLock();
    private final ReentrantReadWriteLock.ReadLock readLock = rwLock.readLock();
    private final ReentrantReadWriteLock.WriteLock writeLock = rwLock.writeLock();

    static class CacheEntry {
        Object value;
        long expireTime; // -1 表示永不过期

        CacheEntry(Object value, long ttlMillis) {
            this.value = value;
            this.expireTime = ttlMillis > 0 ? System.currentTimeMillis() + ttlMillis : -1;
        }

        boolean isExpired() {
            return expireTime > 0 && System.currentTimeMillis() > expireTime;
        }
    }

    // 写入（带过期时间）
    public void put(String key, Object value, long ttlMillis) {
        writeLock.lock();
        try {
            System.out.println(Thread.currentThread().getName() + " 写入 " + key);
            cache.put(key, new CacheEntry(value, ttlMillis));
        } finally {
            writeLock.unlock();
        }
    }

    // 写入（永不过期）
    public void put(String key, Object value) {
        put(key, value, -1);
    }

    // 读取
    public Object get(String key) {
        readLock.lock();
        try {
            CacheEntry entry = cache.get(key);
            if (entry == null) {
                System.out.println(Thread.currentThread().getName() + " 读取 " + key + " = null");
                return null;
            }
            if (entry.isExpired()) {
                System.out.println(Thread.currentThread().getName() + " 读取 " + key + " 已过期");
                return null;
            }
            System.out.println(Thread.currentThread().getName() + " 读取 " + key + " = " + entry.value);
            return entry.value;
        } finally {
            readLock.unlock();
        }
    }

    // 删除
    public void remove(String key) {
        writeLock.lock();
        try {
            cache.remove(key);
            System.out.println(Thread.currentThread().getName() + " 删除 " + key);
        } finally {
            writeLock.unlock();
        }
    }

    // 清理过期key
    public void cleanExpired() {
        writeLock.lock();
        try {
            cache.entrySet().removeIf(e -> e.getValue().isExpired());
            System.out.println("清理过期缓存完成, 剩余: " + cache.size());
        } finally {
            writeLock.unlock();
        }
    }

    public int size() {
        readLock.lock();
        try {
            return cache.size();
        } finally {
            readLock.unlock();
        }
    }

    // ========== 测试 ==========
    public static void main(String[] args) throws InterruptedException {
        MyCache cache = new MyCache();

        // 多线程写入
        for (int i = 0; i < 5; i++) {
            int id = i;
            new Thread(() -> {
                cache.put("key" + id, "value" + id, 2000);
            }, "Writer-" + i).start();
        }
        Thread.sleep(500);

        // 多线程读取
        for (int i = 0; i < 5; i++) {
            int id = i;
            new Thread(() -> {
                cache.get("key" + id);
            }, "Reader-" + i).start();
        }
        Thread.sleep(1000);

        System.out.println("\n缓存大小: " + cache.size());

        // 等待过期
        System.out.println("\n等待缓存过期...");
        TimeUnit.SECONDS.sleep(2);

        cache.get("key0"); // 已过期
        cache.cleanExpired();
        System.out.println("清理后缓存大小: " + cache.size());
    }
}
