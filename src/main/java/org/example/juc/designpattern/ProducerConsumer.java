package org.example.juc.designpattern;

import java.util.LinkedList;

/**
 * 生产者消费者模式
 * 使用 wait/notify 实现消息队列
 */
public class ProducerConsumer {

    // 消息队列
    static class MessageQueue {
        private final LinkedList<String> queue = new LinkedList<>();
        private final int capacity;

        public MessageQueue(int capacity) {
            this.capacity = capacity;
        }

        // 生产消息
        public synchronized void put(String message) throws InterruptedException {
            while (queue.size() >= capacity) {
                System.out.println(Thread.currentThread().getName() + " 队列已满，等待消费...");
                this.wait();
            }
            queue.addLast(message);
            System.out.println(Thread.currentThread().getName() + " 生产: " + message + " 队列大小: " + queue.size());
            this.notifyAll();
        }

        // 消费消息
        public synchronized String take() throws InterruptedException {
            while (queue.isEmpty()) {
                System.out.println(Thread.currentThread().getName() + " 队列为空，等待生产...");
                this.wait();
            }
            String message = queue.removeFirst();
            System.out.println(Thread.currentThread().getName() + " 消费: " + message + " 队列大小: " + queue.size());
            this.notifyAll();
            return message;
        }

        public synchronized int size() {
            return queue.size();
        }
    }

    public static void main(String[] args) throws InterruptedException {
        MessageQueue queue = new MessageQueue(3);

        // 3个生产者
        for (int i = 0; i < 3; i++) {
            int id = i;
            new Thread(() -> {
                for (int j = 0; j < 5; j++) {
                    try {
                        queue.put("消息-" + id + "-" + j);
                        Thread.sleep(100);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
            }, "生产者" + i).start();
        }

        // 2个消费者
        for (int i = 0; i < 2; i++) {
            new Thread(() -> {
                for (int j = 0; j < 7; j++) {
                    try {
                        queue.take();
                        Thread.sleep(200);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
            }, "消费者" + i).start();
        }
    }
}
