package unit.gestione.control.aste;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import it.unisa.c02.moneyart.gestione.vendite.aste.control.ServletNuovaOfferta;
import it.unisa.c02.moneyart.gestione.vendite.aste.service.AstaService;
import it.unisa.c02.moneyart.model.beans.Utente;
import it.unisa.c02.moneyart.model.dto.AuctionOfferResult;
import java.math.BigDecimal;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.Method;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;

class ServletNuovaOffertaUnitTest {

  @Test
  void malformedOfferReturnsBadRequestWithoutCallingService() throws Exception {
    AstaService service = mock(AstaService.class);
    ServletNuovaOfferta servlet = servlet(service);
    HttpServletRequest request = mock(HttpServletRequest.class);
    HttpServletResponse response = mock(HttpServletResponse.class);
    HttpSession session = mock(HttpSession.class);
    StringWriter body = new StringWriter();

    when(request.getSession(false)).thenReturn(session);
    when(session.getAttribute("utente")).thenReturn(user());
    when(request.getParameter("asta")).thenReturn("4");
    when(request.getParameter("offerta")).thenReturn("NaN");
    when(response.getWriter()).thenReturn(new PrintWriter(body));

    invokePost(servlet, request, response);

    verify(response).setStatus(HttpServletResponse.SC_BAD_REQUEST);
    verifyNoInteractions(service);
    assertTrue(body.toString().contains("INVALID_INPUT"));
  }

  @Test
  void insufficientFundsMapsToUnprocessableEntity() throws Exception {
    AstaService service = mock(AstaService.class);
    ServletNuovaOfferta servlet = servlet(service);
    HttpServletRequest request = mock(HttpServletRequest.class);
    HttpServletResponse response = mock(HttpServletResponse.class);
    HttpSession session = mock(HttpSession.class);
    StringWriter body = new StringWriter();

    when(request.getSession(false)).thenReturn(session);
    when(session.getAttribute("utente")).thenReturn(user());
    when(request.getParameter("asta")).thenReturn("4");
    when(request.getParameter("offerta")).thenReturn("12.50");
    when(service.placeOffer(4, 9, new BigDecimal("12.50")))
        .thenReturn(AuctionOfferResult.INSUFFICIENT_FUNDS);
    when(response.getWriter()).thenReturn(new PrintWriter(body));

    invokePost(servlet, request, response);

    verify(response).setStatus(422);
    assertTrue(body.toString().contains("INSUFFICIENT_FUNDS"));
  }

  private ServletNuovaOfferta servlet(AstaService service) throws Exception {
    ServletNuovaOfferta servlet = new ServletNuovaOfferta();
    java.lang.reflect.Field field = ServletNuovaOfferta.class.getDeclaredField("astaService");
    field.setAccessible(true);
    field.set(servlet, service);
    return servlet;
  }

  private Utente user() {
    Utente user = new Utente();
    user.setId(9);
    return user;
  }

  private void invokePost(ServletNuovaOfferta servlet, HttpServletRequest request,
                          HttpServletResponse response) throws Exception {
    Method method = ServletNuovaOfferta.class.getDeclaredMethod(
        "doPost", HttpServletRequest.class, HttpServletResponse.class);
    method.setAccessible(true);
    method.invoke(servlet, request, response);
  }
}
