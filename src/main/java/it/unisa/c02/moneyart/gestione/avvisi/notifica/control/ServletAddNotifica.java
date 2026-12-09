package it.unisa.c02.moneyart.gestione.avvisi.notifica.control;

import it.unisa.c02.moneyart.gestione.avvisi.notifica.service.NotificaService;
import it.unisa.c02.moneyart.model.beans.Asta;
import it.unisa.c02.moneyart.model.beans.Notifica;
import it.unisa.c02.moneyart.model.beans.Rivendita;
import it.unisa.c02.moneyart.model.beans.Utente;
import java.io.IOException;
import javax.inject.Inject;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Questa servlet gestisce l'aggiunta di una notifica.
 *
 */

@WebServlet(name = "ServletAddNotifica", value = "/addNotify")
public class ServletAddNotifica extends HttpServlet {


  @Override
  protected void doGet(final HttpServletRequest request, final HttpServletResponse response)
      throws ServletException, IOException {

    final int idDestinatario = Integer.parseInt(request.getParameter("idDestinatario"));
    final Utente utente = new Utente();
    utente.setId(idDestinatario);

    //sarà uguale a -1 se notifica riferita a rivendita
    final int idAsta = Integer.parseInt(request.getParameter("idAsta"));
    final Asta asta = new Asta();
    asta.setId(idAsta);

    //sarà uguale a -1 se notifica riferita a asta
    final int idRivendita = Integer.parseInt(request.getParameter("idRivendita"));
    final Rivendita rivendita = new Rivendita();
    rivendita.setId(idRivendita);

    final Notifica.Tipo tipo = Notifica.Tipo.valueOf(request.getParameter("tipo"));

    final String contenuto = request.getParameter("contenuto");

    final boolean letta = false;

    final Notifica notifica = new Notifica(utente, asta, rivendita, tipo, contenuto, letta);

    notificaService.addNotification(notifica);
  }

  @Override
  protected void doPost(HttpServletRequest request, HttpServletResponse response)
      throws ServletException, IOException {
    doGet(request, response);
  }

  @Inject
  private NotificaService notificaService;


}
