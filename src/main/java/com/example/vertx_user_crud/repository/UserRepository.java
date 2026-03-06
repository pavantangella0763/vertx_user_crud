package com.example.vertx_user_crud.repository;

import com.example.vertx_user_crud.model.User;
import io.vertx.core.Future;
import io.vertx.sqlclient.Pool;
import io.vertx.sqlclient.Row;
import io.vertx.sqlclient.Tuple;

import java.util.ArrayList;
import java.util.List;

public class UserRepository {
  private final Pool client;

  public UserRepository(Pool client) {
    this.client = client;
  }

  public Future<List<User>> findAll() {
    return client.query("SELECT * FROM users")
      .execute()
      .map(rows -> {
        List<User> users = new ArrayList<>();
        for (Row row : rows) {
          users.add(mapRowToUser(row));
        }
        return users;
      });
  }

  public Future<User> findById(Integer id) {
    return client.preparedQuery("SELECT * FROM users WHERE id = ?")
      .execute(Tuple.of(id))
      .map(rows -> {
        if (rows.size() == 0) return null;
        return mapRowToUser(rows.iterator().next());
      });
  }

  public Future<Integer> create(User user) {
    return client.preparedQuery("INSERT INTO users (name, email, age) VALUES (?, ?, ?)")
      .execute(Tuple.of(user.getName(), user.getEmail(), user.getAge()))
      .map(rows -> rows.property(io.vertx.mysqlclient.MySQLClient.LAST_INSERTED_ID).intValue());
  }

  public Future<Boolean> update(Integer id, User user) {
    return client.preparedQuery("UPDATE users SET name = ?, email = ?, age = ? WHERE id = ?")
      .execute(Tuple.of(user.getName(), user.getEmail(), user.getAge(), id))
      .map(rows -> rows.rowCount() > 0);
  }

  public Future<Boolean> delete(Integer id) {
    return client.preparedQuery("DELETE FROM users WHERE id = ?")
      .execute(Tuple.of(id))
      .map(rows -> rows.rowCount() > 0);
  }

  private User mapRowToUser(Row row) {
    return new User(
      row.getInteger("id"),
      row.getString("name"),
      row.getString("email"),
      row.getInteger("age")
    );
  }
}
