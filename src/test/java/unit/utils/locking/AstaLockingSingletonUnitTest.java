package unit.utils.locking;

import it.unisa.c02.moneyart.model.beans.Asta;
import it.unisa.c02.moneyart.utils.locking.AstaLockingSingleton;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class AstaLockingSingletonUnitTest {

  private AstaLockingSingleton astaLockingSingleton;


  @BeforeEach
  void setUp() throws IllegalAccessException, InvocationTargetException, InstantiationException,
      NoSuchMethodException {
    //reinizializza il singleton

    Constructor<?> constructor = AstaLockingSingleton.class.getDeclaredConstructor();

    constructor.setAccessible(true);

    astaLockingSingleton = (AstaLockingSingleton) constructor.newInstance();
  }


  @Test
  void retrieveIstance() {
    AstaLockingSingleton astaLockingSingleton1 = AstaLockingSingleton.retrieveIstance();
    AstaLockingSingleton astaLockingSingleton2 = AstaLockingSingleton.retrieveIstance();
    Assertions.assertSame(astaLockingSingleton1, astaLockingSingleton2);
  }

  @Test
  void serializesOffersByUserAcrossDifferentAuctions() throws Exception {
    final CountDownLatch ready = new CountDownLatch(2);
    final CountDownLatch start = new CountDownLatch(1);
    final AtomicInteger activeOffers = new AtomicInteger();
    final AtomicInteger maximumConcurrentOffers = new AtomicInteger();
    final ExecutorService executor = Executors.newFixedThreadPool(2);

    try {
      final Future<?> first = executor.submit(() -> {
        ready.countDown();
        start.await();
        simulateOffer(11, activeOffers, maximumConcurrentOffers);
        return null;
      });
      final Future<?> second = executor.submit(() -> {
        ready.countDown();
        start.await();
        simulateOffer(12, activeOffers, maximumConcurrentOffers);
        return null;
      });

      Assertions.assertTrue(ready.await(2, TimeUnit.SECONDS));
      start.countDown();
      first.get(2, TimeUnit.SECONDS);
      second.get(2, TimeUnit.SECONDS);
      Assertions.assertEquals(1, maximumConcurrentOffers.get());
    } finally {
      executor.shutdownNow();
    }
  }

  private void simulateOffer(final int auctionId, final AtomicInteger activeOffers,
                             final AtomicInteger maximumConcurrentOffers)
      throws InterruptedException {
    final Asta asta = new Asta();
    asta.setId(auctionId);
    astaLockingSingleton.lockUser(7);
    try {
      astaLockingSingleton.lockAsta(asta);
      try {
        final int active = activeOffers.incrementAndGet();
        maximumConcurrentOffers.accumulateAndGet(active, Math::max);
        try {
          Thread.sleep(25L);
        } finally {
          activeOffers.decrementAndGet();
        }
      } finally {
        astaLockingSingleton.unlockAsta(asta);
      }
    } finally {
      astaLockingSingleton.unlockUser(7);
    }
  }

  @Nested
  @DisplayName("Locking")
  class LockAndUnlockTest {

    private Long oracolo;
    

    private Asta asta;

    private static final int NUM_THREADS = 10;

    private static final int NUM_ITERATIONS = 1000000;

    @BeforeEach
    public void setUp() {
      oracolo = 0L;
      asta = new Asta();
      asta.setId(1);

    }

    @Test
    public void testConcurrentAccess() throws InterruptedException {
      Runnable runnable = () -> {
        for (int i = 0; i < NUM_ITERATIONS; i++) {
          astaLockingSingleton.lockAsta(asta);
          oracolo++;
          astaLockingSingleton.unlockAsta(asta);
        }

      };
      Thread[] threads = new Thread[NUM_THREADS];
      for(int i = 0; i < threads.length; i++){
        threads[i] = new Thread(runnable);
      }

      for (Thread thread : threads){
        thread.start();
      }

      for (Thread thread: threads){
        thread.join();
      }
      Assertions.assertEquals(NUM_ITERATIONS*NUM_THREADS,oracolo);
    }


  }
}