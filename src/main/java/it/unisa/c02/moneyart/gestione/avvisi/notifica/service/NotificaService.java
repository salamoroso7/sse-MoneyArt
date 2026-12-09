package it.unisa.c02.moneyart.gestione.avvisi.notifica.service;

import it.unisa.c02.moneyart.model.beans.Notifica;
import java.util.List;

/**
 *Classe che espone i servizi di logica di buisness di un oggetto notifica.
 *
 */
public interface NotificaService {

  List<Notifica> getNotificationsByUser(final int idUtente);

  Notifica getNotification(final int id);

  void readNotification(final Notifica notifica);

  void unreadNotification(final Notifica notifica);

  void deleteNotification(final Notifica notifica);

  boolean addNotification(final Notifica notifica);

}
