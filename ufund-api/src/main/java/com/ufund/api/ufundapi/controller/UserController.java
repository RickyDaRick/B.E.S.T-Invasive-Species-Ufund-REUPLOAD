package com.ufund.api.ufundapi.controller;

import com.ufund.api.ufundapi.entity.User;
import com.ufund.api.ufundapi.repository.SpringDataUserRepository;
import com.ufund.api.ufundapi.service.UserService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * The {@code UserController} class handles the HTTPS request and configures a response for user sign-in.
 * <p>
 * This class provides methods for creating, getting , updating, and deleting a user.
 * </p>
 *
 * @author SWEN-261 Group 5e
 * @version 2.1
 * @since 1.0
 */
@RestController
@RequestMapping("/users")
@CrossOrigin(origins = "http://localhost:4200", allowCredentials = "true")
public class UserController {

  /**
   * Constructor of the {@code UserController}
   * Prevents external instantiation.
   * <p>
   * The service is intentionally made {@code private} to prevent
   * direct instantiation by other classes.
   * </p>
   */
  private final UserService userService;
  private final SpringDataUserRepository users;

  public UserController(UserService userService, SpringDataUserRepository users) {
    this.userService = userService;
    this.users = users;
  }

  @GetMapping
  public ResponseEntity<List<User>> getAllUsers() {
    return new ResponseEntity<>(userService.getAllUsers(), HttpStatus.OK);
  }

  @PostMapping("/login")
  public ResponseEntity<User> login(@RequestBody User loginRequest) {
    User user = userService.login(
      loginRequest.getUsername(),
      loginRequest.getPin()
    );
    if (user != null) {
      String token = userService.createSession(user.getUsername());
      ResponseCookie cookie = ResponseCookie.from("SESSION_TOKEN", token)
        .httpOnly(true) 
        .secure(false)  
        .path("/")
        .maxAge(24 * 60 * 60)
        .sameSite("Lax")
        .build();

      return ResponseEntity.ok()
        .header(HttpHeaders.SET_COOKIE, cookie.toString())
        .body(user);
    }
    return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
  }

  @GetMapping("/me")
  public ResponseEntity<User> getCurrentSession(
    @CookieValue(name = "SESSION_TOKEN", required = false) String token
  ) {
    User user = userService.getUserByToken(token);
    if (user == null) {
      return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
    }
    return new ResponseEntity<>(user, HttpStatus.OK);
  }

  @PostMapping("/logout")
  public ResponseEntity<Void> logout(
    @CookieValue(name = "SESSION_TOKEN", required = false) String token
  ) {
    userService.invalidateSession(token);
    ResponseCookie deleteCookie = ResponseCookie.from("SESSION_TOKEN", "")
      .httpOnly(true)
      .path("/")
      .maxAge(0)
      .build();

    return ResponseEntity.ok()
      .header(HttpHeaders.SET_COOKIE, deleteCookie.toString())
      .build();
  }

  @PostMapping("/register")
  public ResponseEntity<User> register(@RequestBody User newUser) {
    try {
      User created = userService.register(newUser);
      if (created != null) {
        return new ResponseEntity<>(created, HttpStatus.CREATED);
      }
      return new ResponseEntity<>(HttpStatus.CONFLICT);
    } catch (Exception e) {
      return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
    }
  }

  @PutMapping("/{username}/basket")
  public ResponseEntity<User> updateBasket(
    @PathVariable String username,
    @RequestBody User basketUpdate,
    @CookieValue(name = "SESSION_TOKEN", required = false) String token
  ) {
    User sessionUser = userService.getUserByToken(token);
    if (sessionUser == null || !sessionUser.getUsername().equals(username)) {
      return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
    }

    User updated = userService.updateBasket(username, basketUpdate);
    if (updated == null) return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    return new ResponseEntity<>(updated, HttpStatus.OK);
  }

  @PutMapping("/{username}/basket/{needId}")
  public ResponseEntity<Void> updateBasketAmount(
    @PathVariable String username,
    @PathVariable Long needId,
    @RequestParam int amount
  ) {
    if (amount <= 0) return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    int rows = users.updateBasketAmount(username, needId, amount);
    if (rows == 0) return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    return new ResponseEntity<>(HttpStatus.OK);
  }

  @GetMapping("/{username}/basket/amounts")
  public ResponseEntity<Map<Long, Integer>> getBasketAmounts(@PathVariable String username) {
    Map<Long, Integer> result = new HashMap<>();
    for (Object[] row : users.findBasketAmounts(username)) {
      result.put(((Number) row[0]).longValue(), ((Number) row[1]).intValue());
    }
    return new ResponseEntity<>(result, HttpStatus.OK);
  }
}
