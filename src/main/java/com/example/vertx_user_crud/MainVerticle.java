package com.example.vertx_user_crud;

import com.example.vertx_user_crud.handler.UserHandler;
import com.example.vertx_user_crud.repository.UserRepository;
import com.example.vertx_user_crud.service.UserService;
import io.vertx.core.Future;
import io.vertx.core.VerticleBase;
import io.vertx.ext.web.Router;
import io.vertx.ext.web.handler.BodyHandler;
import io.vertx.mysqlclient.MySQLConnectOptions;
import io.vertx.mysqlclient.MySQLBuilder;
import io.vertx.sqlclient.Pool;
import io.vertx.sqlclient.PoolOptions;

public class MainVerticle extends VerticleBase {

  @Override
  public Future<?> start() {
    // MySQL connection configuration
    MySQLConnectOptions connectOptions = new MySQLConnectOptions()
      .setPort(3306)
      .setHost("localhost")
      .setDatabase("vertx_users")
      .setUser("root")
      .setPassword("root");

    PoolOptions poolOptions = new PoolOptions().setMaxSize(5);
    Pool client = MySQLBuilder.pool().with(poolOptions).connectingTo(connectOptions).using(vertx).build();

    // Create repository, service, and handler
    UserRepository repository = new UserRepository(client);
    UserService service = new UserService(repository);
    UserHandler handler = new UserHandler(service);

    // Create router and define routes
    Router router = Router.router(vertx);
    router.route().handler(BodyHandler.create());

    // User CRUD routes
    router.get("/api/users").handler(handler::getAllUsers);
    router.get("/api/users/:id").handler(handler::getUserById);
    router.post("/api/users").handler(handler::createUser);
    router.put("/api/users/:id").handler(handler::updateUser);
    router.delete("/api/users/:id").handler(handler::deleteUser);

    // Start HTTP server
    return vertx.createHttpServer()
      .requestHandler(router)
      .listen(8888)
      .onSuccess(http -> System.out.println("HTTP server started on port 8888"));
  }
}
