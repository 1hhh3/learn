package org.example.juc;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 线程安全集合测试
 */
public class Test2 {

    public static void main(String[] args) throws InterruptedException {
        // 1. 线程不安全的 ArrayList
        System.out.println("===== ArrayList 线程不安全 =====");
        List<Integer> unsafeList = new ArrayList<>();
        Thread[] threads = new Thread[10];
        for (int i = 0; i < 10; i++) {
            threads[i] = new Thread(() -> {
                for (int j = 0; j < 100; j++) {
                    unsafeList.add(j);
                }
            });
            threads[i].start();
        }
        for (Thread t : threads) t.join();
        System.out.println("ArrayList size: " + unsafeList.size() + " (预期1000, 可能异常或不等)");

        // 2. Collections.synchronizedList
        System.out.println("\n===== synchronizedList =====");
        List<Integer> syncList = Collections.synchronizedList(new ArrayList<>());
        for (int i = 0; i < 10; i++) {
            threads[i] = new Thread(() -> {
                for (int j = 0; j < 100; j++) {
                    syncList.add(j);
                }
            });
            threads[i].start();
        }
        for (Thread t : threads) t.join();
        System.out.println("synchronizedList size: " + syncList.size() + " (预期1000)");

        // 3. CopyOnWriteArrayList
        System.out.println("\n===== CopyOnWriteArrayList =====");
        CopyOnWriteArrayList<Integer> cowList = new CopyOnWriteArrayList<>();
        for (int i = 0; i < 10; i++) {
            threads[i] = new Thread(() -> {
                for (int j = 0; j < 100; j++) {
                    cowList.add(j);
                }
            });
            threads[i].start();
        }
        for (Thread t : threads) t.join();
        System.out.println("CopyOnWriteArrayList size: " + cowList.size() + " (预期1000)");

        // 4. ConcurrentHashMap
        System.out.println("\n===== ConcurrentHashMap =====");
        ConcurrentHashMap<String, Integer> map = new ConcurrentHashMap<>();
        for (int i = 0; i < 10; i++) {
            int id = i;
            threads[i] = new Thread(() -> {
                for (int j = 0; j < 100; j++) {
                    map.put("key-" + id + "-" + j, j);
                }
            });
            threads[i].start();
        }
        for (Thread t : threads) t.join();
        System.out.println("ConcurrentHashMap size: " + map.size() + " (预期1000)");

        // 原子操作
        map.putIfAbsent("counter", 0);
        for (int i = 0; i < 10; i++) {
            threads[i] = new Thread(() -> {
                for (int j = 0; j < 100; j++) {
                    map.compute("counter", (k, v) -> v + 1);
                }
            });
            threads[i].start();
        }
        for (Thread t : threads) t.join();
        System.out.println("ConcurrentHashMap counter: " + map.get("counter") + " (预期1000)");
    }
}
