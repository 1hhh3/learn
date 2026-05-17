package org.example.juc.tools;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * CountDownLatch 倒计时器
 * 让一个或多个线程等待其他线程完成操作
 */
public class CountDownLatchDemo {

    public static void main(String[] args) throws InterruptedException {
        // 场景1: 主线程等待所有子线程完成
        System.out.println("===== 场景1: 等待所有玩家加载完成 =====");
        int playerCount = 5;
        CountDownLatch latch = new CountDownLatch(playerCount);

        for (int i = 1; i <= playerCount; i++) {
            int id = i;
            new Thread(() -> {
                try {
                    Thread.sleep((long) (Math.random() * 3000));
                    System.out.println("玩家" + id + " 加载完成");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    latch.countDown();
                }
            }).start();
        }

        latch.await();
        System.out.println("所有玩家加载完成，游戏开始！\n");

        // 场景2: 配合线程池使用
        System.out.println("===== 场景2: 模拟10个微服务健康检查 =====");
        ExecutorService pool = Executors.newFixedThreadPool(3);
        CountDownLatch healthCheck = new CountDownLatch(5);
        String[] services = {"用户服务", "订单服务", "支付服务", "库存服务", "通知服务"};

        for (String service : services) {
            pool.submit(() -> {
                try {
                    Thread.sleep((long) (Math.random() * 2000));
                    System.out.println(service + " 健康检查通过 ✓");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    healthCheck.countDown();
                }
            });
        }

        healthCheck.await();
        System.out.println("所有服务就绪，系统启动完成！");
        pool.shutdown();
    }
}
