package it.unisa.c02.moneyart.gestione.vendite.aste.control;

import com.google.gson.Gson;
import it.unisa.c02.moneyart.gestione.utente.service.UtenteService;
import it.unisa.c02.moneyart.gestione.vendite.aste.service.AstaService;
import it.unisa.c02.moneyart.model.beans.Utente;
import it.unisa.c02.moneyart.model.dto.AuctionOfferResult;
import java.io.IOException;
import java.math.BigDecimal;
import javax.inject.Inject;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Questa servlet gestisce una nuova offerta.
 *
 */

@WebServlet(name = "ServletNuovaOfferta", value = "/newOffer")
public class ServletNuovaOfferta extends HttpServlet {


  @Override
  protected void doGet(final HttpServletRequest request, final HttpServletResponse response)
      throws ServletException, IOException {

    final HttpSession session = request.getSession(false);
    final Utente utente1 = session == null ? null : (Utente) session.getAttribute("utente");
    if (utente1 == null) {
      writeError(response, HttpServletResponse.SC_UNAUTHORIZED, "AUTHENTICATION_REQUIRED",
          "È necessario effettuare il login.");
      return;
    }

    final Utente utente;
    try {
      utente = utenteService.getUserInformation(utente1.getId());
    } catch (RuntimeException e) {
      LOGGER.error("Unable to load current bidder (userId={})", utente1.getId(), e);
      writeError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "INTERNAL_ERROR",
          "Non è stato possibile recuperare i dati dell'utente.");
      return;
    }
    if (utente == null) {
      writeError(response, HttpServletResponse.SC_UNAUTHORIZED, "USER_NOT_FOUND",
          "La sessione utente non è più valida.");
      return;
    }
    utente.setFotoProfilo(null);
    utente.setPartecipazioni(null);
    utente.setNotifiche(null);
    utente.setOpereInPossesso(null);
    utente.setOpereCreate(null);

    final String json = new Gson().toJson(utente);
    response.setContentType("application/json");
    response.setCharacterEncoding("UTF-8");
    response.getWriter().write(json);

  }

  @Override
  protected void doPost(final HttpServletRequest request, final HttpServletResponse response)
      throws ServletException, IOException {

    final HttpSession session = request.getSession(false);
    final Utente utente = session == null ? null : (Utente) session.getAttribute("utente");
    if (utente == null || utente.getId() == null) {
      writeError(response, HttpServletResponse.SC_UNAUTHORIZED, "AUTHENTICATION_REQUIRED",
          "È necessario effettuare il login.");
      return;
    }

    final int astaId;
    final BigDecimal offerta;
    try {
      final String astaParameter = request.getParameter("asta");
      final String offertaParameter = request.getParameter("offerta");
      if (astaParameter == null || astaParameter.trim().isEmpty()
          || offertaParameter == null || offertaParameter.trim().isEmpty()) {
        writeError(response, HttpServletResponse.SC_BAD_REQUEST, "INVALID_INPUT",
            "I parametri asta e offerta sono obbligatori.");
        return;
      }
      astaId = Integer.parseInt(astaParameter.trim());
      offerta = new BigDecimal(offertaParameter.trim());
    } catch (NumberFormatException e) {
      writeError(response, HttpServletResponse.SC_BAD_REQUEST, "INVALID_INPUT",
          "I parametri asta e offerta devono avere un formato numerico valido.");
      return;
    }

    try {
      final AuctionOfferResult result = astaService.placeOffer(astaId, utente.getId(), offerta);
      switch (result) {
        case ACCEPTED:
          writeJson(response, HttpServletResponse.SC_OK, Boolean.TRUE);
          break;
        case INVALID_AMOUNT:
          writeError(response, HttpServletResponse.SC_BAD_REQUEST, "INVALID_AMOUNT",
              "L'offerta deve essere positiva e l'asta valida.");
          break;
        case AUCTION_NOT_FOUND:
          writeError(response, HttpServletResponse.SC_NOT_FOUND, "AUCTION_NOT_FOUND",
              "L'asta richiesta non esiste.");
          break;
        case USER_NOT_FOUND:
          writeError(response, HttpServletResponse.SC_UNAUTHORIZED, "USER_NOT_FOUND",
              "La sessione utente non è più valida.");
          break;
        case AUCTION_CLOSED:
          writeError(response, HttpServletResponse.SC_CONFLICT, "AUCTION_CLOSED",
              "L'asta non è attiva o è scaduta.");
          break;
        case OFFER_NOT_HIGHER:
          writeError(response, HttpServletResponse.SC_CONFLICT, "OFFER_NOT_HIGHER",
              "L'offerta deve superare quella corrente.");
          break;
        case INSUFFICIENT_FUNDS:
          writeError(response, SC_UNPROCESSABLE_ENTITY, "INSUFFICIENT_FUNDS",
              "Il saldo disponibile non è sufficiente.");
          break;
        default:
          writeError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "INTERNAL_ERROR",
              "Non è stato possibile registrare l'offerta.");
          break;
      }
    } catch (RuntimeException e) {
      LOGGER.error("Offer request failed (auctionId={}, userId={})", astaId, utente.getId(), e);
      writeError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "INTERNAL_ERROR",
          "Non è stato possibile registrare l'offerta.");
    }
  }

  private void writeError(HttpServletResponse response, int status, String code, String message)
      throws IOException {
    writeJson(response, status, new ErrorPayload(code, message));
  }

  private void writeJson(HttpServletResponse response, int status, Object payload)
      throws IOException {
    response.setStatus(status);
    response.setContentType("application/json");
    response.setCharacterEncoding("UTF-8");
    response.getWriter().write(new Gson().toJson(payload));
  }

  private static final class ErrorPayload {
    private final String error;
    private final String message;

    private ErrorPayload(String error, String message) {
      this.error = error;
      this.message = message;
    }
  }

  @Inject
  private AstaService astaService;

  @Inject
  private UtenteService utenteService;

  private static final int SC_UNPROCESSABLE_ENTITY = 422;
  private static final Logger LOGGER = LoggerFactory.getLogger(ServletNuovaOfferta.class);
}
