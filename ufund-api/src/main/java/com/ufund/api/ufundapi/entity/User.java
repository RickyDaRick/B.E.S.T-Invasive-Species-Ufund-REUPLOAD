package com.ufund.api.ufundapi.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * The {@code User} class is the user object.
 * <p>
 * This class provides data and property methods for user log ins.
 * </p>
 *
 * @author SWEN-261 Group 5e
 * @version 2.1
 * @since 1.0
 */
@Entity
@Table(name = "app_user")
public class User {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @JsonIgnore
  private Long id;

  @Column(name = "user_name", nullable = false, unique = true, length = 50)
  @JsonProperty("username")
  private String username;

  @Column(name = "password", nullable = false, length = 50)
  @JsonProperty("pin")
  private String pin;

  @Column(name = "is_manager", nullable = false)
  private boolean manager;

  @ElementCollection(fetch = FetchType.EAGER)
  @CollectionTable(name = "basket", joinColumns = @JoinColumn(name = "user_id"))
  @Column(name = "need_id", nullable = false)
  @JsonProperty("basket")
  private Set<Long> basket = new LinkedHashSet<>();

  protected User() {}

  /**
   * Constructor of a {@code User} object.
   * Instatitates and assigns values to a new {@code User} object.
   *
   * @param username The username of the account
   * @param pin The password of the account
   * @param role The role of the account
   */
  public User(
    @JsonProperty("username") String username,
    @JsonProperty("pin") String pin,
    @JsonProperty("role") String role
  ) {
    this.username = username;
    this.pin = pin;
    this.manager = "manager".equalsIgnoreCase(role);
    this.basket = new LinkedHashSet<>();
  }

  /**
   * Gets the username of the {@code User}.
   * @return Returns the username of the {@code User}.
   */
  public String getUsername() {
    return username;
  }

  /**
   * Sets the username of the {@code User}.
   * @param id The username to assign the {@code User}.
   */
  public void setUsername(String username) {
    this.username = username;
  }

  /**
   * Gets the password of the {@code User}.
   * @return Returns the password of the {@code User}.
   */
  public String getPin() {
    return pin;
  }
  private boolean passwordIsValid(){
    return pin.length()>=12 && pin.chars().anyMatch(ch -> !Character.isLetterOrDigit(ch) && !Character.isWhitespace(ch))&&
(pin.contains("1")|| pin.contains("2")|| pin.contains("3")||pin.contains("4")||pin.contains("5")|| pin.contains("6")||pin.contains("7")||pin.contains("8")||pin.contains("9")||pin.contains("0"));
  }
  /**
   * Sets the password of the {@code User}.
   * @param ping The password to assign the {@code User}.
   */
  public void setPin(String pin) {
    String oldPin = this.pin;
    this.pin = pin;
    if (!passwordIsValid()){
      this.pin = oldPin;
    }
  }

  /**
   * Gets the role of the {@code User}.
   * @return Returns the role of the {@code User}.
   */
  public String getRole() {
    return manager ? "manager" : "user";
  }

  /**
   * Sets the role of the {@code User}.
   * @param tole The role to assign the {@code User}.
   */
  public void setRole(String role) {
    this.manager = "manager".equalsIgnoreCase(role);
  }

  /**
   * Gets the basket of the {@code User}.
   * @return Returns the basket of the {@code User}.
   */
  public List<Long> getBasket() {
    return new ArrayList<>(basket);
  }

  /**
   * Sets the basket of the {@code User}.
   * @param basket The basket to assign the {@code User}.
   */
  public void setBasket(List<Long> newBasket) {
    Set<Long> wanted = new LinkedHashSet<>(newBasket == null ? List.of() : newBasket);
    if (this.basket == null) {
      this.basket = new LinkedHashSet<>();
    }
    this.basket.retainAll(wanted);
    this.basket.addAll(wanted);
  }
}
