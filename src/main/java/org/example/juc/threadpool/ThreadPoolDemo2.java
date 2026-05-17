package org.example.juc.threadpool;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

/**
 * 手写线程池（自定义实现）
 */
public class ThreadPoolDemo2 {

    // ========== 阻塞队列 ==========
    static class BlockingQueue<T> {
        private final Deque<T> queue = new ArrayDeque<>();
        private final int capacity;
        private final ReentrantLock lock = new ReentrantLock();
        private final Condition fullWait = lock.newCondition();
        private final Condition emptyWait = lock.newCondition();

        public BlockingQueue(int capacity) {
            this.capacity = capacity;
        }

        // 阻塞获取
        public T take() {
            lock.lock();
            try {
                while (queue.isEmpty()) {
                    try { emptyWait.await(); } catch (InterruptedException e) { Thread.currentThread().interrupt(); return null; }
                }
                T t = queue.removeFirst();
                fullWait.signal();
                return t;
            } finally {
                lock.unlock();
            }
        }

        // 带超时的获取
        public T poll(long timeout, TimeUnit unit) {
            lock.lock();
            try {
                long nanos = unit.toNanos(timeout);
                while (queue.isEmpty()) {
                    if (nanos <= 0) return null;
                    try { nanos = emptyWait.awaitNanos(nanos); } catch (InterruptedException e) { Thread.currentThread().interrupt(); return null; }
                }
                T t = queue.removeFirst();
                fullWait.signal();
                return t;
            } finally {
                lock.unlock();
            }
        }

        // 阻塞添加
        public void put(T element) {
            lock.lock();
            try {
                while (queue.size() >= capacity) {
                    try { fullWait.await(); } catch (InterruptedException e) { Thread.currentThread().interrupt(); return; }
                }
                queue.addLast(element);
                emptyWait.signal();
            } finally {
                lock.unlock();
            }
        }

        public int size() {
            lock.lock();
            try { return queue.size(); } finally { lock.unlock(); }
        }
    }

    // ========== 线程池 ==========
    static class MyThreadPool {
        private final BlockingQueue<Runnable> taskQueue;
        private final int coreSize;
        private final long timeout;
        private final TimeUnit timeUnit;
        private final java.util.HashSet<Worker> workers = new java.util.HashSet<>();

        public MyThreadPool(int coreSize, long timeout, TimeUnit timeUnit, int queueCapacity) {
            this.coreSize = coreSize;
            this.timeout = timeout;
            this.timeUnit = timeUnit;
            this.taskQueue = new BlockingQueue<>(queueCapacity);
        }

        public void execute(Runnable task) {
            synchronized (workers) {
                if (workers.size() < coreSize) {
                    Worker worker = new Worker(task);
                    workers.add(worker);
                    worker.start();
                } else {
                    taskQueue.put(task);
                }
            }
        }

        class Worker extends Thread {
            private Runnable task;

            Worker(Runnable task) {
                this.task = task;
            }

            @Override
            public void run() {
                while (task != null || (task = taskQueue.poll(timeout, timeUnit)) != null) {
                    try {
                        task.run();
                    } finally {
                        task = null;
                    }
                }
                synchronized (workers) {
                    workers.remove(this);
                    System.out.println(Thread.currentThread().getName() + " 线程超时退出");
                }
            }
        }
    }

    // ========== 测试 ==========
    public static void main(String[] args) {
        MyThreadPool pool = new MyThreadPool(2, 3, TimeUnit.SECONDS, 5);

        for (int i = 0; i < 8; i++) {
            int id = i;
            pool.execute(() -> {
                System.out.println(Thread.currentThread().getName() + " 执行任务" + id);
                try { Thread.sleep(500); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            });
        }
    }
}
