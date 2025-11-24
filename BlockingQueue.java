package com.pm;

import java.util.Queue;
import java.util.concurrent.ArrayBlockingQueue;

public class BlockingQueue<T> {
    public static void main(String[] args) {
        BlockingQueue<Integer> blockingQueue = new BlockingQueue(10);
        blockingQueue.add(5);
        blockingQueue.add(10);
        blockingQueue.add(15);
        blockingQueue.add(20);
        blockingQueue.add(25);
        blockingQueue.add(30);


        Thread producer = new Thread(() -> {
            int i = 5;

            while (true) {
                blockingQueue.add(i * 2);
                i += 5;
                try {
                    Thread.sleep(500);
                } catch (Exception e) {
                }
            }
        });

        Thread consumer = new Thread(() -> {
            while (true) {
                Integer item = blockingQueue.remove();
                System.out.println("Removed:" + item);
            }
        });


        producer.start();
        consumer.start();


//        blockingQueue.print();
    }

    final Queue<T> queue;
    int capacity;

    public BlockingQueue(int capacity) {
        this.capacity = capacity;
        queue = new ArrayBlockingQueue<>(capacity);
    }

    public boolean add(T element) {
        synchronized (queue) {
            while (queue.size() == capacity) {
                try {
                    System.out.println("Queue is full. Please wait until item removed.");
                    queue.wait();
                    // wait until some item removed from the queue
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }


            queue.add(element);
            // After added item to the queue, Notify other threads
            // Wakes up the consumer thread
            queue.notifyAll();

            return true;
        }
    }

    public T remove() {
        synchronized (queue) {
            while (queue.isEmpty()) {
                try {
                    queue.wait();
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }

            T element = queue.poll();
            // Wakes up the producer
            queue.notifyAll();
            return element;
        }
    }

    public void print() {
        for (T val : queue) {
            System.out.print(val + " ");
        }
    }
}
