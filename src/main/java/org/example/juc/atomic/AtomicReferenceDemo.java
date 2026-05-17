package org.example.juc.atomic;

import java.util.concurrent.atomic.AtomicMarkableReference;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.atomic.AtomicStampedReference;

/**
 * 原子引用类型示例
 * AtomicReference / AtomicStampedReference / AtomicMarkableReference
 */
public class AtomicReferenceDemo {

    public static void main(String[] args) throws InterruptedException {
        // 1. AtomicReference - 基本原子引用
        System.out.println("===== AtomicReference =====");
        AtomicReference<String> ref = new AtomicReference<>("A");
        System.out.println("初始值: " + ref.get());

        boolean success = ref.compareAndSet("A", "B");
        System.out.println("CAS(A->B): " + success + ", 当前: " + ref.get());

        success = ref.compareAndSet("A", "C");
        System.out.println("CAS(A->C): " + success + ", 当前: " + ref.get());

        // 2. ABA问题演示
        System.out.println("\n===== ABA问题 =====");
        AtomicReference<String> abaRef = new AtomicReference<>("A");

        Thread t1 = new Thread(() -> {
            String prev = abaRef.get();
            System.out.println("t1 读取: " + prev);
            try { Thread.sleep(1000); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            // 此时 t2 已经将 A->B->A，但 t1 不知道
            boolean cas = abaRef.compareAndSet(prev, "C");
            System.out.println("t1 CAS(A->C): " + cas + " (存在ABA问题!)");
        }, "t1");

        Thread t2 = new Thread(() -> {
            try { Thread.sleep(200); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            abaRef.compareAndSet("A", "B");
            System.out.println("t2 A->B: " + abaRef.get());
            abaRef.compareAndSet("B", "A");
            System.out.println("t2 B->A: " + abaRef.get());
        }, "t2");

        t1.start();
        t2.start();
        t1.join();
        t2.join();

        // 3. AtomicStampedReference - 解决ABA问题（版本号）
        System.out.println("\n===== AtomicStampedReference 解决ABA =====");
        AtomicStampedReference<String> stampedRef = new AtomicStampedReference<>("A", 0);

        Thread t3 = new Thread(() -> {
            int stamp = stampedRef.getStamp();
            String value = stampedRef.getReference();
            System.out.println("t3 读取: " + value + " 版本: " + stamp);
            try { Thread.sleep(1000); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            boolean cas = stampedRef.compareAndSet(value, "C", stamp, stamp + 1);
            System.out.println("t3 CAS(A->C): " + cas + " (使用版本号检测ABA)");
        }, "t3");

        Thread t4 = new Thread(() -> {
            try { Thread.sleep(200); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            int stamp = stampedRef.getStamp();
            stampedRef.compareAndSet("A", "B", stamp, stamp + 1);
            System.out.println("t4 A->B 版本: " + stampedRef.getStamp());
            stamp = stampedRef.getStamp();
            stampedRef.compareAndSet("B", "A", stamp, stamp + 1);
            System.out.println("t4 B->A 版本: " + stampedRef.getStamp());
        }, "t4");

        t3.start();
        t4.start();
        t3.join();
        t4.join();

        // 4. AtomicMarkableReference - 只关心是否被改过
        System.out.println("\n===== AtomicMarkableReference =====");
        AtomicMarkableReference<String> markableRef = new AtomicMarkableReference<>("初始值", false);
        System.out.println("值: " + markableRef.getReference() + " 标记: " + markableRef.isMarked());

        markableRef.compareAndSet("初始值", "新值", false, true);
        System.out.println("值: " + markableRef.getReference() + " 标记: " + markableRef.isMarked());
    }
}
