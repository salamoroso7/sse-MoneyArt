package it.unisa.c02.moneyart.gestione.avvisi.segnalazione.service;

import it.unisa.c02.moneyart.model.beans.Segnalazione;
import java.util.List;

/**
 *Classe che espone i servizi di logica di buisness di un oggetto Segnalazione.
 *
 */
public interface SegnalazioneService {

  List<Segnalazione> getReports(final String filter);

  Segnalazione getReport(final int id);

  boolean addReport(final Segnalazione segnalazione);

  void removeReport(final Segnalazione segnalazione);

  void readReport(final Segnalazione segnalazione);

  void unreadReport(final Segnalazione segnalazione);

}
