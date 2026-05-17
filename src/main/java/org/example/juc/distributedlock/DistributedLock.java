package org.example.juc.distributedlock;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

/**
 * 手写分布式锁（模拟版本）
 * 模拟 Redis 分布式锁的核心思想：
 * - setnx (set if not exists)
 * - 超时自动释放
 * - 可重入
 * - 只能由持有者释放
 */
public class DistributedLock {

    // 模拟 Redis 存储
    private static final ConcurrentHashMap<String, LockInfo> lockStore = new ConcurrentHashMap<>();
    private static final ReentrantLock internalLock = new ReentrantLock();

    static class LockInfo {
        String owner;      // 持有者标识
        int reentrantCount; // 重入次数
        long expireTime;    // 过期时间

        LockInfo(String owner, long ttlMillis) {
            this.owner = owner;
            this.reentrantCount = 1;
            this.expireTime = System.currentTimeMillis() + ttlMillis;
        }

        boolean isExpired() {
            return System.currentTimeMillis() > expireTime;
        }
    }

    /**
     * 尝试加锁（模拟 Redis SET key value NX PX ttl）
     */
    public static boolean tryLock(String key, String requestId, long ttlMillis) {
        internalLock.lock();
        try {
            LockInfo existing = lockStore.get(key);

            // 锁不存在或已过期
            if (existing == null || existing.isExpired()) {
                lockStore.put(key, new LockInfo(requestId, ttlMillis));
                return true;
            }

            // 可重入：同一持有者
            if (existing.owner.equals(requestId)) {
                existing.reentrantCount++;
                existing.expireTime = System.currentTimeMillis() + ttlMillis;
                return true;
            }

            return false;
        } finally {
            internalLock.unlock();
        }
    }

    /**
     * 释放锁（模拟 Redis Lua 脚本：先判断是否是自己的锁再删除）
     */
    public static boolean unlock(String key, String requestId) {
        internalLock.lock();
        try {
            LockInfo existing = lockStore.get(key);
            if (existing == null) return false;
            if (!existing.owner.equals(requestId)) return false;

            existing.reentrantCount--;
            if (existing.reentrantCount <= 0) {
                lockStore.remove(key);
            }
            return true;
        } finally {
            internalLock.unlock();
        }
    }

    /**
     * 自旋获取锁
     */
    public static boolean lockWithRetry(String key, String requestId, long ttlMillis, long timeoutMillis) {
        long deadline = System.currentTimeMillis() + timeoutMillis;
        while (System.currentTimeMillis() < deadline) {
            if (tryLock(key, requestId, ttlMillis)) {
                return true;
            }
            try {
                TimeUnit.MILLISECONDS.sleep(50);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return false;
            }
        }
        return false;
    }

    // ========== 测试 ==========
    public static void main(String[] args) throws InterruptedException {
        String lockKey = "order:123";

        // 模拟多个服务实例竞争同一把锁
        Thread[] threads = new Thread[5];
        for (int i = 0; i < 5; i++) {
            String requestId = "service-" + i;
            threads[i] = new Thread(() -> {
                System.out.println(requestId + " 尝试获取锁...");
                boolean locked = lockWithRetry(lockKey, requestId, 3000, 5000);
                if (locked) {
                    try {
                        System.out.println(requestId + " 获取锁成功，执行业务逻辑...");

                        // 测试可重入
                        boolean reentrant = tryLock(lockKey, requestId, 3000);
                        System.out.println(requestId + " 重入: " + reentrant);
                        if (reentrant) unlock(lockKey, requestId);

                        Thread.sleep(500);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    } finally {
                        boolean released = unlock(lockKey, requestId);
                        System.out.println(requestId + " 释放锁: " + released);
                    }
                } else {
                    System.out.println(requestId + " 获取锁超时");
                }
            });
            threads[i].start();
        }

        for (Thread t : threads) t.join();
        System.out.println("所有线程执行完毕");
    }
}
