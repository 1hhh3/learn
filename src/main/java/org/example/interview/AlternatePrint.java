package org.example.interview;

import java.util.concurrent.Semaphore;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

/**
 * 面试变种：多种方式实现交替打印
 */
public class AlternatePrint {

    // ===== 方法1: Semaphore 实现交替打印 1~100 =====
    static void semaphoreAlternate() throws InterruptedException {
        Semaphore oddSem = new Semaphore(1);
        Semaphore evenSem = new Semaphore(0);

        Thread odd = new Thread(() -> {
            for (int i = 1; i <= 20; i += 2) {
                try {
                    oddSem.acquire();
                    System.out.print(i + " ");
                    evenSem.release();
                } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            }
        });

        Thread even = new Thread(() -> {
            for (int i = 2; i <= 20; i += 2) {
                try {
                    evenSem.acquire();
                    System.out.print(i + " ");
                    oddSem.release();
                } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            }
        });

        odd.start(); even.start();
        odd.join(); even.join();
    }

    // ===== 方法2: 3个线程交替打印 FizzBuzz =====
    static void fizzBuzz() throws InterruptedException {
        int n = 15;
        ReentrantLock lock = new ReentrantLock();
        Condition fizzCond = lock.newCondition();
        Condition buzzCond = lock.newCondition();
        Condition fizzBuzzCond = lock.newCondition();
        Condition numCond = lock.newCondition();
        int[] current = {1};

        Thread fizz = new Thread(() -> {
            while (true) {
                lock.lock();
                try {
                    while (current[0] <= n && !(current[0] % 3 == 0 && current[0] % 5 != 0))
                        fizzCond.await();
                    if (current[0] > n) break;
                    System.out.print("Fizz ");
                    current[0]++;
                    signalNext(current[0], n, fizzCond, buzzCond, fizzBuzzCond, numCond);
                } catch (InterruptedException e) { return; } finally { lock.unlock(); }
            }
        });

        Thread buzz = new Thread(() -> {
            while (true) {
                lock.lock();
                try {
                    while (current[0] <= n && !(current[0] % 5 == 0 && current[0] % 3 != 0))
                        buzzCond.await();
                    if (current[0] > n) break;
                    System.out.print("Buzz ");
                    current[0]++;
                    signalNext(current[0], n, fizzCond, buzzCond, fizzBuzzCond, numCond);
                } catch (InterruptedException e) { return; } finally { lock.unlock(); }
            }
        });

        Thread fizzBuzzThread = new Thread(() -> {
            while (true) {
                lock.lock();
                try {
                    while (current[0] <= n && !(current[0] % 15 == 0))
                        fizzBuzzCond.await();
                    if (current[0] > n) break;
                    System.out.print("FizzBuzz ");
                    current[0]++;
                    signalNext(current[0], n, fizzCond, buzzCond, fizzBuzzCond, numCond);
                } catch (InterruptedException e) { return; } finally { lock.unlock(); }
            }
        });

        Thread number = new Thread(() -> {
            while (true) {
                lock.lock();
                try {
                    while (current[0] <= n && (current[0] % 3 == 0 || current[0] % 5 == 0))
                        numCond.await();
                    if (current[0] > n) break;
                    System.out.print(current[0] + " ");
                    current[0]++;
                    signalNext(current[0], n, fizzCond, buzzCond, fizzBuzzCond, numCond);
                } catch (InterruptedException e) { return; } finally { lock.unlock(); }
            }
        });

        fizz.start(); buzz.start(); fizzBuzzThread.start(); number.start();
        fizz.join(); buzz.join(); fizzBuzzThread.join(); number.join();
    }

    private static void signalNext(int num, int n, Condition fizz, Condition buzz, Condition fizzBuzz, Condition numCond) {
        if (num > n) { fizz.signalAll(); buzz.signalAll(); fizzBuzz.signalAll(); numCond.signalAll(); return; }
        if (num % 15 == 0) fizzBuzz.signal();
        else if (num % 3 == 0) fizz.signal();
        else if (num % 5 == 0) buzz.signal();
        else numCond.signal();
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("===== Semaphore交替打印 =====");
        semaphoreAlternate();

        System.out.println("\n\n===== FizzBuzz =====");
        fizzBuzz();
        System.out.println();
    }
}
