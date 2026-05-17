package org.example.juc.atomic;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicIntegerArray;
import java.util.concurrent.atomic.AtomicIntegerFieldUpdater;
import java.util.concurrent.atomic.LongAdder;

/**
 * 原子类示例
 * AtomicInteger / AtomicIntegerArray / LongAdder / FieldUpdater
 */
public class AtomicDemo {

    public static void main(String[] args) throws InterruptedException {
        // 1. AtomicInteger 基本操作
        System.out.println("===== AtomicInteger =====");
        AtomicInteger ai = new AtomicInteger(0);

        System.out.println("初始值: " + ai.get());
        System.out.println("getAndIncrement: " + ai.getAndIncrement()); // 0, 之后变1
        System.out.println("incrementAndGet: " + ai.incrementAndGet()); // 2
        System.out.println("getAndAdd(5): " + ai.getAndAdd(5));        // 2, 之后变7
        System.out.println("addAndGet(3): " + ai.addAndGet(3));        // 10

        // CAS 操作
        boolean success = ai.compareAndSet(10, 20);
        System.out.println("CAS(10->20): " + success + ", 当前值: " + ai.get());

        // updateAndGet
        int result = ai.updateAndGet(x -> x * 2);
        System.out.println("updateAndGet(*2): " + result);

        // 2. 多线程安全测试
        System.out.println("\n===== 多线程安全测试 =====");
        AtomicInteger counter = new AtomicInteger(0);
        Thread[] threads = new Thread[10];
        for (int i = 0; i < 10; i++) {
            threads[i] = new Thread(() -> {
                for (int j = 0; j < 1000; j++) {
                    counter.incrementAndGet();
                }
            });
            threads[i].start();
        }
        for (Thread t : threads) t.join();
        System.out.println("counter = " + counter.get() + " (预期 10000)");

        // 3. AtomicIntegerArray
        System.out.println("\n===== AtomicIntegerArray =====");
        AtomicIntegerArray arr = new AtomicIntegerArray(5);
        arr.set(0, 100);
        arr.getAndAdd(1, 50);
        arr.incrementAndGet(2);
        System.out.println("arr[0]=" + arr.get(0) + " arr[1]=" + arr.get(1) + " arr[2]=" + arr.get(2));

        // 4. LongAdder (高并发下性能更好)
        System.out.println("\n===== LongAdder =====");
        LongAdder adder = new LongAdder();
        for (int i = 0; i < 10; i++) {
            threads[i] = new Thread(() -> {
                for (int j = 0; j < 1000; j++) {
                    adder.increment();
                }
            });
            threads[i].start();
        }
        for (Thread t : threads) t.join();
        System.out.println("LongAdder sum = " + adder.sum() + " (预期 10000)");

        // 5. AtomicIntegerFieldUpdater
        System.out.println("\n===== AtomicIntegerFieldUpdater =====");
        Student student = new Student("张三", 18);
        AtomicIntegerFieldUpdater<Student> updater =
                AtomicIntegerFieldUpdater.newUpdater(Student.class, "age");
        updater.compareAndSet(student, 18, 20);
        System.out.println("更新后年龄: " + student.age);
    }

    static class Student {
        String name;
        volatile int age;

        Student(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }
}
