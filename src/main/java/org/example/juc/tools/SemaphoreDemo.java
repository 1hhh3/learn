package org.example.juc.tools;

import java.util.concurrent.Semaphore;

/**
 * Semaphore 信号量
 * 控制同时访问特定资源的线程数量，常用于限流
 */
public class SemaphoreDemo {

    public static void main(String[] args) {
        // 场景: 停车场有3个车位，10辆车要停
        int parkingSpaces = 3;
        Semaphore semaphore = new Semaphore(parkingSpaces);

        for (int i = 1; i <= 10; i++) {
            int carId = i;
            new Thread(() -> {
                try {
                    System.out.println("车辆" + carId + " 等待进入停车场...");
                    semaphore.acquire(); // 获取许可
                    System.out.println("车辆" + carId + " 进入停车场 (剩余车位: " + semaphore.availablePermits() + ")");
                    Thread.sleep((long) (Math.random() * 3000)); // 模拟停车
                    System.out.println("车辆" + carId + " 离开停车场");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    semaphore.release(); // 释放许可
                }
            }, "Car-" + carId).start();
        }
    }
}
