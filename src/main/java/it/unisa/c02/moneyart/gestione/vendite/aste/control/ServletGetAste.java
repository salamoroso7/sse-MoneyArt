package it.unisa.c02.moneyart.gestione.vendite.aste.control;

import com.google.gson.Gson;
import it.unisa.c02.moneyart.gestione.vendite.aste.service.AstaService;
import it.unisa.c02.moneyart.model.beans.Asta;
import it.unisa.c02.moneyart.model.dto.AuctionListItemDto;
import java.io.IOException;
import java.util.List;
import javax.inject.Inject;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;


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

    switch (action) {
      case "inCorso":
        stato = Asta.Stato.IN_CORSO;
        break;
      case "terminate":
        stato = Asta.Stato.TERMINATA;
        break;
      default:
        break;
    }

    final boolean ajax = "XMLHttpRequest".equals(request.getHeader("X-Requested-With"));

    if (!ajax) {
      final List<Asta> aste = stato == null
          ? astaService.getAllAuctions() : astaService.getAuctionsByState(stato);
      request.setAttribute("aste", aste);
      return;
    }

    final String requestedCriteria = request.getParameter("criteria");
    final String requestedOrder = request.getParameter("order");
    final String criteria = requestedCriteria == null || requestedOrder == null
        ? null : requestedCriteria;
    final String order = requestedCriteria == null || requestedOrder == null
        ? null : requestedOrder;
    final List<AuctionListItemDto> aste =
        astaService.getAuctionList(stato, criteria, order);
    String json = new Gson().toJson(aste);
    response.setContentType("application/json");
    response.setCharacterEncoding("UTF-8");
    response.getWriter().write(json);
  }

  @Override
  protected void doPost(HttpServletRequest request, HttpServletResponse response)
          throws ServletException, IOException {
    doGet(request, response);
  }

  @Inject
  private AstaService astaService;

}
