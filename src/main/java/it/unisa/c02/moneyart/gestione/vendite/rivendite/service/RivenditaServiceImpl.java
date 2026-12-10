package it.unisa.c02.moneyart.gestione.vendite.rivendite.service;


import it.unisa.c02.moneyart.model.beans.Asta;
import it.unisa.c02.moneyart.model.beans.Notifica;
import it.unisa.c02.moneyart.model.beans.Opera;
import it.unisa.c02.moneyart.model.beans.Partecipazione;
import it.unisa.c02.moneyart.model.beans.Rivendita;
import it.unisa.c02.moneyart.model.beans.Utente;
import it.unisa.c02.moneyart.model.dao.interfaces.AstaDao;
import it.unisa.c02.moneyart.model.dao.interfaces.NotificaDao;
import it.unisa.c02.moneyart.model.dao.interfaces.OperaDao;
import it.unisa.c02.moneyart.model.dao.interfaces.PartecipazioneDao;
import it.unisa.c02.moneyart.model.dao.interfaces.RivenditaDao;
import it.unisa.c02.moneyart.model.dao.interfaces.UtenteDao;
import it.unisa.c02.moneyart.model.dto.ResaleListItemDto;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import javax.inject.Inject;

/**
 * Classe che implementa i metodi dell'interfaccia RivenditaService.
 */

public class RivenditaServiceImpl implements RivenditaService {


  /**
   * Costruttore senza paramentri.
   */
  public RivenditaServiceImpl() {

  }

  /**
   * Costruttore della classe.
   *
   * @param operaDao     dao di un'opera
   * @param utenteDao    dao di un utente
   * @param rivenditaDao dao di un utente
   */
  public RivenditaServiceImpl(UtenteDao utenteDao, OperaDao operaDao, RivenditaDao rivenditaDao,
                              NotificaDao notificaDao, AstaDao astaDao,
                              PartecipazioneDao partecipazioneDao) {
    this.operaDao = operaDao;
    this.utenteDao = utenteDao;
    this.rivenditaDao = rivenditaDao;
    this.notificaDao = notificaDao;
    this.astaDao = astaDao;
    this.partecipazioneDao = partecipazioneDao;

  }

  /**
   * Restituisce tutte le informazioni relative ad una rivendita.
   *
   * @param id l'identificativo della rivendita
   * @return la rivendita identificata dall'id
   */
  @Override
  public Rivendita getResell(final Integer id) {
    final Rivendita rivendita = rivenditaDao.doRetrieveById(id);

    final Opera opera = operaDao.doRetrieveById(rivendita.getOpera().getId());
    opera.setArtista(utenteDao.doRetrieveById((opera.getArtista().getId())));
    opera.getArtista().setnFollowers(getNumberOfFollowers(opera.getArtista()));

    opera.setPossessore(utenteDao.doRetrieveById(opera.getPossessore().getId()));

    rivendita.setOpera(opera);

    return rivendita;
  }

  /**
   * Calcola il valore di un'opera in base al numero di followers dell'artista dell'opera.
   *
   * @param opera bean dell'opera da valutare
   * @return valore attuale dell'opera
   */
  /*Bisogna decidere come impostare il calcolo del prezzo in base ai followers*/
  @Override
  public double getResellPrice(Opera opera) {
    if (opera == null) {
      return 0;
    }

    opera = operaDao.doRetrieveById(opera.getId());
    Asta asta = new Asta();
    asta.setId(-1);
    for (Asta asta1 : astaDao.doRetrieveByOperaId(opera.getId())) {
      if (asta1.getStato().equals(Asta.Stato.TERMINATA)) {
        asta = asta1;
        break;
      }
    }

    final List<Partecipazione> partecipazioni = partecipazioneDao.doRetrieveAllByAuctionId(asta.getId());
    if (partecipazioni.size() == 0) {
      return 0;
    }
    final Partecipazione partecipazione =
        partecipazioneDao.doRetrieveAllByAuctionId(asta.getId()).get(partecipazioni.size() - 1);
    double prezzo = partecipazione.getOfferta();
    Utente artista = utenteDao.doRetrieveById(opera.getArtista().getId());
    final int followers = getNumberOfFollowers(artista);
    prezzo += prezzo * (followers / 10000.0);
    return prezzo;
  }


