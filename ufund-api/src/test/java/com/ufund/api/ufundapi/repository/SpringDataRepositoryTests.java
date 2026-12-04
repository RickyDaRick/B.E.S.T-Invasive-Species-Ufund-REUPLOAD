package com.ufund.api.ufundapi.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.ufund.api.ufundapi.entity.Need;
import com.ufund.api.ufundapi.entity.User;
import java.util.List;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class SpringDataRepositoryTests {

  @Autowired
  private SpringDataNeedRepository needs;

  @Autowired
  private SpringDataUserRepository users;

  @Autowired
  private UfundDatabaseRepository needRepository;

  @Autowired
  private UserDatabaseRepository userRepository;

  @Autowired
  private EntityManager entityManager;

  @BeforeEach
  void clearRepositories() {
    users.deleteAll();
    needs.deleteAll();
  }

  @Test
  void derivedNeedSearchReturnsOnlyVisibleMatches() {
    Need visible = new Need(null, "Community Garden", "Garden tools", 500f, "Rochester", null, null, 0, false, false, 0);
    Need hidden = new Need(null, "Community Garden Storage", "Storage shed", 800f, "Rochester", null, null, 0, true, false, 0);
    needs.saveAll(List.of(visible, hidden));

    List<Need> matches = needs.findByNameContainingIgnoreCaseAndHiddenFalseOrderByIdAsc("garden");

    assertEquals(List.of("Community Garden"), matches.stream().map(Need::getName).toList());
  }

  @Test
  void userQueryAndBasketCollectionPersist() {
    User user = new User("test-user", "test-pin", "user");
    user.setBasket(List.of(3L, 7L));
    users.save(user);

    User stored = users.findByUsername("test-user").orElseThrow();

    assertEquals("user", stored.getRole());
    assertEquals(List.of(3L, 7L), stored.getBasket());
    assertTrue(users.findByUsername("missing-user").isEmpty());
  }

  @Test
  void deletingNeedRemovesItFromEveryUserBasket() {
    Need deletedNeed = needs.save(new Need(null, "Deleted Need", "Description", 100f, "Rochester", null, null, 0, false, false, 0));
    Need retainedNeed = needs.save(new Need(null, "Retained Need", "Description", 100f, "Rochester", null, null, 0, false, false, 0));
    User firstUser = new User("first-user", "first-pin", "user");
    firstUser.setBasket(List.of(deletedNeed.getId(), retainedNeed.getId()));
    User secondUser = new User("second-user", "second-pin", "user");
    secondUser.setBasket(List.of(deletedNeed.getId()));
    users.saveAll(List.of(firstUser, secondUser));
    entityManager.flush();

    assertTrue(needRepository.delete(deletedNeed.getId()));
    entityManager.flush();
    entityManager.clear();

    assertEquals(List.of(retainedNeed.getId()), users.findByUsername("first-user").orElseThrow().getBasket());
    assertTrue(users.findByUsername("second-user").orElseThrow().getBasket().isEmpty());
    assertFalse(needs.existsById(deletedNeed.getId()));
  }

  @Test
  void updatingBasketDropsIdsForDeletedNeeds() {
    Need validNeed = needs.save(new Need(null, "Valid Need", "Description", 100f, "Rochester", null, null, 0, false, false, 0));
    User storedUser = users.save(new User("basket-user", "basket-pin", "user"));
    User basketUpdate = new User("basket-user", "basket-pin", "user");
    basketUpdate.setBasket(List.of(validNeed.getId(), 999999L));

    User updated = userRepository.updateUser(basketUpdate);

    assertEquals(List.of(validNeed.getId()), updated.getBasket());
  }

  @Test
  void proposalVoteCountAndVotersPersist() {
    Need proposal = needs.save(new Need(
      null,
      "Community proposal",
      "A proposed community project",
      100f,
      "Rochester",
      null,
      null,
      0,
      false,
      true,
      1
    ));
    proposal.setVoters(List.of("test-user"));
    needs.save(proposal);
    entityManager.flush();
    entityManager.clear();

    Need stored = needs.findById(proposal.getId()).orElseThrow();

    assertTrue(stored.getProposal());
    assertEquals(1, stored.getVotes());
    assertEquals(List.of("test-user"), stored.getVoters());
  }
}