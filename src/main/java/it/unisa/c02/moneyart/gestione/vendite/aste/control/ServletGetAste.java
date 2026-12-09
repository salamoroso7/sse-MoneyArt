package it.unisa.c02.moneyart.gestione.vendite.aste.control;

import com.google.gson.Gson;
import it.unisa.c02.moneyart.gestione.vendite.aste.service.AstaService;
import it.unisa.c02.moneyart.model.beans.Asta;
import it.unisa.c02.moneyart.model.dto.AuctionListItemDto;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.inject.Inject;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


/**
 * Servlet che si occupa di recuperare le aste da far visualizzare.
 *
 */
@WebServlet(name = "ServletGetAste", value = "/getAuctions")
public class ServletGetAste extends HttpServlet {


  @Override
  protected void doGet(final HttpServletRequest request, final HttpServletResponse response)
          throws ServletException, IOException {
    final String action = request.getParameter("action");
    Asta.Stato stato = null;

    if ("inCorso".equals(action)) {
      stato = Asta.Stato.IN_CORSO;
    } else if ("terminate".equals(action)) {
      stato = Asta.Stato.TERMINATA;
    } else if (action != null && !action.isEmpty()) {
      writeError(response, HttpServletResponse.SC_BAD_REQUEST, "INVALID_ACTION");
      return;
    }

    final boolean ajax = "XMLHttpRequest".equals(request.getHeader("X-Requested-With"));

    if (!ajax) {
      try {
        final List<Asta> aste = stato == null
            ? astaService.getAllAuctions() : astaService.getAuctionsByState(stato);
        request.setAttribute("aste", aste);
      } catch (RuntimeException e) {
        LOGGER.error("Unable to retrieve auctions for page request (action={})", action, e);
        response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
      }
      return;
    }

    final String requestedCriteria = request.getParameter("criteria");
    final String requestedOrder = request.getParameter("order");
    if ((requestedCriteria == null) != (requestedOrder == null)
        || (requestedCriteria != null && (!SORT_CRITERIA.contains(requestedCriteria)
        || !("ASC".equalsIgnoreCase(requestedOrder) || "DESC".equalsIgnoreCase(requestedOrder))))) {
      writeError(response, HttpServletResponse.SC_BAD_REQUEST, "INVALID_SORT");
      return;
    }

    final int limit;
    final int offset;
    try {
      limit = parseBound(request.getParameter("limit"), DEFAULT_LIMIT);
      offset = parseBound(request.getParameter("offset"), 0);
      if (limit < 1 || limit > MAX_LIMIT || offset < 0 || offset > MAX_OFFSET) {
        throw new NumberFormatException("Auction list bounds are outside the allowed range");
      }
    } catch (NumberFormatException e) {
      writeError(response, HttpServletResponse.SC_BAD_REQUEST, "INVALID_PAGE");
      return;
    }

    try {
      final List<AuctionListItemDto> aste = astaService.getAuctionList(
          stato, requestedCriteria, requestedOrder, limit, offset);
      response.setContentType("application/json");
      response.setCharacterEncoding("UTF-8");
      response.getWriter().write(new Gson().toJson(aste));
    } catch (IllegalArgumentException e) {
      writeError(response, HttpServletResponse.SC_BAD_REQUEST, "INVALID_REQUEST");
    } catch (RuntimeException e) {
      LOGGER.error("Unable to retrieve auction list (action={}, criteria={}, order={}, offset={})",
          action, requestedCriteria, requestedOrder, offset, e);
      writeError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "INTERNAL_ERROR");
    }
  }

  private int parseBound(String parameter, int defaultValue) {
    return parameter == null ? defaultValue : Integer.parseInt(parameter);
  }

  private void writeError(HttpServletResponse response, int status, String code)
      throws IOException {
    response.setStatus(status);
    response.setContentType("application/json");
    response.setCharacterEncoding("UTF-8");
    final Map<String, String> payload = new HashMap<>();
    payload.put("error", code);
    response.getWriter().write(new Gson().toJson(payload));
  }

  @Override
  protected void doPost(HttpServletRequest request, HttpServletResponse response)
          throws ServletException, IOException {
    doGet(request, response);
  }

  @Inject
  private AstaService astaService;

  private static final List<String> SORT_CRITERIA =
      Arrays.asList("Prezzo", "Followers", "Scadenza");
  private static final int DEFAULT_LIMIT = 25;
  private static final int MAX_LIMIT = 100;
  private static final int MAX_OFFSET = 10000;
  private static final Logger LOGGER = LoggerFactory.getLogger(ServletGetAste.class);

}
