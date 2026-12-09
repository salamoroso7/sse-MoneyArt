package it.unisa.c02.moneyart.utils.timers;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

/**
 * classe singleton, permette di settare dei timer dopo i quali vengono attivati
 * dei servizi settati allo startup dell'applicazione.
 */
public class TimerScheduler {

  /**
   * Classe privata interna,
   * permette di inizializzare l'istanza del singleton in maniera semplice e ThreadSafe.
   */
  private static class SingletonHelper {
    private static final TimerScheduler ISTANCE = new TimerScheduler();
  }


  private TimerScheduler() {
    try {
      final Context initCtx = new InitialContext();
      final Context envCtx = (Context) initCtx.lookup("java:comp/env");
      final DataSource dataSource = (DataSource) envCtx.lookup("jdbc/timer");
      timedObjectDao = new TimedObjectDaoImpl(dataSource);
    } catch (final NamingException e) {
      LOGGER.log(Level.WARNING, "Timer persistence is unavailable until configured", e);
    }

    services = new ConcurrentHashMap<>();
    scheduler = createScheduler();
  }

  /**
   * Restituisce l'unica istanza del singleton.
   *
   * @return l'istanza del singleton
   */
  public static TimerScheduler getInstance() {
    return SingletonHelper.ISTANCE;
  }

  /**
   * permette di registrare o sostituire un servizio attivabile tramite un timer.
   *
   * @param serviceName il nome del servizio da registrare
   * @param service     l'esecutore del servizio
   * @post services -> include(serviceName)
   */
  public void registerTimedService(final String serviceName, final TimerService service) {
    if (serviceName == null || service == null) {
      throw new IllegalArgumentException("serviceName and service must not be null");
    }
    services.put(serviceName, service);
  }

  /**
   * Setta un timer per uno dei servizi registrati e lo salva nella memoria persistente.
   *
   * @param timedObject contiene le informazioni necessarie per la creazione del timer
   * @pre services -> includes(timedObject.taskType)
   * @throw IllegalArgumentException
   */
  public void scheduleTimedService(TimedObject timedObject) {
    schedule(timedObject, true);
  }

  private void schedule(final TimedObject timedObject, final boolean persist) {
    if (timedObject == null || timedObject.getTaskDate() == null) {
      throw new IllegalArgumentException("timedObject and taskDate must not be null");
    }
    final TimerService task = services.get(timedObject.getTaskType());
    if (task == null) {
      throw new IllegalArgumentException(
          "non esiste un servizio registrato sotto il nome di " + timedObject.getTaskType());
    }
    final TimedObjectDao dao = requireDao();
    if (persist && !dao.doCreate(timedObject)) {
      LOGGER.severe("Timer will run only in memory because persistence failed. type="
          + timedObject.getTaskType());
    }

    final long delay = Math.max(0L,
        timedObject.getTaskDate().getTime() - System.currentTimeMillis());
    getScheduler().schedule(() -> executeTimedTask(task, timedObject, dao), delay,
        TimeUnit.MILLISECONDS);
  }

  private void executeTimedTask(final TimerService service, final TimedObject timedObject,
                                final TimedObjectDao dao) {
    try {
      service.executeTimedTask(timedObject);
      dao.doDelete(timedObject);
    } catch (final RuntimeException e) {
      LOGGER.log(Level.SEVERE, "Timed task failed; persisted task retained. taskId="
          + timedObject.getId() + ", type=" + timedObject.getTaskType(), e);
    }
  }

  /**
   * Disattiva i timer attuallmente attivi.
   */
  public synchronized void shutdownTimers() {
    if (scheduler != null) {
      scheduler.shutdownNow();
      scheduler = null;
    }
  }

  /**
   * Ripristina i timer che erano stati salvati nella memoria persistente e li riattiva.
   */
  public int retrivePersistentTimers() {
    final TimedObjectDao dao = requireDao();
    final List<TimedObject> timedObjects = dao.doRetrieveAll("id");
    if (timedObjects == null) {
      throw new IllegalStateException("Unable to retrieve persisted timers");
    }
    for (TimedObject timedObject : timedObjects) {
      schedule(timedObject, false);
    }
    return timedObjects.size();
  }

  /**
   * Setta il dao da utilizzare per la persistenza dei timer.
   *
   * @param timedObjectDao il dao per la persistenza dei timer
   */
  public void setTimedObjectDao(TimedObjectDao timedObjectDao) {
    if (timedObjectDao == null) {
      throw new IllegalArgumentException("timedObjectDao must not be null");
    }
    this.timedObjectDao = timedObjectDao;
  }

  /**
   * Restituisce l'insieme dei servizi registrati.
   *
   * @return l'insieme dei servizi registrati
   */
  public Set<String> getServices() {
    return Collections.unmodifiableSet(new HashSet<>(services.keySet()));
  }

  private TimedObjectDao requireDao() {
    if (timedObjectDao == null) {
      throw new IllegalStateException("Timer persistence is not configured");
    }
    return timedObjectDao;
  }

  private synchronized ScheduledThreadPoolExecutor getScheduler() {
    if (scheduler == null || scheduler.isShutdown()) {
      scheduler = createScheduler();
    }
    return scheduler;
  }

  private ScheduledThreadPoolExecutor createScheduler() {
    final ScheduledThreadPoolExecutor executor = new ScheduledThreadPoolExecutor(2, runnable -> {
      final Thread thread = new Thread(runnable, "moneyart-timer");
      thread.setDaemon(true);
      return thread;
    });
    executor.setRemoveOnCancelPolicy(true);
    return executor;
  }

  private final java.util.concurrent.ConcurrentMap<String, TimerService> services;
  private TimedObjectDao timedObjectDao;
  private ScheduledThreadPoolExecutor scheduler;
  private static final Logger LOGGER = Logger.getLogger(TimerScheduler.class.getName());
}
