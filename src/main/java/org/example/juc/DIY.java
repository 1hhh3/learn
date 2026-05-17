package org.example.juc;

/**
 * DIY - 手动创建线程的各种方式
 */
public class DIY {

    public static void main(String[] args) throws Exception {
        // 方式1: 继承 Thread
        System.out.println("===== 方式1: 继承Thread =====");
        Thread t1 = new MyThread();
        t1.setName("MyThread");
        t1.start();
        t1.join();

        // 方式2: 实现 Runnable
        System.out.println("\n===== 方式2: Runnable =====");
        Thread t2 = new Thread(new MyRunnable(), "MyRunnable");
        t2.start();
        t2.join();

        // 方式3: Lambda
        System.out.println("\n===== 方式3: Lambda =====");
        Thread t3 = new Thread(() -> {
            System.out.println(Thread.currentThread().getName() + " Lambda方式运行");
        }, "Lambda");
        t3.start();
        t3.join();

        // 方式4: Callable + FutureTask
        System.out.println("\n===== 方式4: Callable + FutureTask =====");
        java.util.concurrent.FutureTask<String> futureTask = new java.util.concurrent.FutureTask<>(() -> {
            System.out.println(Thread.currentThread().getName() + " Callable执行中");
            Thread.sleep(1000);
            return "Callable返回值";
        });
        Thread t4 = new Thread(futureTask, "Callable");
        t4.start();
        System.out.println("FutureTask结果: " + futureTask.get());

        // 线程常用方法
        System.out.println("\n===== 线程常用方法 =====");
        Thread t5 = new Thread(() -> {
            System.out.println("线程名: " + Thread.currentThread().getName());
            System.out.println("线程ID: " + Thread.currentThread().getId());
            System.out.println("线程状态: " + Thread.currentThread().getState());
            System.out.println("是否守护线程: " + Thread.currentThread().isDaemon());
            System.out.println("优先级: " + Thread.currentThread().getPriority());
        }, "InfoThread");
        t5.start();
        t5.join();

        // sleep vs yield
        System.out.println("\n===== sleep vs yield =====");
        System.out.println("sleep: 让出CPU，进入TIMED_WAITING，时间到后重新竞争");
        System.out.println("yield: 让出CPU，进入RUNNABLE，提示调度器可以让其他线程运行");
    }

    static class MyThread extends Thread {
        @Override
        public void run() {
            System.out.println(getName() + " 继承Thread方式运行");
        }
    }

    static class MyRunnable implements Runnable {
        @Override
        public void run() {
            System.out.println(Thread.currentThread().getName() + " 实现Runnable方式运行");
        }
    }
}
