package com.wyc.toolkit;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;

public class TokenBucket {
    private final int capacity; // 桶容量
    private final int rate;     // 令牌生成速率（每秒）
    private final AtomicInteger tokens; // 当前令牌数
    private long lastTime;       // 上次生成令牌时间
    private final ReentrantLock lock = new ReentrantLock();

    public TokenBucket(int capacity, int rate) {
        this.capacity = capacity;
        this.rate = rate;
        this.tokens = new AtomicInteger(0);
        this.lastTime = System.currentTimeMillis();
    }

    public boolean tryAcquire() {
        lock.lock();
        try {
            long now = System.currentTimeMillis();
            int newTokens = (int) ((now - lastTime) / 1000 * rate); // 计算新增令牌
            System.out.println("newTokens: " + newTokens);
            int currentTokens = Math.min(capacity, tokens.get() + newTokens); // 更新令牌数
            tokens.set(currentTokens);
            lastTime = now;

            if (tokens.get() > 0) {
                tokens.decrementAndGet();
                return true; // 允许通过
            }
            return false; // 拒绝
        } finally {
            lock.unlock();
        }
    }

    public static void main(String[] args) throws InterruptedException {
        TokenBucket bucket = new TokenBucket(20, 10);
        Runnable task = () -> {
            if (bucket.tryAcquire()) {
                System.out.println("Request allowed by " + Thread.currentThread().getName());
            } else {
                System.out.println("Request rejected by " + Thread.currentThread().getName());
            }
        };

        Thread t1 = new Thread(task, "Thread-1");
        Thread t2 = new Thread(task, "Thread-2");
        t1.start();
        Thread.sleep(1000);
        t2.start();
        t1.join();
        t2.join();
    }
}