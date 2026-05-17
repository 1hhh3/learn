package org.example.interview;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedTransferQueue;
import java.util.concurrent.TransferQueue;

/**
 * 面试变种：生产者消费者的多种实现
 */
public class ProducerConsumerVariant {

    // ===== 方法1: BlockingQueue =====
    static void blockingQueueVersion() throws InterruptedException {
        System.out.println("===== BlockingQueue实现 =====");
        BlockingQueue<String> queue = new ArrayBlockingQueue<>(5);

        // 生产者
        Thread producer = new Thread(() -> {
            for (int i = 1; i <= 10; i++) {
                try {
                    String item = "商品" + i;
                    queue.put(item);
                    System.out.println("生产: " + item + " 队列: " + queue.size());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }, "Producer");

        // 消费者
        Thread consumer = new Thread(() -> {
            for (int i = 0; i < 10; i++) {
                try {
                    String item = queue.take();
                    System.out.println("消费: " + item + " 队列: " + queue.size());
                    Thread.sleep(200);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }, "Consumer");

        producer.start();
        consumer.start();
        producer.join();
        consumer.join();
    }

    // ===== 方法2: TransferQueue（直接传递） =====
    static void transferQueueVersion() throws InterruptedException {
        System.out.println("\n===== TransferQueue实现（同步传递） =====");
        TransferQueue<String> queue = new LinkedTransferQueue<>();

        Thread producer = new Thread(() -> {
            for (int i = 1; i <= 5; i++) {
                try {
                    String item = "商品" + i;
                    System.out.println("生产者等待消费者接收: " + item);
                    queue.transfer(item); // 阻塞直到消费者接收
                    System.out.println("商品已被消费者接收: " + item);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        });

        Thread consumer = new Thread(() -> {
            for (int i = 0; i < 5; i++) {
                try {
                    Thread.sleep(500);
                    String item = queue.take();
                    System.out.println("消费者接收: " + item);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        });

        producer.start();
        consumer.start();
        producer.join();
        consumer.join();
    }

    // ===== 方法3: wait/notify + 有界缓冲区 =====
    static void waitNotifyVersion() throws InterruptedException {
        System.out.println("\n===== wait/notify + 有界缓冲区 =====");
        int[] buffer = new int[3];
        int[] count = {0};
        Object lock = new Object();

        Thread producer = new Thread(() -> {
            for (int i = 1; i <= 8; i++) {
                synchronized (lock) {
                    while (count[0] == buffer.length) {
                        try { lock.wait(); } catch (InterruptedException e) { return; }
                    }
                    buffer[count[0]++] = i;
                    System.out.println("生产: " + i + " 缓冲区: " + count[0] + "/" + buffer.length);
                    lock.notifyAll();
                }
            }
        });

        Thread consumer = new Thread(() -> {
            for (int i = 0; i < 8; i++) {
                synchronized (lock) {
                    while (count[0] == 0) {
                        try { lock.wait(); } catch (InterruptedException e) { return; }
                    }
                    int item = buffer[--count[0]];
                    System.out.println("消费: " + item + " 缓冲区: " + count[0] + "/" + buffer.length);
                    lock.notifyAll();
                }
                try { Thread.sleep(100); } catch (InterruptedException e) { return; }
            }
        });

        producer.start();
        consumer.start();
        producer.join();
        consumer.join();
    }

    public static void main(String[] args) throws InterruptedException {
        blockingQueueVersion();
        transferQueueVersion();
        waitNotifyVersion();
    }
}
