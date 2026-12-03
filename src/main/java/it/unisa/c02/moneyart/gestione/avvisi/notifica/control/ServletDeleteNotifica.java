package it.unisa.c02.moneyart.gestione.avvisi.notifica.control;

import it.unisa.c02.moneyart.gestione.avvisi.notifica.service.NotificaService;
import it.unisa.c02.moneyart.model.beans.Notifica;
import java.io.IOException;
import javax.inject.Inject;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;


/**
 * Questa servlet gestisce l'eliminazione di una notifica.
 */

@WebServlet(name = "ServletDeleteNotifica", value = "/deleteNotification")
public class ServletDeleteNotifica extends HttpServlet {
  @Override
  protected void doGet(final HttpServletRequest request, final HttpServletResponse response)
      throws ServletException, IOException {
    final int idNotifica = Integer.parseInt(request.getParameter("idNotifica"));
    final Notifica notifica = new Notifica();
    notifica.setId(idNotifica);
    notificaService.deleteNotification(notifica);

  }

  @Override
  protected void doPost(HttpServletRequest request, HttpServletResponse response)
      throws ServletException, IOException {
    doGet(request, response);

  }

  @Inject
  private NotificaService notificaService;
}
