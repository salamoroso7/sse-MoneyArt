package it.unisa.c02.moneyart.gestione.utente.control;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import it.unisa.c02.moneyart.gestione.utente.service.UtenteService;
import it.unisa.c02.moneyart.model.beans.Utente;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import javax.inject.Inject;
import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * Questa classe gestisce il login.
 *
 */

@WebServlet(name = "ServletLogin", value = "/login")
public class ServletLogin extends HttpServlet {


  @Override
  protected void doGet(HttpServletRequest request, HttpServletResponse response)
      throws ServletException, IOException {
    RequestDispatcher dispatcher = request.getRequestDispatcher("/pages/login.jsp");
    dispatcher.forward(request, response);
  }

  @Override
  protected void doPost(final HttpServletRequest request, final HttpServletResponse response)
      throws ServletException, IOException {
    final String enteredUsername = request.getParameter("username");
    final String password = request.getParameter("password");

    if (enteredUsername == null || password == null
        || enteredUsername.trim().isEmpty() || password.isEmpty()) {
      request.setAttribute("error", "Inserisci username o email e password!");
      RequestDispatcher dispatcher = request.getRequestDispatcher("/pages/login.jsp");
      dispatcher.forward(request, response);
      return;
    }

    final String username = enteredUsername.trim();
    final Utente utente = utenteService.checkUser(username, password);
    if (utente != null) {
      HttpSession oldSession = request.getSession(false);
      if (oldSession != null) {
        oldSession.invalidate();
      }
      HttpSession session = request.getSession(true);

      final Set<Integer> idAmministratori = getAdminIds();

      if (idAmministratori.contains(utente.getId())) {
        session.setAttribute("admin", true);
        session.removeAttribute("utente");
      } else {
        session.setAttribute("utente", utente);
        session.removeAttribute("admin");
      }
      final RequestDispatcher dispatcher = request.getRequestDispatcher("/pages/home.jsp");

      dispatcher.forward(request, response);
    } else {
      request.setAttribute("error", "Autenticazione fallita, riprova!");
      final RequestDispatcher dispatcher = request.getRequestDispatcher("/pages/login.jsp");
      dispatcher.forward(request, response);
    }
  }

  private Set<Integer> getAdminIds() {
    Set<Integer> cachedIds = adminIds;
    if (cachedIds != null) {
      return cachedIds;
    }

    synchronized (this) {
      cachedIds = adminIds;
      if (cachedIds != null) {
        return cachedIds;
      }

      final String filename = "/amministratori.json";
      final InputStream in = getServletContext().getResourceAsStream(filename);
      if (in == null) {
        throw new IllegalStateException("File amministratori.json non trovato");
      }
      final Type tipo = new TypeToken<Set<Integer>>() {
      }.getType();
      try (InputStreamReader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
        final Set<Integer> ids = new Gson().fromJson(reader, tipo);
        if (ids == null) {
          throw new IllegalStateException("File amministratori.json non valido");
        }
        adminIds = Collections.unmodifiableSet(new HashSet<>(ids));
        return adminIds;
      } catch (final IOException e) {
        throw new IllegalStateException("Impossibile leggere amministratori.json", e);
      }
    }

  }

  @Inject
  private UtenteService utenteService;

  private volatile Set<Integer> adminIds;
}
