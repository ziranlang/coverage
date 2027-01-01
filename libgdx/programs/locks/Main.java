package locks;

import com.badlogic.gdx.math.Vector2;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
/** Main and conditions of a program that uses libGDX. */
public class Main {
  static final ReentrantLock lock = new ReentrantLock();
  static final Condition filled = lock.newCondition();
  static int items;
  static class Consumer extends Thread {
    int taken;
    public void run() {
      while (taken < 5) {
        lock.lock();
        try {
          while (items == 0) filled.await();
          items--; taken++;
        } catch (InterruptedException e) { return; } finally { lock.unlock(); }
      }
    }
  }
  public static void main(String[] args) throws Exception {
    Consumer c = new Consumer(); c.start();
    for (int i = 0; i < 5; i++) { lock.lock(); try { items++; filled.signal(); } finally { lock.unlock(); } Thread.sleep(1); }
    c.join(); System.out.println(c.taken + " " + items + " " + new Vector2(1, 2));
    lock.lock(); lock.lock();
    Lock plain = lock;
    Thread other = new Thread(() -> {
      System.out.println("try " + plain.tryLock());
      try { System.out.println("timed " + plain.tryLock(5, TimeUnit.MILLISECONDS)); } catch (InterruptedException e) { System.out.println("no"); }
      try { plain.lockInterruptibly(); } catch (InterruptedException e) { System.out.println("interrupted " + Thread.currentThread().isInterrupted()); }
      plain.lock(); System.out.println("got it"); plain.unlock();
    });
    other.start(); Thread.sleep(40); System.out.println(lock.getHoldCount() + " " + lock.hasQueuedThreads() + " " + lock.isLocked());
    other.interrupt(); Thread.sleep(20); lock.unlock(); Thread.sleep(10); System.out.println("free"); lock.unlock(); other.join();
    try { lock.unlock(); } catch (IllegalMonitorStateException e) { System.out.println("not mine " + e.getMessage()); }
    lock.lock(); long left = filled.awaitNanos(3000000); System.out.println((left <= 0) + " " + filled.await(2, TimeUnit.MILLISECONDS)); lock.unlock();
    System.out.println(TimeUnit.SECONDS.toMillis(3) + " " + TimeUnit.MILLISECONDS.toSeconds(3999) + " " + TimeUnit.DAYS.toHours(2) + " " + TimeUnit.valueOf("HOURS"));
  }
}
