package org.example.juc.designpattern;

import java.util.Hashtable;
import java.util.Map;

/**
 * 保护性暂停模式 - Guarded Suspension
 * 用于一个线程等待另一个线程的执行结果
 */
public class GuardedSuspension {

    private Object response;
    private final int id;

    public GuardedSuspension(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    // 获取结果（带超时）
    public synchronized Object get(long timeout) {
        long begin = System.currentTimeMillis();
        long passedTime = 0;
        while (response == null) {
            long waitTime = timeout - passedTime;
            if (waitTime <= 0) break;
            try {
                this.wait(waitTime);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            passedTime = System.currentTimeMillis() - begin;
        }
        return response;
    }

    // 产生结果
    public synchronized void complete(Object response) {
        this.response = response;
        this.notifyAll();
    }

    // ========== 信箱模式：多个保护性暂停对象的管理 ==========
    private static final Map<Integer, GuardedSuspension> boxes = new Hashtable<>();
    private static int idCounter = 0;

    private static synchronized int generateId() {
        return ++idCounter;
    }

    public static GuardedSuspension createGuardedObject() {
        GuardedSuspension go = new GuardedSuspension(generateId());
        boxes.put(go.getId(), go);
        return go;
    }

    public static GuardedSuspension getGuardedObject(int id) {
        return boxes.remove(id);
    }

    // ========== 测试 ==========
    public static void main(String[] args) throws InterruptedException {
        // 基本用法
        GuardedSuspension guard = new GuardedSuspension(0);

        // 等待线程
        Thread t1 = new Thread(() -> {
            System.out.println("t1 等待结果...");
            Object result = guard.get(5000);
            System.out.println("t1 获得结果: " + result);
        }, "t1");

        // 产生结果线程
        Thread t2 = new Thread(() -> {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            System.out.println("t2 产生结果");
            guard.complete("任务完成");
        }, "t2");

        t1.start();
        t2.start();
        t1.join();
        t2.join();

        System.out.println("\n===== 信箱模式测试 =====");
        // 信箱模式测试：3个居民等信，3个邮递员送信
        for (int i = 0; i < 3; i++) {
            new Thread(() -> {
                GuardedSuspension go = createGuardedObject();
                System.out.println("居民 等待信件 id=" + go.getId());
                Object mail = go.get(5000);
                System.out.println("居民 收到信件 id=" + go.getId() + " 内容=" + mail);
            }, "居民" + i).start();
        }

        Thread.sleep(100);

        for (int id : boxes.keySet().stream().toList()) {
            new Thread(() -> {
                GuardedSuspension go = getGuardedObject(id);
                if (go != null) {
                    System.out.println("邮递员 送信 id=" + id);
                    go.complete("信件内容-" + id);
                }
            }, "邮递员" + id).start();
        }
    }
}
