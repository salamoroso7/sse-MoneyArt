package it.unisa.c02.moneyart.utils.timers;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.sql.Blob;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.sql.DataSource;

/**
 * DAO per la persistenza dei task temporizzati.
 */
public class TimedObjectDaoImpl implements TimedObjectDao {

  public TimedObjectDaoImpl(final DataSource ds) {
    this.ds = ds;
  }

  @Override
  public boolean doCreate(final TimedObject item) {
    final String sql = "INSERT INTO " + TABLE_NAME
        + "(attribute, task_type, task_date) VALUES(?, ?, ?)";
    try (final Connection connection = ds.getConnection();
         final PreparedStatement statement = connection.prepareStatement(sql,
             PreparedStatement.RETURN_GENERATED_KEYS)) {
      statement.setBytes(1, serialize(item.getAttribute()));
      statement.setObject(2, item.getTaskType(), Types.VARCHAR);
      statement.setObject(3, item.getTaskDate(), Types.TIMESTAMP);
      statement.executeUpdate();
      try (final ResultSet keys = statement.getGeneratedKeys()) {
        if (!keys.next()) {
          throw new SQLException("Timer insert did not return a generated id");
        }
        item.setId(keys.getInt(1));
      }
      return true;
    } catch (final SQLException | IOException e) {
      LOGGER.log(Level.SEVERE, "Unable to persist timed task type=" + item.getTaskType(), e);
      return false;
    }
  }

  @Override
  public TimedObject doRetrieveById(final int id) {
    final String sql = "SELECT id, attribute, task_type, task_date FROM " + TABLE_NAME
        + " WHERE id = ?";
    try (final Connection connection = ds.getConnection();
         final PreparedStatement statement = connection.prepareStatement(sql)) {
      statement.setInt(1, id);
      try (final ResultSet resultSet = statement.executeQuery()) {
        return resultSet.next() ? map(resultSet) : null;
      }
    } catch (final SQLException | IOException | ClassNotFoundException e) {
      LOGGER.log(Level.SEVERE, "Unable to retrieve timed task id=" + id, e);
      return null;
    }
  }

  @Override
  public List<TimedObject> doRetrieveAll(final String filter) {
    final String ordering = "id".equalsIgnoreCase(filter) ? " ORDER BY id" : "";
    final String sql = "SELECT id, attribute, task_type, task_date FROM " + TABLE_NAME + ordering;
    final List<TimedObject> timedObjects = new ArrayList<>();
    try (final Connection connection = ds.getConnection();
         final PreparedStatement statement = connection.prepareStatement(sql);
         final ResultSet resultSet = statement.executeQuery()) {
      while (resultSet.next()) {
        timedObjects.add(map(resultSet));
      }
      return timedObjects;
    } catch (final SQLException | IOException | ClassNotFoundException e) {
      LOGGER.log(Level.SEVERE, "Unable to retrieve persisted timed tasks", e);
      return null;
    }
  }

  @Override
  public void doUpdate(final TimedObject item) {
    final String sql = "UPDATE " + TABLE_NAME
        + " SET attribute = ?, task_type = ?, task_date = ? WHERE id = ?";
    try (final Connection connection = ds.getConnection();
         final PreparedStatement statement = connection.prepareStatement(sql)) {
      statement.setBytes(1, serialize(item.getAttribute()));
      statement.setObject(2, item.getTaskType(), Types.VARCHAR);
      statement.setObject(3, item.getTaskDate(), Types.TIMESTAMP);
      statement.setObject(4, item.getId(), Types.INTEGER);
      statement.executeUpdate();
    } catch (final SQLException | IOException e) {
      LOGGER.log(Level.SEVERE, "Unable to update timed task id=" + item.getId(), e);
    }
  }

  @Override
  public void doDelete(final TimedObject item) {
    final String sql = "DELETE FROM " + TABLE_NAME + " WHERE id = ?";
    try (final Connection connection = ds.getConnection();
         final PreparedStatement statement = connection.prepareStatement(sql)) {
      statement.setObject(1, item.getId(), Types.INTEGER);
      statement.executeUpdate();
    } catch (final SQLException e) {
      LOGGER.log(Level.SEVERE, "Unable to delete timed task id=" + item.getId(), e);
    }
  }

  private TimedObject map(final ResultSet resultSet)
      throws SQLException, IOException, ClassNotFoundException {
    final TimedObject timedObject = new TimedObject();
    timedObject.setId(resultSet.getObject("id", Integer.class));
    timedObject.setAttribute(deserialize(resultSet.getBlob("attribute")));
    timedObject.setTaskType(resultSet.getString("task_type"));
    final Timestamp taskDate = resultSet.getTimestamp("task_date");
    timedObject.setTaskDate(taskDate == null ? null : new Date(taskDate.getTime()));
    return timedObject;
  }

  private byte[] serialize(final Serializable attribute) throws IOException {
    try (final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
         final ObjectOutputStream output = new ObjectOutputStream(bytes)) {
      output.writeObject(attribute);
      output.flush();
      return bytes.toByteArray();
    }
  }

  private Serializable deserialize(final Blob blob)
      throws SQLException, IOException, ClassNotFoundException {
    if (blob == null) {
      return null;
    }
    try (final ObjectInputStream input = new ObjectInputStream(blob.getBinaryStream())) {
      return (Serializable) input.readObject();
    } finally {
      blob.free();
    }
  }

  private final DataSource ds;
  private static final String TABLE_NAME = "timer";
  private static final Logger LOGGER = Logger.getLogger(TimedObjectDaoImpl.class.getName());
}
