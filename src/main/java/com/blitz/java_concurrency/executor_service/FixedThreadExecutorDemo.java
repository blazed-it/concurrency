package com.blitz.java_concurrency.executor_service;

import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;

public class FixedThreadExecutorDemo {
  private static class Task implements Runnable {
    private int taskId;

    public Task(int taskId) {
      this.taskId = taskId;
    }

    @Override
    public void run() {
      System.out.println("executing task with id: " + taskId + " by " + Thread.currentThread().getName());
      try {
        Thread.sleep(500);
      } catch(InterruptedException exc) {
        System.out.println("interrupted: " + exc.getMessage());
      }
    }
  }

  public static void main(String[] args) {
    try (ExecutorService service = Executors.newFixedThreadPool(3)) {
      for(int i = 0; i < 5; i++) {
        service.execute(new Task(i));
      }
    }
  }
}
