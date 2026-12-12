package com.blitz.java_concurrency.executor_service;

import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;

public class FixedThreadExecutorProdConsDemo {
  private volatile int counter;
  private final List<Integer> container;
  private final int capacity;
  private volatile boolean canRun;
  
  public FixedThreadExecutorProdConsDemo() {
    counter = 0;
    container = new ArrayList<Integer>();
    capacity = 3;
    canRun = true;
  }

  public void setCanRun(boolean canRun) {
    this.canRun = canRun;
  }

  private void produce() throws InterruptedException {
    while(container.size() <= capacity && canRun) {
      System.out.println("produced: " + ++counter);
      container.add(counter);
      Thread.sleep(1000);
    }
  }

  private void consume() throws InterruptedException {
    while(container.size() > 0 && canRun) {
      System.out.println("consumed: " + container.removeFirst());
      Thread.sleep(1000);
    }
  }

  public static void main(String[] args) {
    try(ExecutorService service = Executors.newFixedThreadPool(2)) {
      FixedThreadExecutorProdConsDemo demo = new FixedThreadExecutorProdConsDemo();
      ProducerRunnable producer = new ProducerRunnable(demo);
      Runnable consumer = () -> {
        System.out.println("starting producer");
        Thread.sleep(250);
        demo.consume();
      };
      service.execute(producer);
      service.execute(consumer);
    } catch(InterruptedException exc) {
      System.out.println("interrupted: " + exc.getMessage());
    } catch(Exception exc) {
      System.out.println("generic-caught: " + exc.getMessage());
    }
  }

  private static class ProducerRunnable implements Runnable {
    public FixedThreadExecutorProdConsDemo demo;
    public ProducerRunnable(FixedThreadExecutorProdConsDemo demo) {
      this.demo = demo;
    }

    @Override
    public void run() {
      System.out.println("starting producer");
      try {
        Thread.sleep(150);
        demo.produce();
      } catch(InterruptedException exc) {
        System.out.println("interrupted: " + exc.getMessage());
      } catch (Exception exc) {
        System.out.println("generic-exception: " + exc.getMessage());
      }
    }
  }
}
