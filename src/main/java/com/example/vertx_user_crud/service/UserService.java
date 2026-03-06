package com.example.vertx_user_crud.service;

import com.example.vertx_user_crud.model.User;
import com.example.vertx_user_crud.repository.UserRepository;
import io.vertx.core.Future;

import java.util.List;

public class UserService {
  private final UserRepository repository;

  public UserService(UserRepository repository) {
    this.repository = repository;
  }

  public Future<List<User>> getAllUsers() {
    return repository.findAll();
  }

  public Future<User> getUserById(Integer id) {
    return repository.findById(id);
  }

  public Future<Integer> createUser(User user) {
    if (user.getName() == null || user.getName().isEmpty()) {
      return Future.failedFuture("Name is required");
    }
    if (user.getEmail() == null || user.getEmail().isEmpty()) {
      return Future.failedFuture("Email is required");
    }
    if (user.getAge() == null || user.getAge() < 0) {
      return Future.failedFuture("Valid age is required");
    }
    return repository.create(user);
  }

  public Future<Boolean> updateUser(Integer id, User user) {
    if (user.getName() == null || user.getName().isEmpty()) {
      return Future.failedFuture("Name is required");
    }
    if (user.getEmail() == null || user.getEmail().isEmpty()) {
      return Future.failedFuture("Email is required");
    }
    if (user.getAge() == null || user.getAge() < 0) {
      return Future.failedFuture("Valid age is required");
    }
    return repository.update(id, user);
  }

  public Future<Boolean> deleteUser(Integer id) {
    return repository.delete(id);
  }
}