  /**
   * Pone un'opera posseduta dall'utente in rivendita.
   *
   * @param idOpera identificativo dell'opera da mettere in vendita
   * @return true se l'operazione va a buon fine, false altrimenti
   * @pre opera.stato = IN_POSSESSO
   * @post Rivendita.allIStances() -> size() = @pre Rivendita.allIStances() -> size() + 1
   */
  @Override
  public boolean resell(final Integer idOpera) {
    Opera opera = operaDao.doRetrieveById(idOpera);
    if (opera == null) {
      return false;
    }

    if (opera.getStato().equals(Opera.Stato.IN_POSSESSO)) {
      final Rivendita rivendita = new Rivendita();
      rivendita.setOpera(opera);
      rivendita.setStato(Rivendita.Stato.IN_CORSO);
      rivendita.setPrezzo(getResellPrice(opera));
      rivenditaDao.doCreate(rivendita);

      opera.setStato(Opera.Stato.IN_VENDITA);
      operaDao.doUpdate(opera);

      return true;
    }

    return false;
  }

  /**
   * Realizza la funzionalità di acquisto diretto di un'opera.
   *
   * @param idRivendita identificativo della rivendita
   * @param idUtente    identificativo dell'utente che vuole acquistare l'opera in vendita
   * @return true se l'operazione va a buon fine, false altrimenti
   * @pre utente.saldo > rivendita.saldo
   * @post opera.getProprietario() = utente
   */
  @Override
  public boolean buy(final Integer idRivendita, final Integer idUtente) {
    final Rivendita rivendita = rivenditaDao.doRetrieveById(idRivendita);
    final Utente utente = utenteDao.doRetrieveById(idUtente);

    if (rivendita == null || utente == null
        || !rivendita.getStato().equals(Rivendita.Stato.IN_CORSO)
        || utente.getSaldo() < rivendita.getPrezzo()) {
      return false;
    }
    final Opera opera = operaDao.doRetrieveById(rivendita.getOpera().getId());
    final Utente owner = utenteDao.doRetrieveById(opera.getPossessore().getId());
    utente.setSaldo(utente.getSaldo() - rivendita.getPrezzo());
    owner.setSaldo(owner.getSaldo() + rivendita.getPrezzo());
    opera.setPossessore(utente);
    opera.setStato(Opera.Stato.IN_POSSESSO);

    rivendita.setStato(Rivendita.Stato.TERMINATA);
    final Notifica notifica =
        new Notifica(owner, new Asta(), rivendita, Notifica.Tipo.TERMINATA, "", false);

    notificaDao.doCreate(notifica);
    utenteDao.doUpdate(utente);
    utenteDao.doUpdate(owner);
    operaDao.doUpdate(opera);
    rivenditaDao.doUpdate(rivendita);

    return true;
  }

  /**
   * Restituisce tutte le rivendite.
   *
   * @return tutte le rivendite
   */
  @Override
  public List<Rivendita> getResells() {
    final List<Rivendita> rivendite = rivenditaDao.doRetrieveAll("");

    for (final Rivendita rivendita : rivendite) {
      final Opera opera = operaDao.doRetrieveById(rivendita.getOpera().getId());
      opera.setArtista(utenteDao.doRetrieveById((opera.getArtista().getId())));
      opera.getArtista().setnFollowers(getNumberOfFollowers(opera.getArtista()));
      opera.setPossessore(utenteDao.doRetrieveById(opera.getPossessore().getId()));

      rivendita.setOpera(opera);
    }

    return rivendite;
  }

