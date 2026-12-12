package com.blitz.java_concurrency.executor_service;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SingleThreadExecutorDemo {
  public static void main(String[] args) {
    try (ExecutorService service = Executors.newSingleThreadExecutor()) {
      for(int i = 0; i < 5; i++) {
        service.execute(new Task(i));
      }
    }
  }
  private static class Task implements Runnable {
    private int taskId;

    public Task(int taskId) {
      this.taskId = taskId;
    }

    @Override
    public void run() {
      System.out.println("task with ID:" + taskId + " is being executed by the thread: " + Thread.currentThread().getName());
      try {
        Thread.sleep(500);
      } catch(InterruptedException exc) {
        System.out.println("interrupted: " + exc.getMessage());
      }
    }
  }
}
