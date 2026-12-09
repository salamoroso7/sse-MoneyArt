package it.unisa.c02.moneyart.gestione.opere.control;

import it.unisa.c02.moneyart.gestione.opere.service.OperaService;
import it.unisa.c02.moneyart.model.beans.Opera;
import java.io.IOException;
import javax.inject.Inject;
import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Questa servlet fornisce i dettagli di un'opera.
 */
@WebServlet(name = "ServletDettaglioOpera", value = "/artwork")
public class ServletDettaglioOpera extends HttpServlet {


  @Override
  protected void doGet(final HttpServletRequest request, final HttpServletResponse response)
      throws ServletException, IOException {

    final int id = Integer.parseInt(request.getParameter("idOpera"));

    final Opera opera = operaService.getArtwork(id);
    request.setAttribute("opera", opera);

    final RequestDispatcher dispatcher = request.getRequestDispatcher("/pages/artworkDetails.jsp");
    dispatcher.forward(request, response);

  }

  @Override
  protected void doPost(HttpServletRequest request, HttpServletResponse response)
      throws ServletException, IOException {
    doGet(request, response);
  }

  @Inject
  private OperaService operaService;

}
