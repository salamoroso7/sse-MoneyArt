package unit.gestione.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.google.gson.Gson;
import it.unisa.c02.moneyart.gestione.vendite.aste.service.AstaServiceImpl;
import it.unisa.c02.moneyart.gestione.vendite.rivendite.service.RivenditaServiceImpl;
import it.unisa.c02.moneyart.model.beans.Asta;
import it.unisa.c02.moneyart.model.beans.Rivendita;
import it.unisa.c02.moneyart.model.dao.interfaces.AstaDao;
import it.unisa.c02.moneyart.model.dao.interfaces.NotificaDao;
import it.unisa.c02.moneyart.model.dao.interfaces.OperaDao;
import it.unisa.c02.moneyart.model.dao.interfaces.PartecipazioneDao;
import it.unisa.c02.moneyart.model.dao.interfaces.RivenditaDao;
import it.unisa.c02.moneyart.model.dao.interfaces.UtenteDao;
import it.unisa.c02.moneyart.model.dto.ArtistSummaryDto;
import it.unisa.c02.moneyart.model.dto.ArtworkSummaryDto;
import it.unisa.c02.moneyart.model.dto.AuctionListItemDto;
import it.unisa.c02.moneyart.model.dto.ResaleListItemDto;
import it.unisa.c02.moneyart.utils.locking.AstaLockingSingleton;
import it.unisa.c02.moneyart.utils.timers.TimerScheduler;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import org.junit.jupiter.api.Test;

class ListingServiceUnitTest {

  @Test
  void auctionListDelegatesPriceOrderingToDatabase() {
    AstaDao astaDao = mock(AstaDao.class);
    AstaServiceImpl service = new AstaServiceImpl(
        astaDao,
        mock(OperaDao.class),
        mock(UtenteDao.class),
        mock(PartecipazioneDao.class),
        mock(TimerScheduler.class),
        mock(AstaLockingSingleton.class),
        mock(NotificaDao.class)
    );
    AuctionListItemDto withoutOffer = auction(1, null);
    AuctionListItemDto withOffer = auction(2, 15.0);
    when(astaDao.doRetrieveList(Asta.Stato.IN_CORSO, "Prezzo", "ASC",
        Integer.MAX_VALUE, 0))
        .thenReturn(new ArrayList<>(List.of(withoutOffer, withOffer)));

    List<AuctionListItemDto> result =
        service.getAuctionList(Asta.Stato.IN_CORSO, "Prezzo", "ASC");

    assertEquals(withoutOffer, result.get(0));
    assertEquals(withOffer, result.get(1));
  }

  @Test
  void resaleListSortsByArtistFollowersInRequestedDirection() {
    RivenditaDao rivenditaDao = mock(RivenditaDao.class);
    RivenditaServiceImpl service = new RivenditaServiceImpl(
        mock(UtenteDao.class),
        mock(OperaDao.class),
        rivenditaDao,
        mock(NotificaDao.class),
        mock(AstaDao.class),
        mock(PartecipazioneDao.class)
    );
    ResaleListItemDto lessPopular = resale(1, 2);
    ResaleListItemDto morePopular = resale(2, 8);
    when(rivenditaDao.doRetrieveListByState(Rivendita.Stato.IN_CORSO))
        .thenReturn(new ArrayList<>(List.of(lessPopular, morePopular)));

    List<ResaleListItemDto> result =
        service.getResaleList(Rivendita.Stato.IN_CORSO, "Followers", "DESC");

    assertEquals(morePopular, result.get(0));
    assertEquals(lessPopular, result.get(1));
  }

  @Test
  void auctionListJsonContainsUiFieldsWithoutDomainPayload() {
    String json = new Gson().toJson(auction(3, 10.5));

    assertTrue(json.contains("\"prezzoCorrente\":10.5"));
    assertTrue(json.contains("\"username\":\"artista\""));
    assertFalse(json.contains("immagine"));
    assertFalse(json.contains("partecipazioni"));
    assertFalse(json.contains("notifiche"));
  }

  private AuctionListItemDto auction(Integer id, Double currentPrice) {
    ArtistSummaryDto artist = new ArtistSummaryDto(1, "artista", 4);
    ArtworkSummaryDto artwork = new ArtworkSummaryDto(2, "opera", artist);
    return new AuctionListItemDto(id, new Date(), Asta.Stato.IN_CORSO, artwork, currentPrice);
  }

  private ResaleListItemDto resale(Integer id, int followers) {
    ArtistSummaryDto artist = new ArtistSummaryDto(1, "artista", followers);
    ArtworkSummaryDto artwork = new ArtworkSummaryDto(2, "opera", artist);
    return new ResaleListItemDto(id, Rivendita.Stato.IN_CORSO, artwork, 12.0);
  }
}
