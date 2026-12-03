package it.unisa.c02.moneyart.model.dao;

import it.unisa.c02.moneyart.model.beans.Asta;
import it.unisa.c02.moneyart.model.beans.Opera;
import it.unisa.c02.moneyart.model.dao.interfaces.AstaDao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.inject.Inject;
import javax.sql.DataSource;

/**
 * Implementa la classe che esplicita i metodi
 * definiti nell'interfaccia AstaDao.
 */
public class AstaDaoImpl implements AstaDao {


  public AstaDaoImpl() {

  }

  /**
   * Costruttore, permette di specificare il datasource utilizzato.
   *
   * @param ds il datasource utilizzato
   */
  public AstaDaoImpl(DataSource ds) {
    this.ds = ds;
  }

  /**
   * Inserisce un item nel database.
   *
   * @param item l'oggetto da inserire nel database
   */
  @Override
  public boolean doCreate(final Asta item) {

    final String sql = "INSERT INTO " + TABLE_NAME
        + "(id_opera, data_inizio, data_fine, stato) "
        + "VALUES(?, ?, ?, ?)";

    try (final Connection connection = ds.getConnection();
         final PreparedStatement preparedStatement = connection.prepareStatement(sql,
             PreparedStatement.RETURN_GENERATED_KEYS)) {
      preparedStatement.setObject(1, item.getOpera().getId(), Types.INTEGER);
      preparedStatement.setObject(2, item.getDataInizio(), Types.DATE);
      preparedStatement.setObject(3, item.getDataFine(), Types.DATE);
      preparedStatement.setObject(4, item.getStato().toString(), Types.VARCHAR);

      preparedStatement.executeUpdate();
      final ResultSet resultSet = preparedStatement.getGeneratedKeys();
      resultSet.next();
      item.setId(resultSet.getInt(1));
      return true;
    } catch (final SQLException e) {
      e.printStackTrace();

    }
    return false;
  }

  /**
   * Ricerca nel database un item tramite un identificativo unico.
   *
   * @param id l'identificativo dell'item
   * @return l'item trovato nel database
   */
  @Override
  public Asta doRetrieveById(final int id) {
    final String sql = "SELECT id, id_opera, data_inizio, data_fine, stato FROM " + TABLE_NAME
        + " WHERE id = ?";

    Asta asta = null;

    try (final Connection connection = ds.getConnection();
         final PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

      preparedStatement.setInt(1, id);

      final ResultSet rs = preparedStatement.executeQuery();

      if (rs.next()) {
        asta = new Asta();

        asta.setId(rs.getObject("id", Integer.class));
        final Opera opera = new Opera();
        opera.setId(rs.getObject("id_opera", Integer.class));
        asta.setOpera(opera);
        asta.setDataInizio(rs.getObject("data_inizio", Date.class));
        asta.setDataFine(rs.getObject("data_fine", Date.class));
        asta.setStato(Asta.Stato.valueOf(rs.getObject("stato", String.class).toUpperCase()));
      }

    } catch (final SQLException e) {
      e.printStackTrace();
    }

    return asta;
  }

  /**
   * Ricerca nel database tutti gli item, eventualmente ordinati
   * tramite un filtro.
   *
   * @param filter filtro di ordinamento delle tuple
   * @return la collezione di item trovata nel database
   */
  @Override
  public List<Asta> doRetrieveAll(final String filter) {
    String sql = "SELECT id, id_opera, data_inizio, data_fine, stato FROM " + TABLE_NAME;

    if (filter != null && !filter.equals("")) {
      sql += " ORDER BY " + filter;
    }

    final List<Asta> aste = new ArrayList<>();

    try (final Connection connection = ds.getConnection();
         final Statement statement = connection.createStatement()) {

      final ResultSet rs = statement.executeQuery(sql);

      while (rs.next()) {
        final Asta asta = new Asta();

        asta.setId(rs.getObject("id", Integer.class));
        final Opera opera = new Opera();
        opera.setId(rs.getObject("id_opera", Integer.class));
        asta.setOpera(opera);
        asta.setDataInizio(rs.getObject("data_inizio", Date.class));
        asta.setDataFine(rs.getObject("data_fine", Date.class));
        asta.setStato(Asta.Stato.valueOf(rs.getObject("stato", String.class).toUpperCase()));

        aste.add(asta);
      }

    } catch (final SQLException e) {
      e.printStackTrace();
    }

    return aste;
  }

