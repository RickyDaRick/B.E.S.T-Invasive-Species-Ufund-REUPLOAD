package com.ufund.api.ufundapi.repository;

import com.ufund.api.ufundapi.entity.User;
import java.util.List;

public interface UserRepository {
  List<User> getUsers();
  User createUser(User user);
  User findByUsername(String username);
  User updateUser(User user);
}
