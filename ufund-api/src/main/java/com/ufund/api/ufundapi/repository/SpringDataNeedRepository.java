package com.ufund.api.ufundapi.repository;

import com.ufund.api.ufundapi.entity.Need;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataNeedRepository extends JpaRepository<Need, Long> {
  List<Need> findAllByOrderByIdAsc();
  List<Need> findByNameContainingIgnoreCaseAndHiddenFalseOrderByIdAsc(String name);
}