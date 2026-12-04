package com.ufund.api.ufundapi.service;

import com.ufund.api.ufundapi.entity.User;
import com.ufund.api.ufundapi.repository.UserRepository;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

/**
 * The {@code UserService} class handles the accounts in the {@link UserRepository}
 * <p>
 * This class provides methods for creating, getting , updating, and deleting an account found
 * in the {@link UserRepository}.
 * </p>
 *
 * @author SWEN-261 Group 5e
 * @version 2.1
 * @since 1.0
 */
@Service
public class UserService {

  private final UserRepository userRepository;
  private final Map<String, String> activeSessions = new ConcurrentHashMap<>();

  public UserService(UserRepository userRepository) {
    this.userRepository = userRepository;
  }

  public List<User> getAllUsers() {
    return userRepository.getUsers();
  }

  public User login(String username, String pin) {
    User user = userRepository.findByUsername(username);
    if (user != null && user.getPin().equals(pin)) {
      return sanitizeUser(user);
    }
    return null;
  }

  public String createSession(String username) {
    String token = UUID.randomUUID().toString();
    activeSessions.put(token, username);
    return token;
  }

  public User getUserByToken(String token) {
    if (token == null) return null;
    String username = activeSessions.get(token);
    if (username == null) return null;
    User user = userRepository.findByUsername(username);
    return user != null ? sanitizeUser(user) : null;
  }

  public void invalidateSession(String token) {
    if (token != null) {
      activeSessions.remove(token);
    }
  }

  public User register(User newUser) {
    if (userRepository.findByUsername(newUser.getUsername()) != null) {
      return null;
    }
    User created = userRepository.createUser(newUser);
    return created != null ? sanitizeUser(created) : null;
  }

  public User updateBasket(String username, User basketUser) {
    User existing = userRepository.findByUsername(username);
    if (existing == null) return null;
    existing.setBasket(basketUser.getBasket());
    User updated = userRepository.updateUser(existing);
    return updated != null ? sanitizeUser(updated) : null;
  }

  private User sanitizeUser(User user) {
    User safeUser = new User(
      user.getUsername(),
      null, // Strips the PIN
      user.getRole()
    );
    safeUser.setBasket(user.getBasket());
    return safeUser;
  }
}