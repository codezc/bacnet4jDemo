package com.example.bacnetdemo.bacne;

import java.util.LinkedList;
import java.util.Queue;

/**
 * author : www.xczhong.cn [zhongchao]
 * time   : 2026/3/5 15:13
 * desc   : 线程安全的队列容器，用于存储和管理BACnetDataObject对象，提供push和pop操作
 * since  : 0.1
 * -
 */
public class Container {
    private final Queue<BACnetDataObject> queue;

    public Container() {
        this.queue = new LinkedList<>();
    }

    public void push(BACnetDataObject object) {
        synchronized (this) {
            queue.offer(object);
        }
    }

    public BACnetDataObject pop() {
        synchronized (this) {
            return queue.poll();
        }
    }
}