package it.unisa.c02.moneyart.gestione.vendite.aste.control;

import com.google.gson.Gson;
import it.unisa.c02.moneyart.gestione.vendite.aste.service.AstaService;
import it.unisa.c02.moneyart.model.beans.Asta;
import it.unisa.c02.moneyart.model.beans.Partecipazione;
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

    List<Asta> aste = null;

    Asta.Stato stato = null;

    switch (action) {
      case "inCorso":
        stato = Asta.Stato.IN_CORSO;
        aste = astaService.getAuctionsByState(stato);
        break;
      case "terminate":
        stato = Asta.Stato.TERMINATA;
        aste = astaService.getAuctionsByState(stato);
        break;
      default:
        aste = astaService.getAllAuctions();
        break;
    }

    final boolean ajax = "XMLHttpRequest".equals(request.getHeader("X-Requested-With"));

    if (ajax) {

      final String criteria = request.getParameter("criteria");
      final String order = request.getParameter("order");


      if (criteria != null && order != null) {

        List<Asta> asteFiltrate = null;

        switch (criteria) {
          case "Prezzo":
            asteFiltrate = astaService.getAuctionsSortedByPrice(order, stato);
            break;
          case "Followers":
            asteFiltrate = astaService.getAuctionsSortedByArtistFollowers(order, stato);
            break;
          case "Scadenza":
            asteFiltrate = astaService.getAuctionsSortedByExpirationTime(order, stato);
            break;
          default:
            asteFiltrate = aste;
            break;
        }

        for (final Asta asta : asteFiltrate) {

          final List<Partecipazione> partecipazioni = asta.getPartecipazioni();
          for (final Partecipazione p : partecipazioni) {
            p.setAsta(null);
          }
          asta.setNotifiche(null);
          asta.setSegnalazioni(null);
        }

        final String jsonFiltrato = new Gson().toJson(asteFiltrate);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(jsonFiltrato);

      } else {

        for (final Asta asta : aste) {
          final List<Partecipazione> partecipazioni = asta.getPartecipazioni();
          for (final Partecipazione p : partecipazioni) {
            p.setAsta(null);
          }
          asta.setNotifiche(null);
          asta.setSegnalazioni(null);
        }

        final String json = new Gson().toJson(aste);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(json);
      }
    } else {
      request.setAttribute("aste", aste);
    }
  }

  @Override
  protected void doPost(HttpServletRequest request, HttpServletResponse response)
          throws ServletException, IOException {
    doGet(request, response);
  }

  @Inject
  private AstaService astaService;

}
