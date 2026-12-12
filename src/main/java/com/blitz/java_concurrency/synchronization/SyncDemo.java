package com.blitz.java_concurrency.synchronization;

import java.util.List;
import java.util.ArrayList;

public class SyncDemo {
  // lock-object
  private Object LOCK;
  // shared-resource for non-volatile counter
  private final List<Integer> container1;
  // shared-resource for volatile counter
  private final List<Integer> container2;
  private int counter1;
  private volatile int counter2;
  private int capacity;
  private volatile boolean isRunning;
  
  private SyncDemo() {
    LOCK = new Object();
    counter1 = 0;
    counter2 = 0;
    container1 = new ArrayList<Integer>();
    container2 = new ArrayList<Integer>();
    capacity = 5;
    isRunning = true;
  }

  public void setIsRunning(boolean isRunning) {
    this.isRunning = isRunning;
  }

  private void produce() {
    synchronized(LOCK) {
      while(isRunning) {
        if(container1.size() < capacity) {
          try {
            LOCK.notify();
            Thread.sleep(1000);
          } catch(Exception exc) {
            System.out.println("error caught at " + Thread.currentThread().getName() + ": " + exc.getMessage());
          }
          System.out.println("produced: " + (++counter1));
          container1.add(counter1);
        }

        if(container2.size() < capacity) {
          System.out.println("produced: " + (++counter2));
          container2.add(counter2);
          try {
            Thread.sleep(1000);
          } catch(Exception exc) {
            System.out.println("error caught at " + Thread.currentThread().getName() + ": " + exc.getMessage());
          }
        }

        if(container1.size() == capacity && container2.size() == capacity) {
          try {
            LOCK.wait();
            Thread.sleep(1000);
          } catch(Exception exc) {
            System.out.println("error caught at " + Thread.currentThread().getName() + ": " + exc.getMessage());
          }
          System.out.println("container full, waiting for consumer");
        }
      }
    }
  }

  private void consume() {
    synchronized(LOCK) {
      while(isRunning) {
        if(!container1.isEmpty()) {
          LOCK.notify();
          System.out.println("consumed: " + container1.removeFirst());
          try {
            Thread.sleep(1000);
          } catch(Exception exc) {
            System.out.println("error caught at " + Thread.currentThread().getName() + ": " + exc.getMessage());
          }
        }
       
        if(!container2.isEmpty()) {
          System.out.println("consumed: " + container2.removeFirst());
          try {
            Thread.sleep(1000);
          } catch(Exception exc) {
            System.out.println("error caught at " + Thread.currentThread().getName() + ": " + exc.getMessage());
          }
        }
        
        if(container1.isEmpty() && container2.isEmpty()) {
          try {
            LOCK.wait();
            Thread.sleep(1000);
          } catch(Exception exc) {
            System.out.println("error caught at " + Thread.currentThread().getName() + ": " + exc.getMessage());
          }
          System.out.println("container empty, waiting for producer");
        }
      }
    }
  }

  public static void main(String[] args) {
    SyncDemo demo = new SyncDemo();
    Thread producer = new Thread(new Runnable() {
      @Override
      public void run() {
        demo.produce();
      }
    }, "producer-thread");

    Thread consumer = new Thread(()->{
      demo.consume();
    }, "consumer-thread");

    producer.start();
    consumer.start();

    try {
      Thread.sleep(15000);
    } catch(InterruptedException exc) {
      System.out.println("interrupted: " + exc.getMessage());
    } catch(Exception exc) {
      System.out.println("exception caught: " + exc.getMessage());
    }

    demo.setIsRunning(false);
  }
}
