package com.ufund.api.ufundapi.repository;

import com.ufund.api.ufundapi.entity.User;
import com.ufund.api.ufundapi.entity.Need;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Repository;

@Repository
public class UserDatabaseRepository implements UserRepository {

  private final SpringDataUserRepository users;
  private final SpringDataNeedRepository needs;

  public UserDatabaseRepository(
    SpringDataUserRepository users,
    SpringDataNeedRepository needs
  ) {
    this.users = users;
    this.needs = needs;
  }

  @Override
  public List<User> getUsers() {
    return users.findAllByOrderByIdAsc();
  }

  @Override
  public User createUser(User user) {
    return users.save(user);
  }

  @Override
  public User findByUsername(String username) {
    return users.findByUsername(username).orElse(null);
  }

  @Override
  public User updateUser(User user) {
    User stored = findByUsername(user.getUsername());
    if (stored == null) {
      return null;
    }
    List<Long> requestedBasket = user.getBasket() == null ? List.of() : user.getBasket();
    Set<Long> existingNeedIds = needs.findAllById(requestedBasket)
      .stream()
      .map(Need::getId)
      .collect(Collectors.toSet());
    stored.setBasket(requestedBasket.stream().filter(existingNeedIds::contains).distinct().toList());
    return users.save(stored);
  }
}
