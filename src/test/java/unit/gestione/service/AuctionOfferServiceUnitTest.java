package unit.gestione.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import it.unisa.c02.moneyart.gestione.vendite.aste.service.AstaServiceImpl;
import it.unisa.c02.moneyart.model.dao.interfaces.AstaDao;
import it.unisa.c02.moneyart.model.dao.interfaces.NotificaDao;
import it.unisa.c02.moneyart.model.dao.interfaces.OperaDao;
import it.unisa.c02.moneyart.model.dao.interfaces.PartecipazioneDao;
import it.unisa.c02.moneyart.model.dao.interfaces.UtenteDao;
import it.unisa.c02.moneyart.model.dto.AuctionOfferResult;
import it.unisa.c02.moneyart.utils.locking.AstaLockingSingleton;
import it.unisa.c02.moneyart.utils.timers.TimerScheduler;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class AuctionOfferServiceUnitTest {

  @Test
  void placeOfferDelegatesValidRequestToAtomicDaoOperation() {
    AstaDao astaDao = mock(AstaDao.class);
    AstaServiceImpl service = newService(astaDao);
    BigDecimal amount = new BigDecimal("25.50");
    when(astaDao.doPlaceOffer(3, 7, amount)).thenReturn(AuctionOfferResult.ACCEPTED);

    assertEquals(AuctionOfferResult.ACCEPTED, service.placeOffer(3, 7, amount));

    verify(astaDao).doPlaceOffer(3, 7, amount);
  }

  @Test
  void placeOfferRejectsInvalidInputBeforeDatabaseAccess() {
    AstaDao astaDao = mock(AstaDao.class);
    AstaServiceImpl service = newService(astaDao);

    assertEquals(AuctionOfferResult.INVALID_AMOUNT,
        service.placeOffer(3, 7, new BigDecimal("0")));
    assertEquals(AuctionOfferResult.INVALID_AMOUNT, service.placeOffer(0, 7, BigDecimal.ONE));

    verifyNoInteractions(astaDao);
  }

  private AstaServiceImpl newService(AstaDao astaDao) {
    return new AstaServiceImpl(
        astaDao,
        mock(OperaDao.class),
        mock(UtenteDao.class),
        mock(PartecipazioneDao.class),
        mock(TimerScheduler.class),
        mock(AstaLockingSingleton.class),
        mock(NotificaDao.class)
    );
  }
}
