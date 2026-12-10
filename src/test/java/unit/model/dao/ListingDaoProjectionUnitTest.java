package unit.model.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import it.unisa.c02.moneyart.model.beans.Asta;
import it.unisa.c02.moneyart.model.beans.Rivendita;
import it.unisa.c02.moneyart.model.dao.AstaDaoImpl;
import it.unisa.c02.moneyart.model.dao.RivenditaDaoImpl;
import it.unisa.c02.moneyart.model.dto.AuctionListItemDto;
import it.unisa.c02.moneyart.model.dto.ResaleListItemDto;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import javax.sql.DataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ListingDaoProjectionUnitTest {

  @Mock
  private DataSource dataSource;
  @Mock
  private Connection connection;
  @Mock
  private PreparedStatement preparedStatement;
  @Mock
  private ResultSet resultSet;

  @BeforeEach
  void setUp() throws SQLException {
    when(dataSource.getConnection()).thenReturn(connection);
    when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);
    when(preparedStatement.executeQuery()).thenReturn(resultSet);
  }

  @Test
  void auctionListUsesAProjectionAndKeepsMissingCurrentPriceNull() throws SQLException {
    Date endDate = Date.valueOf("2026-12-31");
    when(resultSet.next()).thenReturn(true, false);
    when(resultSet.getObject("asta_id", Integer.class)).thenReturn(7);
    when(resultSet.getObject("data_fine", java.util.Date.class)).thenReturn(endDate);
    when(resultSet.getObject("asta_stato", String.class)).thenReturn("IN_CORSO");
    when(resultSet.getObject("opera_id", Integer.class)).thenReturn(11);
    when(resultSet.getObject("opera_nome", String.class)).thenReturn("Opera");
    when(resultSet.getObject("artista_id", Integer.class)).thenReturn(13);
    when(resultSet.getObject("artista_username", String.class)).thenReturn("artista");
    when(resultSet.getInt("numero_followers")).thenReturn(3);
    when(resultSet.getObject("prezzo_corrente", Double.class)).thenReturn(null);

    List<AuctionListItemDto> result =
        new AstaDaoImpl(dataSource).doRetrieveListByState(Asta.Stato.IN_CORSO);

    assertEquals(1, result.size());
    assertEquals(7, result.get(0).getId());
    assertEquals(endDate, result.get(0).getDataFine());
    assertEquals(11, result.get(0).getOpera().getId());
    assertEquals("artista", result.get(0).getOpera().getArtista().getUsername());
    assertEquals(3, result.get(0).getOpera().getArtista().getNumFollowers());
    assertNull(result.get(0).getPrezzoCorrente());
    verify(preparedStatement).setString(1, "IN_CORSO");

    ArgumentCaptor<String> query = ArgumentCaptor.forClass(String.class);
    verify(connection).prepareStatement(query.capture());
    assertFalse(query.getValue().contains("SELECT *"));
    assertFalse(query.getValue().toLowerCase().contains("immagine"));
  }

  @Test
  void resaleListUsesAProjectionAndMapsItsPrice() throws SQLException {
    when(resultSet.next()).thenReturn(true, false);
    when(resultSet.getObject("rivendita_id", Integer.class)).thenReturn(17);
    when(resultSet.getObject("rivendita_stato", String.class)).thenReturn("IN_CORSO");
    when(resultSet.getObject("opera_id", Integer.class)).thenReturn(19);
    when(resultSet.getObject("opera_nome", String.class)).thenReturn("Opera in vendita");
    when(resultSet.getObject("artista_id", Integer.class)).thenReturn(23);
    when(resultSet.getObject("artista_username", String.class)).thenReturn("artista");
    when(resultSet.getInt("numero_followers")).thenReturn(4);
    when(resultSet.getDouble("prezzo")).thenReturn(32.5);

    List<ResaleListItemDto> result =
        new RivenditaDaoImpl(dataSource).doRetrieveListByState(Rivendita.Stato.IN_CORSO);

    assertEquals(1, result.size());
    assertEquals(17, result.get(0).getId());
    assertEquals(Rivendita.Stato.IN_CORSO, result.get(0).getStato());
    assertEquals(19, result.get(0).getOpera().getId());
    assertEquals("Opera in vendita", result.get(0).getOpera().getNome());
    assertEquals(32.5, result.get(0).getPrezzo());
    verify(preparedStatement).setString(1, "IN_CORSO");

    ArgumentCaptor<String> query = ArgumentCaptor.forClass(String.class);
    verify(connection).prepareStatement(query.capture());
    assertFalse(query.getValue().contains("SELECT *"));
    assertFalse(query.getValue().toLowerCase().contains("immagine"));
  }
}
