package com.wyc.toolkit;

import com.google.common.util.concurrent.RateLimiter;

import java.util.concurrent.TimeUnit;

public class GuavaRateLimiter {

    private static final RateLimiter rateLimiter = RateLimiter.create(5.0); // 每秒5个请求

    public static boolean tryAcquire() {
        return rateLimiter.tryAcquire(500, TimeUnit.MILLISECONDS); // 500ms超时
    }

    public static void main(String[] args) throws InterruptedException {
        Runnable task = () -> {
            if (tryAcquire()) {
                System.out.println(Thread.currentThread().getName() + " allowed at " + System.currentTimeMillis());
            } else {
                System.out.println(Thread.currentThread().getName() + " rejected at " + System.currentTimeMillis());
            }
        };

        // 模拟高并发
        Thread[] threads = new Thread[20];
        for (int i = 0; i < 20; i++) {
            threads[i] = new Thread(task, "Thread-" + i);
            threads[i].start();
        }
        for (Thread thread : threads) {
            thread.join();
        }
    }
}
