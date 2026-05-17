package org.example.juc.completablefuture;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * CompletableFuture 异步编排示例
 */
public class CompletableFutureDemo {

    public static void main(String[] args) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(3);

        // 1. runAsync 无返回值
        CompletableFuture<Void> f1 = CompletableFuture.runAsync(() -> {
            System.out.println("f1: " + Thread.currentThread().getName() + " 执行无返回值任务");
            sleep(1000);
        }, pool);

        // 2. supplyAsync 有返回值
        CompletableFuture<String> f2 = CompletableFuture.supplyAsync(() -> {
            System.out.println("f2: " + Thread.currentThread().getName() + " 查询商品信息");
            sleep(1000);
            return "iPhone 15";
        }, pool);

        // 3. thenApply 链式处理
        CompletableFuture<String> f3 = f2.thenApplyAsync(product -> {
            System.out.println("f3: 查询 " + product + " 的价格");
            sleep(500);
            return product + " - ¥7999";
        }, pool);

        // 4. thenCombine 合并两个任务的结果
        CompletableFuture<String> priceTask = CompletableFuture.supplyAsync(() -> {
            sleep(800);
            return "¥7999";
        }, pool);

        CompletableFuture<String> discountTask = CompletableFuture.supplyAsync(() -> {
            sleep(600);
            return "95折";
        }, pool);

        CompletableFuture<String> combined = priceTask.thenCombine(discountTask,
                (price, discount) -> "价格: " + price + ", 折扣: " + discount);

        // 5. allOf 等待所有任务完成
        CompletableFuture<Void> allOf = CompletableFuture.allOf(f1, f3, combined);
        allOf.join();

        System.out.println("f3 结果: " + f3.get());
        System.out.println("合并结果: " + combined.get());

        // 6. anyOf 任意一个完成即返回
        CompletableFuture<Object> anyOf = CompletableFuture.anyOf(
                CompletableFuture.supplyAsync(() -> { sleep(300); return "快任务"; }, pool),
                CompletableFuture.supplyAsync(() -> { sleep(1000); return "慢任务"; }, pool)
        );
        System.out.println("anyOf 结果: " + anyOf.get());

        // 7. exceptionally 异常处理
        CompletableFuture<String> f4 = CompletableFuture.supplyAsync(() -> {
            if (true) throw new RuntimeException("模拟异常");
            return "不会到这里";
        }, pool).exceptionally(e -> {
            System.out.println("捕获异常: " + e.getMessage());
            return "默认值";
        });
        System.out.println("f4 结果: " + f4.get());

        // 8. handle 同时处理正常和异常
        CompletableFuture<String> f5 = CompletableFuture.supplyAsync(() -> {
            return "正常结果";
        }, pool).handle((result, ex) -> {
            if (ex != null) return "异常: " + ex.getMessage();
            return "处理后: " + result;
        });
        System.out.println("f5 结果: " + f5.get());

        pool.shutdown();
    }

    private static void sleep(long millis) {
        try {
            TimeUnit.MILLISECONDS.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
