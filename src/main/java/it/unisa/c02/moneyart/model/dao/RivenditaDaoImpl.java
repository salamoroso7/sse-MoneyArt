package it.unisa.c02.moneyart.model.dao;

import it.unisa.c02.moneyart.model.beans.Opera;
import it.unisa.c02.moneyart.model.beans.Rivendita;
import it.unisa.c02.moneyart.model.dao.interfaces.RivenditaDao;
import it.unisa.c02.moneyart.model.dto.ArtistSummaryDto;
import it.unisa.c02.moneyart.model.dto.ArtworkSummaryDto;
import it.unisa.c02.moneyart.model.dto.ResaleListItemDto;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import javax.inject.Inject;
import javax.sql.DataSource;

/**
 * Implementa la classe che esplicita i metodi
 * definiti nell'intefaccia RivenditaDao.
 */
public class RivenditaDaoImpl implements RivenditaDao {


  public RivenditaDaoImpl() {

  }

  /**
   * Costruttore, permette di specificare il datasource utilizzato.
   *
   * @param ds il datasource utilizzato
   */
  public RivenditaDaoImpl(DataSource ds) {
    this.ds = ds;
  }

  /**
   * Inserisce un item del database.
   *
   * @param item l'oggetto da inserire nel database
   */
  @Override
  public boolean doCreate(final Rivendita item) {
    final String sql =
        "INSERT INTO " + TABLE_NAME
            + "(id_opera, prezzo, stato) "
            + " VALUES(?, ? , ?) ";


    try (final Connection connection = ds.getConnection();
         final PreparedStatement preparedStatement = connection.prepareStatement(sql,
             PreparedStatement.RETURN_GENERATED_KEYS)) {
      preparedStatement.setObject(1, item.getOpera().getId(), Types.INTEGER);
      preparedStatement.setObject(2, item.getPrezzo(), Types.DOUBLE);
      preparedStatement.setObject(3, item.getStato().toString().toLowerCase(), Types.VARCHAR);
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
   * Ricerca nel database un item tramite un identificativo univoco.
   *
   * @param id l'identificativo dell'item
   * @return item trovato nel database
   */
  @Override
  public Rivendita doRetrieveById(final int id) {
    final String sql =
        "select id, id_opera, prezzo, stato from " + TABLE_NAME
            + " where id = ? ";
    Rivendita rivendita = null;

    try (final Connection connection = ds.getConnection();
         final PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
      preparedStatement.setInt(1, id);

      ResultSet rs = preparedStatement.executeQuery();

      rivendita = getSingleResultFromResultSet(rs);

    } catch (final SQLException e) {
      e.printStackTrace();
    }

    return rivendita;
  }

  /**
   * Ricerca nel database tutti gli item,
   * eventualmente ordinati tramite un filtro.
   *
   * @param filter filtro di ordinamento delle tuple
   * @return lista di item trovata nel database
   */
  @Override
  public List<Rivendita> doRetrieveAll(final String filter) {
    String sql =
        "select id, id_opera, prezzo, stato from " + TABLE_NAME;
    List<Rivendita> rivendite = null;

    if (filter != null && !filter.equals("")) {
      sql += " ORDER BY " + filter;
    }

    try (final Connection connection = ds.getConnection();
         final PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

      ResultSet rs = preparedStatement.executeQuery();
      rivendite = getMultipleResultFromResultSet(rs);

    } catch (final SQLException e) {
      e.printStackTrace();
    }

    return rivendite;
  }

  /**
   * Aggiorna l'item bel database.
   *
   * @param item l'item da aggiornare
   */
  @Override
  public void doUpdate(final Rivendita item) {
    final String sql =
        "UPDATE " + TABLE_NAME
            + " set id_opera = ?,prezzo = ?, stato = ?"
            + " where id = ?";


    try (final Connection connection = ds.getConnection();
         final PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
      preparedStatement.setObject(1, item.getOpera().getId(), Types.INTEGER);
      preparedStatement.setObject(2, item.getPrezzo(), Types.DOUBLE);
      preparedStatement.setObject(3, item.getStato().toString().toLowerCase(), Types.VARCHAR);
      preparedStatement.setObject(4, item.getId(), Types.INTEGER);
      preparedStatement.executeUpdate();

    } catch (final SQLException e) {
      e.printStackTrace();
    }
  }

  /**
   * Elimina item dal database.
   *
   * @param item l'item da eliminare
   */
  @Override
  public void doDelete(final Rivendita item) {
    final String sql =
        "delete from " + TABLE_NAME
            + " where id = ? ";


    try (final Connection connection = ds.getConnection();
         final PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
      preparedStatement.setObject(1, item.getId(), Types.INTEGER);

      preparedStatement.executeUpdate();


    } catch (final SQLException e) {
      e.printStackTrace();
    }
  }

  /**
   * Ricerca nel database tutti gli item
   * con un determinato stato.
   *
   * @param s stato ricercato
   * @return lista di item trovata nel database
   */
  @Override
  public List<Rivendita> doRetrieveByStato(final Rivendita.Stato s) {
    final String sql =
        "select id, id_opera, prezzo, stato from " + TABLE_NAME
            + " where stato = ? ";

    List<Rivendita> rivendite = null;

    try (final Connection connection = ds.getConnection();
         final PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

      preparedStatement.setObject(1, s.toString().toUpperCase(), Types.VARCHAR);
      ResultSet rs = preparedStatement.executeQuery();
      rivendite = getMultipleResultFromResultSet(rs);

      return rivendite;

    } catch (final SQLException e) {
      e.printStackTrace();
    }

    return  rivendite;
  }

  @Override
  public List<ResaleListItemDto> doRetrieveListByState(Rivendita.Stato s) {
    return doRetrieveList(" WHERE r.stato = ? ", s);
  }

  @Override
  public List<ResaleListItemDto> doRetrieveListAll() {
    return doRetrieveList("", null);
  }

  private List<ResaleListItemDto> doRetrieveList(String whereClause, Rivendita.Stato state) {
    String sql = "SELECT r.id AS rivendita_id, r.prezzo AS prezzo, "
        + "r.stato AS rivendita_stato, o.id AS opera_id, o.nome AS opera_nome, "
        + "artista.id AS artista_id, artista.username AS artista_username, "
        + "COALESCE(follower_count.numero, 0) AS numero_followers "
        + "FROM rivendita r "
        + "JOIN opera o ON o.id = r.id_opera "
        + "JOIN utente artista ON artista.id = o.id_artista "
        + "LEFT JOIN (SELECT id_seguito, COUNT(*) AS numero "
        + "FROM utente WHERE id_seguito IS NOT NULL GROUP BY id_seguito) follower_count "
        + "ON follower_count.id_seguito = artista.id "
        + whereClause
        + " ORDER BY r.id";

    List<ResaleListItemDto> resaleItems = new ArrayList<>();
    try (Connection connection = ds.getConnection();
         PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
      if (state != null) {
        preparedStatement.setString(1, state.name());
      }

      try (ResultSet rs = preparedStatement.executeQuery()) {
        while (rs.next()) {
          ArtistSummaryDto artist = new ArtistSummaryDto(
              rs.getObject("artista_id", Integer.class),
              rs.getObject("artista_username", String.class),
              rs.getInt("numero_followers")
          );
          ArtworkSummaryDto artwork = new ArtworkSummaryDto(
              rs.getObject("opera_id", Integer.class),
              rs.getObject("opera_nome", String.class),
              artist
          );
          resaleItems.add(new ResaleListItemDto(
              rs.getObject("rivendita_id", Integer.class),
              Rivendita.Stato.valueOf(
                  rs.getObject("rivendita_stato", String.class).toUpperCase()),
              artwork,
              rs.getDouble("prezzo")
          ));
        }
      }
    } catch (SQLException e) {
      throw new IllegalStateException("Unable to retrieve resale list", e);
    }

    return resaleItems;
  }

  /**
   * Metodo privato per restituire un singolo oggetto Rivendita dopo aver
   * effettuato un'interrogazione al db.
   *
   * @param rs il ResultSet
   * @return l'oggetto Segnalazione
   * @throws SQLException l'eccezione sql lanciata in caso di errore
   */
  private Rivendita getSingleResultFromResultSet(final ResultSet rs) throws SQLException {
    Rivendita rivendita = null;
    if (rs.next()) {
      rivendita = new Rivendita();
      rivendita.setId(rs.getObject("id", Integer.class));

      final Opera opera = new Opera();
      opera.setId(rs.getObject("id_opera", Integer.class));
      rivendita.setOpera(opera);

      rivendita.setPrezzo(rs.getObject("prezzo", Double.class));
      rivendita.setStato(Rivendita.Stato.valueOf(rs.getObject("stato", String.class)
          .toUpperCase()));
    }
    return rivendita;
  }

  /**
   * Metodo privato per restituire una collezione di oggetti Rivendita
   * dopo aver effettuato un'interrogazione al db.
   *
   * @param rs il ResultSet
   * @return la collezione di oggetti Segnalazione
   * @throws SQLException l'eccezione sql lanciata in caso di errore
   */
  private List<Rivendita> getMultipleResultFromResultSet(final ResultSet rs) throws SQLException {
    final List<Rivendita> rivendite = new ArrayList<>();
    while (rs.next()) {
      final Rivendita rivendita = new Rivendita();
      rivendita.setId(rs.getObject("id", Integer.class));

      final Opera opera = new Opera();
      opera.setId(rs.getObject("id_opera", Integer.class));
      rivendita.setOpera(opera);

      rivendita.setPrezzo(rs.getObject("prezzo", Double.class));
      rivendita.setStato(Rivendita.Stato.valueOf(rs.getObject("stato", String.class)
          .toUpperCase()));
      rivendite.add(rivendita);

    }
    return rivendite;
  }

  @Inject
  private DataSource ds;

  private static final String TABLE_NAME = "rivendita";
}
