package org.example.interview;

import java.lang.management.ManagementFactory;
import java.lang.management.ThreadInfo;
import java.lang.management.ThreadMXBean;

/**
 * 面试变种：死锁演示与检测
 */
public class DeadLockDetection {

    private static final Object lockA = new Object();
    private static final Object lockB = new Object();

    public static void main(String[] args) throws InterruptedException {
        // 制造死锁
        Thread t1 = new Thread(() -> {
            synchronized (lockA) {
                System.out.println("t1 获得 lockA");
                try { Thread.sleep(100); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                System.out.println("t1 尝试获取 lockB...");
                synchronized (lockB) {
                    System.out.println("t1 获得 lockB");
                }
            }
        }, "Thread-A");

        Thread t2 = new Thread(() -> {
            synchronized (lockB) {
                System.out.println("t2 获得 lockB");
                try { Thread.sleep(100); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                System.out.println("t2 尝试获取 lockA...");
                synchronized (lockA) {
                    System.out.println("t2 获得 lockA");
                }
            }
        }, "Thread-B");

        t1.start();
        t2.start();

        // 等待一段时间后检测死锁
        Thread.sleep(2000);

        System.out.println("\n===== 死锁检测 =====");
        detectDeadlock();

        // 由于死锁，程序不会正常结束
        System.out.println("\n提示: 程序因死锁不会自动结束，请使用 Ctrl+C 终止");
        System.out.println("也可以使用 jstack <pid> 命令查看线程状态");
        System.out.println("当前进程PID: " + ProcessHandle.current().pid());
    }

    /**
     * 使用 ThreadMXBean 检测死锁
     */
    private static void detectDeadlock() {
        ThreadMXBean bean = ManagementFactory.getThreadMXBean();
        long[] deadlockedThreads = bean.findDeadlockedThreads();

        if (deadlockedThreads != null) {
            System.out.println("检测到死锁！涉及 " + deadlockedThreads.length + " 个线程:");
            ThreadInfo[] infos = bean.getThreadInfo(deadlockedThreads, true, true);
            for (ThreadInfo info : infos) {
                System.out.println("\n线程: " + info.getThreadName());
                System.out.println("  状态: " + info.getThreadState());
                System.out.println("  等待锁: " + info.getLockName());
                System.out.println("  持有者: " + info.getLockOwnerName());
            }
        } else {
            System.out.println("未检测到死锁");
        }

        // 强制退出避免程序悬挂
        System.exit(0);
    }
}
