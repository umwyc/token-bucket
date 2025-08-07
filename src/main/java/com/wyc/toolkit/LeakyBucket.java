package com.wyc.toolkit;

import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.locks.ReentrantLock;

public class LeakyBucket {
    private final int capacity; // 桶容量
    private final int rate;     // 漏出速率（每秒）
    private final Queue<Long> queue;  // 存储请求时间
    private long lastLeakTime;        // 上次漏出时间
    private final ReentrantLock lock = new ReentrantLock();

    public LeakyBucket(int capacity, int rate) {
        this.capacity = capacity;
        this.rate = rate;
        this.queue = new LinkedList<>();
        this.lastLeakTime = System.currentTimeMillis();
    }

    public boolean tryAcquire() {
        lock.lock();
        try {
            long now = System.currentTimeMillis();
            long interval = (now - lastLeakTime) / 1000 * rate; // 计算可漏出请求数
            while (!queue.isEmpty() && interval > 0) {
                queue.poll(); // 漏出请求
                interval--;
                lastLeakTime = now; // 更新漏出时间
            }

            if (queue.size() < capacity) {
                queue.offer(now); // 加入新请求
                return true; // 允许通过
            }
            return false; // 桶满，拒绝
        } finally {
            lock.unlock();
        }
    }

    public static void main(String[] args) throws InterruptedException {
        LeakyBucket bucket = new LeakyBucket(10, 5); // 容量10，速率5/秒
        Runnable task = () -> {
            if (bucket.tryAcquire()) {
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