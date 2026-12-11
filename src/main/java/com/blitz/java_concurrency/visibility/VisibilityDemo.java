package com.blitz.java_concurrency.visibility;

/**
 * this class demonstrates the <strong><em>visibility</strong></em> problem
 * <p>
 * Here is what is happening at the hardware and <strong>JVM</strong> levels:
 * <p>
 * The Pure Busy-Wait: When First and Second start
 * isOpen is false. They enter the while(true) loop
 * check the if statement, see it is false, and immediately loop again.
 * <p>
 * No Memory Barriers: Because they never enter the if block
 * they never hit the System.out.println or the Thread.sleep(). 
 * This means there is absolutely nothing in their execution path to force a memory flush.
 * <p>
 * JIT Compiler Hoisting: The Java Just-In-Time (JIT) compiler is extremely aggressive at optimizing code. 
 * It looks at your First thread and says: "This thread never changes isOpen inside this loop, and there are no synchronization blocks. 
 * It will just cache isOpen = false in a register to make it run faster."
 * @author blitz
 */
public class VisibilityDemo {
  public static void main(String[] args) {
    Thread first = new Thread(new First(),  "first-thread");
    Thread second = new Thread(new Second(), "second-thread");
    Thread third = new Thread(new Third(), "third-thread");

    //first.start();
    //second.start();
    //third.start();


    PoliceAndThief sharedResource = new PoliceAndThief();
    Thread police = new Thread(()->{
      sharedResource.watch();
    }, "police-thread");
    Thread thief = new Thread(()->{
      sharedResource.enterAndSteal();
    },"thief-thread");

    police.start();
    thief.start();
  }  
}

final class PoliceAndThief {
  private boolean thiefEntering;
  private boolean thiefCaught;
  private int totalThiefCaught;

  public PoliceAndThief() {
    thiefEntering = false;
    thiefCaught = false;
    totalThiefCaught = 0;
  }

  public final void watch() {
    int count = 0;
    while (!thiefCaught) {
      if (!thiefEntering) {
        System.out.println(Thread.currentThread().getName() + "watching...\tnothing stolen in our presence...:");
        System.out.println(Thread.currentThread().getName() + "thief-entering: " + thiefEntering);
        System.out.println(Thread.currentThread().getName() + "count: " + ++count + '\n');
      } else {
        try {
          System.out.println(Thread.currentThread().getName() + "thief caught!!!");
          Thread.sleep(1000);
          thiefCaught = true;
          totalThiefCaught++;
          System.out.println(Thread.currentThread().getName() + "thief in jail...:");
          System.out.println(thiefCaught + "...: " + totalThiefCaught);
          break;
        } catch (Exception exc) {
          System.out.println(exc.getClass().getName() + "...: " + exc.getMessage());
        }
      }
    }
  }

  public final void enterAndSteal() {
    while (!thiefCaught) {
      if (!thiefEntering) {
        try {
          Thread.sleep(500);
          System.out.println(Thread.currentThread().getName() + "thief entering...:");
          Thread.sleep(500);
          System.out.println(Thread.currentThread().getName() + "lot of resources...:");
          Thread.sleep(500);
          System.out.println(Thread.currentThread().getName() + "every valuable stolen...:");
          Thread.sleep(500);
          System.out.println(Thread.currentThread().getName() + "running away...");
          thiefEntering = true;
          System.out.println(Thread.currentThread().getName() + "thief-entering: " + thiefEntering);
        } catch (Exception exc) {
          System.out.println(exc.getClass().getSimpleName() + "...: " + exc.getMessage());
        }
      }
    }
  }
}

/**
 * an abstract class for the static shared resource<br>
 * its abstract so that its object cannot be created
 */
abstract class OpenChecker {
  protected static boolean isOpen = false;
}

/**
 * class implementing the Runnable class and extending the abstract class 
 * for the access to the <em>protected</em> shared resource
 * <p>
 * this class is to turn off the isOpen flag if it ever opens
 */
class First extends OpenChecker implements Runnable {
  @Override
  public void run() {
    while (true) {
      if (isOpen) {
        try {
          System.out.println(Thread.currentThread().getName() + "its open");
          Thread.sleep(500);
          System.out.println(Thread.currentThread().getName() + "closing it...");
          Thread.sleep(500);
          isOpen = false;
          System.out.println(Thread.currentThread().getName() + "its closed");
          Thread.sleep(500);
        } catch (Exception exc) {
          System.out.println(exc.getClass().getSimpleName() + ": " + exc.getMessage());
        }
      }
    }
  }
}

/**
 * class implementing the Runnable class and extending the abstract class 
 * for the access to the <em>protected</em> shared resource
 * <p>
 * this class is to turn off the isOpen flag if it ever opens
 */
class Second extends OpenChecker implements Runnable {
  @Override
  public void run() {
    while (true) {
      if (isOpen) {
        try {
          System.out.println(Thread.currentThread().getName() + ": its open");
          Thread.sleep(500);
          System.out.println(Thread.currentThread().getName() + ": closing it...");
          Thread.sleep(500);
          isOpen = false;
          System.out.println(Thread.currentThread().getName() + ": its closed");
          Thread.sleep(500);
        } catch (Exception exc) {
          System.out.println(exc.getClass().getSimpleName() + ": " + exc.getMessage());
        }
      }
    }
  }
}

/**
 * class implementing the Runnable class and extending the abstract class 
 * for the access to the <em>protected</em> shared resource
 * <p>
 * this class is to turn on the isOpen flag if it ever closes 
 */
class Third extends OpenChecker implements Runnable {
  @Override
  public void run() {
    while (true) {
      if (!isOpen) {
        try {
          System.out.println(Thread.currentThread().getName() + ": its closed...");
          Thread.sleep(500);
          System.out.println(Thread.currentThread().getName() + ": opening it");
          Thread.sleep(500);
          isOpen = true;
          System.out.println(Thread.currentThread().getName() + ": its open now...");
          Thread.sleep(500);
        } catch (Exception exc) {
          System.out.println(exc.getClass().getSimpleName() + ": " + exc.getMessage());
        }
      }
    }
  }
}
