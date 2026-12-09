package it.unisa.c02.moneyart.utils.locking;

import it.unisa.c02.moneyart.model.beans.Asta;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Classe Singleton utilizzata per serializzare gli aggiornamenti concorrenti delle offerte.
 */
public class AstaLockingSingleton {

  private static class SingletonHelper {
    private static final AstaLockingSingleton INSTANCE = new AstaLockingSingleton();
  }

  private final ConcurrentHashMap<LockKey, LockReference> locks = new ConcurrentHashMap<>();

  private AstaLockingSingleton() {
  }

  public static AstaLockingSingleton retrieveIstance() {
    return SingletonHelper.INSTANCE;
  }

  /**
   * Acquisisce il lock associato all'asta senza bloccare un lock globale.
   *
   * @param asta asta da bloccare
   */
  public void lockAsta(final Asta asta) {
    acquire(new LockKey(false, getId(asta)));
  }

  /**
   * Acquisisce il lock del saldo dell'utente prima di ottenere una connessione JDBC.
   *
   * @param userId identificativo dell'utente
   */
  public void lockUser(final int userId) {
    acquire(new LockKey(true, getValidId(userId)));
  }

  /**
   * Rilascia il lock del saldo dell'utente.
   *
   * @param userId identificativo dell'utente
   */
  public void unlockUser(final int userId) {
    release(new LockKey(true, getValidId(userId)));
  }

  /**
   * Rilascia il lock associato all'asta.
   *
   * @param asta asta da sbloccare
   */
  public void unlockAsta(final Asta asta) {
    release(new LockKey(false, getId(asta)));
  }

  private void acquire(final LockKey key) {
    final LockReference reference = locks.compute(key, (ignored, current) -> {
      final LockReference lockReference = current == null ? new LockReference() : current;
      lockReference.references++;
      return lockReference;
    });
    try {
      reference.lock.lock();
    } catch (final RuntimeException | Error e) {
      releaseReference(key, reference);
      throw e;
    }
  }

  private void release(final LockKey key) {
    final LockReference reference = locks.get(key);
    if (reference == null) {
      throw new IllegalStateException("No active lock: " + key);
    }
    reference.lock.unlock();
    releaseReference(key, reference);
  }

  private void releaseReference(final LockKey key, final LockReference reference) {
    locks.compute(key, (ignored, current) -> {
      if (current != reference || reference.references <= 0) {
        throw new IllegalStateException("Lock reference is inconsistent: " + key);
      }
      reference.references--;
      return reference.references == 0 ? null : reference;
    });
  }

  private Integer getId(final Asta asta) {
    if (asta == null || asta.getId() == null || asta.getId() <= 0) {
      throw new IllegalArgumentException("asta e il suo id devono essere validi");
    }
    return asta.getId();
  }

  private int getValidId(final int id) {
    if (id <= 0) {
      throw new IllegalArgumentException("id deve essere positivo");
    }
    return id;
  }

  private static final class LockKey {
    private LockKey(final boolean user, final int id) {
      this.user = user;
      this.id = id;
    }

    @Override
    public boolean equals(final Object other) {
      if (this == other) {
        return true;
      }
      if (!(other instanceof LockKey)) {
        return false;
      }
      final LockKey that = (LockKey) other;
      return user == that.user && id == that.id;
    }

    @Override
    public int hashCode() {
      return 31 * Boolean.hashCode(user) + id;
    }

    @Override
    public String toString() {
      return (user ? "user:" : "auction:") + id;
    }

    private final boolean user;
    private final int id;
  }

  private static class LockReference {
    private final Lock lock = new ReentrantLock();
    private int references;
  }
}