  /**
   * Restituisce tutte le rivendite in un determinato stato.
   *
   * @param stato stato ricercato dall'utente
   * @return rivendite con stato uguale a quello ricercato
   */
  @Override
  public List<Rivendita> getResellsByState(final Rivendita.Stato stato) {

    final List<Rivendita> rivendite = rivenditaDao.doRetrieveByStato(stato);

    for (final Rivendita rivendita : rivendite) {
      final Opera opera = operaDao.doRetrieveById(rivendita.getOpera().getId());
      opera.setArtista(utenteDao.doRetrieveById((opera.getArtista().getId())));
      opera.getArtista().setnFollowers(getNumberOfFollowers(opera.getArtista()));
      rivendita.setOpera(opera);
    }

    return rivendite;
  }

  @Override
  public List<ResaleListItemDto> getResaleList(Rivendita.Stato stato, String criteria,
                                               String order) {
    List<ResaleListItemDto> rivendite = stato == null
        ? rivenditaDao.doRetrieveListAll() : rivenditaDao.doRetrieveListByState(stato);
    Comparator<ResaleListItemDto> comparator;

    if ("Prezzo".equals(criteria)) {
      comparator = Comparator.comparingDouble(ResaleListItemDto::getPrezzo);
    } else if ("Followers".equals(criteria)) {
      comparator = Comparator.comparingInt(
          rivendita -> rivendita.getOpera().getArtista().getNumFollowers()
      );
    } else {
      return rivendite;
    }

    rivendite.sort(comparator);
    if ("DESC".equalsIgnoreCase(order)) {
      Collections.reverse(rivendite);
    }
    return rivendite;
  }

  /**
   * Restituisce tutte le rivendite con un determinato stato ordinate in base al prezzo.
   *
   * @param order ASC = ordinato in senso crescente, DESC in senso decrescente
   * @param s     lo stato della rivendita
   * @return la lista ordinata
   */
  @Override
  public List<Rivendita> getResellsSortedByPrice(final String order, Rivendita.Stato s) {
    final List<Rivendita> rivendite = getResellsByState(s);

    Collections.sort(rivendite, new Comparator<Rivendita>() {
      @Override
      public int compare(final Rivendita r1, final Rivendita r2) {
        final Double price1 = r1.getPrezzo();
        final Double price2 = r2.getPrezzo();
        return Double.compare(price1, price2);
      }
    });

    if (order.equalsIgnoreCase("DESC")) {
      Collections.reverse(rivendite);
    }

    return rivendite;
  }

  /**
   * Restituisce tutte le rivendite con un determinato stato ordinate in base
   * alla popolarità dell'artista.
   *
   * @param order ASC = ordinato in senso crescente, DESC in senso decrescente
   * @param s     lo stato della rivendita
   * @return la lista ordinata
   */
  @Override
  public List<Rivendita> getResellsSortedByArtistFollowers(final String order, Rivendita.Stato s) {
    final List<Rivendita> rivendite = getResellsByState(s);


    Collections.sort(rivendite, new Comparator<Rivendita>() {
      @Override
      public int compare(final Rivendita r1, final Rivendita r2) {
        final int f1 = r1.getOpera().getArtista().getnFollowers();
        final int f2 = r1.getOpera().getArtista().getnFollowers();
        return Integer.compare(f1, f2);
      }
    });

    if (order.equalsIgnoreCase("DESC")) {
      Collections.reverse(rivendite);
    }

    return rivendite;
  }

  /**
   * Restituisce il numero di followers di un determinato utente.
   *
   * @param utente l'utente interessato a conoscere il numero dei propri followers
   * @return il numero di followers dell'utente
   */

  private int getNumberOfFollowers(final Utente utente) {
    final List<Utente> followers = utenteDao.doRetrieveFollowersByUserId(utente.getId());

    return followers.size();
  }

  @Inject
  private UtenteDao utenteDao;
  @Inject
  private RivenditaDao rivenditaDao;
  @Inject
  private OperaDao operaDao;
  @Inject
  private NotificaDao notificaDao;
  @Inject
  private AstaDao astaDao;
  @Inject
  private PartecipazioneDao partecipazioneDao;

  private static final double VALORE_PER_FOLLOWER = 0.10d;
}
