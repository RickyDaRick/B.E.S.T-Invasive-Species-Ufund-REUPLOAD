package com.ufund.api.ufundapi.repository;

import com.ufund.api.ufundapi.entity.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface SpringDataUserRepository extends JpaRepository<User, Long> {
  List<User> findAllByOrderByIdAsc();
  Optional<User> findByUsername(String username);

  @Modifying(clearAutomatically = true, flushAutomatically = true)
  @Query(value = "DELETE FROM basket WHERE need_id = :needId", nativeQuery = true)
  int deleteBasketEntriesByNeedId(@Param("needId") Long needId);

  @Transactional
  @Modifying(clearAutomatically = true, flushAutomatically = true)
  @Query(value = "UPDATE basket SET amount = :amount " +
                 "WHERE need_id = :needId " +
                 "AND user_id = (SELECT id FROM app_user WHERE user_name = :username)",
         nativeQuery = true)
  int updateBasketAmount(@Param("username") String username,
                         @Param("needId") Long needId,
                         @Param("amount") int amount);

  @Query(value = "SELECT b.need_id, b.amount FROM basket b " +
                 "JOIN app_user u ON u.id = b.user_id " +
                 "WHERE u.user_name = :username",
         nativeQuery = true)
  List<Object[]> findBasketAmounts(@Param("username") String username);
}