package org.example.juc.tools;

import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CyclicBarrier;

/**
 * CyclicBarrier 循环栅栏
 * 让一组线程到达一个屏障时被阻塞，直到最后一个线程到达屏障，所有线程才继续执行
 * 与CountDownLatch区别：可重复使用
 */
public class CyclicBarrierDemo {

    public static void main(String[] args) {
        // 场景: 模拟赛跑，所有选手准备好才起跑
        int runnerCount = 4;
        CyclicBarrier barrier = new CyclicBarrier(runnerCount, () -> {
            System.out.println(">>> 所有选手已就位，比赛开始！ <<<");
        });

        for (int i = 1; i <= runnerCount; i++) {
            int id = i;
            new Thread(() -> {
                try {
                    // 第一轮
                    Thread.sleep((long) (Math.random() * 2000));
                    System.out.println("选手" + id + " 第1轮准备就绪");
                    barrier.await();
                    System.out.println("选手" + id + " 第1轮完成");

                    // 第二轮（CyclicBarrier可重用）
                    Thread.sleep((long) (Math.random() * 2000));
                    System.out.println("选手" + id + " 第2轮准备就绪");
                    barrier.await();
                    System.out.println("选手" + id + " 第2轮完成");

                } catch (InterruptedException | BrokenBarrierException e) {
                    e.printStackTrace();
                }
            }, "Runner-" + id).start();
        }
    }
}
