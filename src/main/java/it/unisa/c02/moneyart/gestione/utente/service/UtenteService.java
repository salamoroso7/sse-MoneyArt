package it.unisa.c02.moneyart.gestione.utente.service;

import it.unisa.c02.moneyart.model.beans.Utente;
import java.util.List;

/**
 * Classe che espone i servizi di logica di buisness di un oggetto Utente.
 *
 */
public interface UtenteService {

  Utente checkUser(final String username, final String password);

  Utente getUserInformation(final int id);

  Utente getUserInformation(final String username);

  boolean signUpUser(final Utente utente);

  void updateUser(final Utente utente);

  List<Utente> getAllUsers();

  List<Utente> getUsersSortedByFollowers(final String order);

  List<Utente> searchUsers(final String txt);

  boolean checkUsername(final String username);

  boolean checkEmail(final String email);

  boolean follow(final Utente follower, final Utente followed);

  boolean unfollow(final Utente follower);

  boolean deposit(final Utente utente, final double amount);

  boolean withdraw(final Utente utente, final double amount);

  double getBalance(final Utente utente);

  byte[] encryptPassword(final String password);



}
