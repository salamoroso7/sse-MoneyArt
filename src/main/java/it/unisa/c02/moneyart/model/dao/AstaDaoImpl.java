package it.unisa.c02.moneyart.model.dao;

import it.unisa.c02.moneyart.model.beans.Asta;
import it.unisa.c02.moneyart.model.beans.Opera;
import it.unisa.c02.moneyart.model.dao.interfaces.AstaDao;
import it.unisa.c02.moneyart.model.dto.ArtistSummaryDto;
import it.unisa.c02.moneyart.model.dto.ArtworkSummaryDto;
import it.unisa.c02.moneyart.model.dto.AuctionListItemDto;
import it.unisa.c02.moneyart.model.dto.AuctionOfferResult;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.inject.Inject;
import javax.sql.DataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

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

  @Override
  public List<AuctionListItemDto> doRetrieveListByState(Asta.Stato s) {
    return doRetrieveList(s, null, "ASC", Integer.MAX_VALUE, 0);
  }

  @Override
  public List<AuctionListItemDto> doRetrieveListAll() {
    return doRetrieveList(null, null, "ASC", Integer.MAX_VALUE, 0);
  }

  @Override
  public List<AuctionListItemDto> doRetrieveList(Asta.Stato state, String criteria, String order,
                                                  int limit, int offset) {
    if (limit < 1 || offset < 0) {
      throw new IllegalArgumentException("Invalid auction page bounds");
    }

    final String orderBy;
    if (criteria == null || criteria.isEmpty()) {
      orderBy = "a.id";
    } else if ("Prezzo".equals(criteria)) {
      orderBy = "prezzo_corrente";
    } else if ("Followers".equals(criteria)) {
      orderBy = "numero_followers";
    } else if ("Scadenza".equals(criteria)) {
      orderBy = "a.data_fine";
    } else {
      throw new IllegalArgumentException("Unsupported auction sort criteria");
    }

    final String direction = order == null || order.isEmpty() ? "ASC" : order;
    if (!"ASC".equalsIgnoreCase(direction) && !"DESC".equalsIgnoreCase(direction)) {
      throw new IllegalArgumentException("Unsupported auction sort direction");
    }

    final String whereClause = state == null ? "" : " WHERE a.stato = ? ";
    String sql = "SELECT a.id AS asta_id, a.data_fine, a.stato AS asta_stato, "
        + "o.id AS opera_id, o.nome AS opera_nome, "
        + "artista.id AS artista_id, artista.username AS artista_username, "
        + "(SELECT COUNT(*) FROM utente follower "
        + "WHERE follower.id_seguito = artista.id) AS numero_followers, "
        + "(SELECT MAX(p.offerta) FROM partecipazione p "
        + "WHERE p.id_asta = a.id) AS prezzo_corrente "
        + "FROM asta a "
        + "JOIN opera o ON o.id = a.id_opera "
        + "JOIN utente artista ON artista.id = o.id_artista "
        + whereClause
        + " ORDER BY " + orderBy + " " + direction.toUpperCase()
        + ", a.id ASC LIMIT ? OFFSET ?";

    List<AuctionListItemDto> auctionItems = new ArrayList<>();
    try (Connection connection = ds.getConnection();
         PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
      int parameterIndex = 1;
      if (state != null) {
        preparedStatement.setString(parameterIndex++, state.name());
      }
      preparedStatement.setInt(parameterIndex++, limit);
      preparedStatement.setInt(parameterIndex, offset);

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
          auctionItems.add(new AuctionListItemDto(
              rs.getObject("asta_id", Integer.class),
              rs.getObject("data_fine", Date.class),
              Asta.Stato.valueOf(rs.getObject("asta_stato", String.class).toUpperCase()),
              artwork,
              rs.getObject("prezzo_corrente", Double.class)
          ));
        }
      }
    } catch (SQLException e) {
      throw new IllegalStateException("Unable to retrieve auction list", e);
    }

    return auctionItems;
  }

  @Override
  public AuctionOfferResult doPlaceOffer(int auctionId, int userId, BigDecimal amount) {
    if (auctionId <= 0 || userId <= 0 || amount == null || amount.signum() <= 0
        || !Double.isFinite(amount.doubleValue()) || amount.doubleValue() <= 0) {
      return AuctionOfferResult.INVALID_AMOUNT;
    }

    try (Connection connection = ds.getConnection()) {
      connection.setAutoCommit(false);
      try {
        final String auctionSql = "SELECT stato, data_fine < CURRENT_DATE() AS scaduta "
            + "FROM asta WHERE id = ? FOR UPDATE";
        String state;
        boolean expired;
        try (PreparedStatement statement = connection.prepareStatement(auctionSql)) {
          statement.setQueryTimeout(5);
          statement.setInt(1, auctionId);
          try (ResultSet resultSet = statement.executeQuery()) {
            if (!resultSet.next()) {
              rollback(connection, null);
              return AuctionOfferResult.AUCTION_NOT_FOUND;
            }
            state = resultSet.getString("stato");
            expired = resultSet.getBoolean("scaduta");
          }
        }
        if (!Asta.Stato.IN_CORSO.name().equals(state) || expired) {
          rollback(connection, null);
          return AuctionOfferResult.AUCTION_CLOSED;
        }

        Integer previousBidderId = null;
        BigDecimal previousAmount = null;
        final String bestOfferSql = "SELECT id_utente, offerta FROM partecipazione "
            + "WHERE id_asta = ? ORDER BY offerta DESC, id DESC LIMIT 1";
        try (PreparedStatement statement = connection.prepareStatement(bestOfferSql)) {
          statement.setQueryTimeout(5);
          statement.setInt(1, auctionId);
          try (ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
              previousBidderId = resultSet.getInt("id_utente");
              previousAmount = resultSet.getBigDecimal("offerta");
            }
          }
        }
        if (previousAmount != null && amount.compareTo(previousAmount) <= 0) {
          rollback(connection, null);
          return AuctionOfferResult.OFFER_NOT_HIGHER;
        }

        final Map<Integer, BigDecimal> balances =
            lockUserBalances(connection, userId, previousBidderId);
        final BigDecimal bidderBalance = balances.get(userId);
        if (bidderBalance == null) {
          rollback(connection, null);
          return AuctionOfferResult.USER_NOT_FOUND;
        }
        if (previousBidderId != null && !balances.containsKey(previousBidderId)) {
          throw new SQLException("Previous bidder no longer exists");
        }

        final BigDecimal availableBalance = previousBidderId != null
            && previousBidderId == userId
            ? bidderBalance.add(previousAmount) : bidderBalance;
        if (availableBalance.compareTo(amount) < 0) {
          rollback(connection, null);
          return AuctionOfferResult.INSUFFICIENT_FUNDS;
        }

        if (previousBidderId != null && previousBidderId == userId) {
          updateBalance(connection, userId, bidderBalance.add(previousAmount).subtract(amount));
        } else {
          if (previousBidderId != null) {
            updateBalance(connection, previousBidderId,
                balances.get(previousBidderId).add(previousAmount));
          }
          updateBalance(connection, userId, bidderBalance.subtract(amount));
        }

        final String insertOfferSql =
            "INSERT INTO partecipazione (id_utente, id_asta, offerta) VALUES (?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(insertOfferSql)) {
          statement.setQueryTimeout(5);
          statement.setInt(1, userId);
          statement.setInt(2, auctionId);
          statement.setBigDecimal(3, amount);
          statement.executeUpdate();
        }

        if (previousBidderId != null) {
          final String notificationSql = "INSERT INTO notifica "
              + "(id_utente, id_asta, id_rivendita, letta, tipo, contenuto) "
              + "VALUES (?, ?, NULL, FALSE, 'SUPERATO', ?)";
          try (PreparedStatement statement = connection.prepareStatement(notificationSql)) {
            statement.setQueryTimeout(5);
            statement.setInt(1, previousBidderId);
            statement.setInt(2, auctionId);
            statement.setString(3, "La tua offerta è stata superata.");
            statement.executeUpdate();
          }
        }

        connection.commit();
        return AuctionOfferResult.ACCEPTED;
      } catch (SQLException e) {
        rollback(connection, e);
        throw e;
      } catch (RuntimeException e) {
        rollback(connection, e);
        throw e;
      }
    } catch (SQLException e) {
      LOGGER.error("Unable to place offer (auctionId={}, userId={})", auctionId, userId, e);
      throw new IllegalStateException("Unable to place auction offer", e);
    }
  }

  private Map<Integer, BigDecimal> lockUserBalances(Connection connection, int userId,
                                                     Integer previousBidderId)
      throws SQLException {
    final String sql = "SELECT id, saldo FROM utente WHERE id IN (?, ?) ORDER BY id FOR UPDATE";
    final Map<Integer, BigDecimal> balances = new HashMap<>();
    try (PreparedStatement statement = connection.prepareStatement(sql)) {
      statement.setQueryTimeout(5);
      statement.setInt(1, userId);
      statement.setInt(2, previousBidderId == null ? userId : previousBidderId);
      try (ResultSet resultSet = statement.executeQuery()) {
        while (resultSet.next()) {
          balances.put(resultSet.getInt("id"), resultSet.getBigDecimal("saldo"));
        }
      }
    }
    return balances;
  }

  private void updateBalance(Connection connection, int userId, BigDecimal balance)
      throws SQLException {
    final String sql = "UPDATE utente SET saldo = ? WHERE id = ?";
    try (PreparedStatement statement = connection.prepareStatement(sql)) {
      statement.setQueryTimeout(5);
      statement.setBigDecimal(1, balance);
      statement.setInt(2, userId);
      if (statement.executeUpdate() != 1) {
        throw new SQLException("Unable to update user balance");
      }
    }
  }

  private void rollback(Connection connection, Throwable cause) throws SQLException {
    try {
      connection.rollback();
    } catch (SQLException rollbackError) {
      if (cause == null) {
        throw rollbackError;
      }
      cause.addSuppressed(rollbackError);
    }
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

  private static final Logger LOGGER = LoggerFactory.getLogger(AstaDaoImpl.class);
  private static final String TABLE_NAME = "asta";
}