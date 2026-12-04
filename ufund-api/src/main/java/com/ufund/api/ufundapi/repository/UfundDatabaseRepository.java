package com.ufund.api.ufundapi.repository;

import java.util.List;
import java.util.Optional;
import com.ufund.api.ufundapi.entity.Need;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class UfundDatabaseRepository implements UfundRepository {

    private final SpringDataNeedRepository needs;
    private final SpringDataUserRepository users;

    public UfundDatabaseRepository(
        SpringDataNeedRepository needs,
        SpringDataUserRepository users
    ) {
        this.needs = needs;
        this.users = users;
    }

    @Override
    public Optional<Need> create(Need need) {
        String name = need.getName().trim();
        boolean nameTaken = needs
            .findByNameContainingIgnoreCaseAndHiddenFalseOrderByIdAsc(name)
            .stream()
            .anyMatch(other -> other.getName().trim().equalsIgnoreCase(name));
        if (nameTaken) {
            return Optional.empty();
        }
        need.setId(null);
        try {
            return Optional.of(needs.save(need));
        } catch (RuntimeException exception) {
            return Optional.empty();
        }
    }

    @Override
    public Optional<Need> get(long id) {
        return needs.findById(id);
    }

    @Override
    public List<Need> getAll() {
        return needs.findAllByOrderByIdAsc();
    }

    @Override
    public Optional<Need> update(long id, Need need) {
        String name = need.getName().trim();
        boolean nameTaken = needs
            .findByNameContainingIgnoreCaseAndHiddenFalseOrderByIdAsc(name)
            .stream()
            .anyMatch(other -> other.getId().longValue() != id
                && other.getName().trim().equalsIgnoreCase(name));
        if (nameTaken) {
            return Optional.empty();
        }
        if (!needs.existsById(id)) {
            return Optional.empty();
        }
        need.setId(id);
        return Optional.of(needs.save(need));
    }

    @Override
    @Transactional
    public boolean delete(long id) {
        if (!needs.existsById(id)) {
            return false;
        }
        users.deleteBasketEntriesByNeedId(id);
        needs.deleteById(id);
        return true;
    }

    @Override
    public List<Need> search(String term) {
        if (term == null || term.isBlank()) {
            return List.of();
        }
        return needs.findByNameContainingIgnoreCaseAndHiddenFalseOrderByIdAsc(term.trim())
            .stream()
            .filter(need -> !need.isInvalid())
            .toList();
    }
}