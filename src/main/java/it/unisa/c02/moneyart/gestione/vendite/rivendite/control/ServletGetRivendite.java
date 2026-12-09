package it.unisa.c02.moneyart.gestione.vendite.rivendite.control;

import com.google.gson.Gson;
import it.unisa.c02.moneyart.gestione.vendite.rivendite.service.RivenditaService;
import it.unisa.c02.moneyart.model.beans.Rivendita;
import it.unisa.c02.moneyart.model.dto.ResaleListItemDto;
import java.io.IOException;
import java.util.List;
import javax.inject.Inject;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Questa servlet gestisce il recupero delle rivendite.
 *
 */

@WebServlet(name = "ServletGetRivendite", value = "/getResells")
public class ServletGetRivendite extends HttpServlet {


  @Override
  protected void doGet(final HttpServletRequest request, final HttpServletResponse response)
      throws ServletException, IOException {

    final String action = request.getParameter("action");

    Rivendita.Stato stato = null;
    boolean tutteLeRivendite = false;

    switch (action) {
      case "inCorso":
        stato = Rivendita.Stato.IN_CORSO;
        break;
      case "terminate":
        stato = Rivendita.Stato.TERMINATA;
        break;
      default:
        stato = Rivendita.Stato.IN_CORSO;
        tutteLeRivendite = true;
        break;
    }

    final boolean ajax = "XMLHttpRequest".equals(request.getHeader("X-Requested-With"));

    if (!ajax) {
      final List<Rivendita> rivendite = tutteLeRivendite
          ? rivenditaService.getResells() : rivenditaService.getResellsByState(stato);
      request.setAttribute("rivendite", rivendite);
      return;
    }

    final String criteria = request.getParameter("criteria");
    final String order = request.getParameter("order");
    final boolean sortRequested = criteria != null && order != null
        && ("Prezzo".equals(criteria) || "Followers".equals(criteria));
    final Rivendita.Stato listState = sortRequested || !tutteLeRivendite ? stato : null;
    final List<ResaleListItemDto> rivendite =
        rivenditaService.getResaleList(listState, sortRequested ? criteria : null,
            sortRequested ? order : null);
    String json = new Gson().toJson(rivendite);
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
  private RivenditaService rivenditaService;
}