  /**
   * Aggiorna l'item nel database.
   *
   * @param item l'item da aggiornare
   */
  @Override
  public void doUpdate(final Asta item) {
    final String sql = "UPDATE " + TABLE_NAME
        + " SET id_opera = ?, data_inizio = ?, data_fine = ?, stato = ? WHERE id = ?";

    try (final Connection connection = ds.getConnection();
         final PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
      preparedStatement.setObject(1, item.getOpera().getId(), Types.INTEGER);
      preparedStatement.setObject(2, item.getDataInizio(), Types.DATE);
      preparedStatement.setObject(3, item.getDataFine(), Types.DATE);
      preparedStatement.setObject(4, item.getStato().toString().toUpperCase(), Types.VARCHAR);

      preparedStatement.setObject(5, item.getId(), Types.INTEGER);

      preparedStatement.executeUpdate();
    } catch (final SQLException e) {
      e.printStackTrace();
    }
  }

  /**
   * Elimina l'item dal database.
   *
   * @param item l'item da eliminare
   */
  @Override
  public void doDelete(final Asta item) {
    final String sql = "DELETE FROM " + TABLE_NAME
        + " WHERE id = ?";

    try (final Connection connection = ds.getConnection();
         final PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
      preparedStatement.setObject(1, item.getId(), Types.INTEGER);

      preparedStatement.executeUpdate();
    } catch (final SQLException e) {
      e.printStackTrace();
    }

  }

  /**
   * Restituisce tutte le aste che si trovano nello stato specificato.
   *
   * @param s lo stato in cui si devono trovare le aste cercate
   * @return tutte le aste che si trovano nello stato s
   */
  @Override
  public List<Asta> doRetrieveByStato(final Asta.Stato s) {
    final String sql = "SELECT id, id_opera, data_inizio, data_fine, stato FROM " + TABLE_NAME
        + " WHERE stato = ?";

    final List<Asta> aste = new ArrayList<>();

    try (final Connection connection = ds.getConnection();
         final PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

      preparedStatement.setObject(1, s.toString().toUpperCase(), Types.VARCHAR);

      final ResultSet rs = preparedStatement.executeQuery();

      while (rs.next()) {
        final Asta asta = new Asta();

        asta.setId(rs.getObject("id", Integer.class));
        final Opera opera = new Opera();
        opera.setId(rs.getObject("id_opera", Integer.class));
        asta.setOpera(opera);
        asta.setDataInizio(rs.getObject("data_inizio", Date.class));
        asta.setDataFine(rs.getObject("data_fine", Date.class));
        asta.setStato(Asta.Stato.valueOf(rs.getObject("stato", String.class).toUpperCase()));

        aste.add(asta);
      }

    } catch (final SQLException e) {
      e.printStackTrace();
    }

    return aste;
  }

  /**
   * Restituisce le aste associate ad una specifica opera.
   *
   * @param id l'identificativo dell'opera di cui si vogliono recuperare le aste
   * @return le aste associate all'opera specificata
   */
  @Override
  public List<Asta> doRetrieveByOperaId(final int id) {
    final String sql = "SELECT id, id_opera, data_inizio, data_fine, stato FROM " + TABLE_NAME
        + " WHERE id_opera = ?";

    final List<Asta> aste = new ArrayList<>();

    try (final Connection connection = ds.getConnection();
         final PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

      preparedStatement.setObject(1, id, Types.INTEGER);

      final ResultSet rs = preparedStatement.executeQuery();

      while (rs.next()) {
        final Asta asta = new Asta();

        asta.setId(rs.getObject("id", Integer.class));
        final Opera opera = new Opera();
        //opera.setId(rs.getObject("id_opera", Integer.class));
        opera.setId(id);
        asta.setOpera(opera);
        asta.setDataInizio(rs.getObject("data_inizio", Date.class));
        asta.setDataFine(rs.getObject("data_fine", Date.class));
        asta.setStato(Asta.Stato.valueOf(rs.getObject("stato", String.class).toUpperCase()));

        aste.add(asta);
      }

    } catch (final SQLException e) {
      e.printStackTrace();
    }

    return aste;
  }

  @Inject
  private DataSource ds;

  private static final String TABLE_NAME = "asta";
}