package com.example.vertx_user_crud;

import io.vertx.core.Vertx;

public class Application {

  public static void main(String[] args) {
    Vertx vertx = Vertx.vertx();
    vertx.deployVerticle(new MainVerticle())
      .onSuccess(id -> System.out.println("MainVerticle deployed successfully"))
      .onFailure(err -> System.err.println("Failed to deploy: " + err.getMessage()));
  }
}
