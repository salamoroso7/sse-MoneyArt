package it.unisa.c02.moneyart.model.dao.interfaces;

import it.unisa.c02.moneyart.model.beans.Asta;
import it.unisa.c02.moneyart.model.beans.Opera;
import it.unisa.c02.moneyart.model.dto.AuctionListItemDto;
import it.unisa.c02.moneyart.model.dto.AuctionOfferResult;
import java.math.BigDecimal;
import java.util.List;

/**
 * Questa classe rappresenta il DAO di un'Asta.
 */
public interface AstaDao extends GenericDao<Asta> {

  // TODO: Aggiungere qualche operazione che recupera le aste
  // in base alle date di inizio e di fine

  /**
   * Restituisce tutte le aste che si trovano nello stato specificato.
   *
   * @param s lo stato in cui si devono trovare le aste cercate
   * @return tutte le aste che si trovano nello stato s
   */
  List<Asta> doRetrieveByStato(final Asta.Stato s);

  List<AuctionListItemDto> doRetrieveListByState(Asta.Stato s);

  List<AuctionListItemDto> doRetrieveListAll();

  List<AuctionListItemDto> doRetrieveList(Asta.Stato state, String criteria, String order,
                                          int limit, int offset);

  AuctionOfferResult doPlaceOffer(int auctionId, int userId, BigDecimal amount);

  /**
   * Restituisce le aste associate ad una specifica opera.
   *
   * @param id l'identificativo dell'opera di cui si vogliono recuperare le aste
   * @return le aste associate all'opera specificata
   */
  List<Asta> doRetrieveByOperaId(final int id);
}
