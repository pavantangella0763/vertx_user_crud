package com.example.vertx_user_crud.handler;

import com.example.vertx_user_crud.model.User;
import com.example.vertx_user_crud.service.UserService;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.RoutingContext;

public class UserHandler {
  private final UserService service;

  public UserHandler(UserService service) {
    this.service = service;
  }

  public void getAllUsers(RoutingContext ctx) {
    service.getAllUsers()
      .onSuccess(users -> {
        JsonArray jsonArray = new JsonArray();
        users.forEach(user -> jsonArray.add(toJson(user)));
        ctx.response()
          .putHeader("content-type", "application/json")
          .end(jsonArray.encode());
      })
      .onFailure(err -> ctx.response().setStatusCode(500).end(err.getMessage()));
  }

  public void getUserById(RoutingContext ctx) {
    Integer id = Integer.parseInt(ctx.pathParam("id"));
    service.getUserById(id)
      .onSuccess(user -> {
        if (user == null) {
          ctx.response().setStatusCode(404).end("User not found");
        } else {
          ctx.response()
            .putHeader("content-type", "application/json")
            .end(toJson(user).encode());
        }
      })
      .onFailure(err -> ctx.response().setStatusCode(500).end(err.getMessage()));
  }

  public void createUser(RoutingContext ctx) {
    JsonObject json = ctx.body().asJsonObject();
    User user = fromJson(json);
    
    service.createUser(user)
      .onSuccess(id -> {
        user.setId(id);
        ctx.response()
          .setStatusCode(201)
          .putHeader("content-type", "application/json")
          .end(toJson(user).encode());
      })
      .onFailure(err -> ctx.response().setStatusCode(400).end(err.getMessage()));
  }

  public void updateUser(RoutingContext ctx) {
    Integer id = Integer.parseInt(ctx.pathParam("id"));
    JsonObject json = ctx.body().asJsonObject();
    User user = fromJson(json);
    
    service.updateUser(id, user)
      .onSuccess(updated -> {
        if (updated) {
          user.setId(id);
          ctx.response()
            .putHeader("content-type", "application/json")
            .end(toJson(user).encode());
        } else {
          ctx.response().setStatusCode(404).end("User not found");
        }
      })
      .onFailure(err -> ctx.response().setStatusCode(400).end(err.getMessage()));
  }

  public void deleteUser(RoutingContext ctx) {
    Integer id = Integer.parseInt(ctx.pathParam("id"));
    
    service.deleteUser(id)
      .onSuccess(deleted -> {
        if (deleted) {
          ctx.response()
            .putHeader("content-type", "text/plain")
            .end("User deleted successfully");
        } else {
          ctx.response()
            .setStatusCode(404)
            .putHeader("content-type", "text/plain")
            .end("User not found");
        }
      })
      .onFailure(err -> ctx.response().setStatusCode(500).end(err.getMessage()));
  }

  private JsonObject toJson(User user) {
    return new JsonObject()
      .put("id", user.getId())
      .put("name", user.getName())
      .put("email", user.getEmail())
      .put("age", user.getAge());
  }

  private User fromJson(JsonObject json) {
    return new User(
      json.getInteger("id"),
      json.getString("name"),
      json.getString("email"),
      json.getInteger("age")
    );
  }
}
