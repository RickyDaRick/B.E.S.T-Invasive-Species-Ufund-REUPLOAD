package com.ufund.api.ufundapi.service;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.ufund.api.ufundapi.entity.Need;
import com.ufund.api.ufundapi.interceptor.LogInterceptor;
import com.ufund.api.ufundapi.repository.UfundRepository;
/**
 * The {@code UfundService} class handles the needs in the {@link UfundRepository}
 * <p>
 * This class provides methods for creating, getting , updating, and deleting a need found
 * in the {@link UfundRepository}.
 * </p>
 *
 * @author SWEN-261 Group 5e
 * @version 1.1
 * @since 1.0
 */
@Service
public class UfundService {

    private static final Logger logger = LoggerFactory.getLogger(UfundService.class);
    private final Object lock = new Object();
    /**
     * Constructor of the {@code UfundService}
     * <p>
     * The ufundRepository is intentionally made {@code private} to prevent 
     * direct instantiation by other classes.
     * </p>
     */
    private final UfundRepository ufundRepository;
    public UfundService(UfundRepository ufundRepository) {
        this.ufundRepository = ufundRepository;
    }
    
    /**
     * Creates a new need object
     * Has the {@code UfundRepository} create a new need
     * and has the {@link LogInterceptor} record the outcome.
     * @param need The {@link Need} object to be created.
     * @return The need that was written in the DAO File.
     */
    public Optional<Need> createNeed(Need need) {
        synchronized (lock) {
            if (need.getProposal()) {
                need.setProposalStatus(Need.STATUS_PENDING);
                need.setVotes(0);
                need.setVoters(null);
            } else {
                need.setProposalStatus(null);
                need.setProposedBy(null);
            }
            logger.info("Attempting to create a new need: {}", need);
            Optional<Need> createdNeed = ufundRepository.create(need);
            if (createdNeed.isEmpty()) {
                logger.warn("Failed to create need, it may already exist or is invalid: {}", need);
            }
            return createdNeed; 
        }
    }
    
    /**
     * Gets a need object
     * Has the {@code UfundRepository} get a need
     * and has the {@link LogInterceptor} record the outcome.
     * @param id The id of the {@link Need} object to be fetched.
     * @return The need that was fetched.
     */
    public Optional<Need> get(long id) {
        synchronized (lock) {
            logger.info("Fetching need with id: {}", id);
            Optional<Need> need = ufundRepository.get(id);
            if (need.isEmpty()) {
                logger.warn("Need with id {} not found", id);
            }
            return need;
        }
    }
    
    /**
     * Gets a list of needs in the DAO file.
     * Has the {@code UfundRepository} fetch all 
     * the needs in the DAO file that matches the filter
     * keyword and has the {@link LogInterceptor} record 
     * the outcome.
     * @param search The string to filter out the list of needs.
     * @return The list of needs that was fetched.
     */
    public List<Need> list(String search) {
        synchronized (lock) {
            if (StringUtils.hasText(search)) {
                logger.info("Searching for needs with query: {}", search);
                return ufundRepository.search(search);
            }
            logger.info("Fetching all needs");
            return ufundRepository.getAll();
        }
    }
    
    /**
     * Update a need object
     * Has the {@code UfundRepository} update a new need
     * and has the {@link LogInterceptor} record the outcome.
     * @param id The id of the need to be replaced
     * @param need The {@link Need} object replacement that will replace the need fetched by the id.
     * @return The need that was written in the DAO File.
     */
    public Optional<Need> update(long id, Need need) {
        synchronized (lock) {
            logger.info("Attempting to update need with id: {}", id);
            Optional<Need> existing = ufundRepository.get(id);
            if (existing.isPresent()) {
                need.setProgress(existing.get().getProgress());
                need.setVotes(existing.get().getVotes());
                need.setVoters(existing.get().getVoters());
                need.setProposal(existing.get().getProposal());
                need.setProposedBy(existing.get().getProposedBy());
                need.setProposalStatus(existing.get().getProposalStatus());
            }
            Optional<Need> updatedNeed = ufundRepository.update(id, need);
            if (updatedNeed.isEmpty()) {
                logger.warn("Failed to update need with id {} because it was not found", id);
            }
            return updatedNeed;
    }
}
    
    /**
     * Deletes a need object
     * Has the {@code UfundRepository} delete a new need
     * and has the {@link LogInterceptor} record the outcome.
     * @param id The id of the {@link Need} object to be deleted.
     * @return {@code true} if the need was deleted.
     */
    public boolean delete(long id) {
        synchronized (lock) {
            logger.info("Attempting to delete need with id: {}", id);
            boolean deleted = ufundRepository.delete(id);
            if (!deleted) {
                logger.warn("Failed to delete need with id {} because it was not found", id);
            }
            return deleted;
        }
    }

    /**
    * Adds a donation amount to a need's progress. Surplus beyond the goal is allowed.
    * @return The updated need, or empty if it doesn't exist, is hidden, or the amount is invalid.
     */
    public Optional<Need> donate(long id, double amount) {
        synchronized (lock) {
          if (amount <= 0) {
              logger.warn("Rejected donation of {} to need {}", amount, id);
              return Optional.empty();
          }
          Optional<Need> existing = ufundRepository.get(id);
          if (existing.isEmpty() || existing.get().getHidden() || existing.get().getProposal()) {
              logger.warn("Need {} not found or hidden, donation rejected", id);
              return Optional.empty();
          }
            Need need = existing.get();
            need.setProgress(need.getProgress() + (float) amount);
            logger.info("Donation of {} added to need {}", amount, id);
            return ufundRepository.update(id, need);
    }
}
    public Optional<Need> vote(long id, String username) {
        synchronized (lock) {
            Optional<Need> existing = ufundRepository.get(id);
            if (existing.isEmpty() || !existing.get().getProposal()
                || username == null || username.isBlank()) {
                logger.warn("Vote rejected for need {}", id);
                return Optional.empty();
            }
            Need need = existing.get();
            if (need.getVoters().contains(username)) {
                logger.warn("{} already voted for need {}", username, id);
                return Optional.empty();
            }
            need.getVoters().add(username);
            need.setVotes(need.getVoters().size());
            logger.info("{} voted for need {}", username, id);
            return ufundRepository.update(id, need);
        }
    }
        public Optional<Need> approve(long id) {
        synchronized (lock) {
            Optional<Need> existing = ufundRepository.get(id);
            if (existing.isEmpty()
                    || !Need.STATUS_PENDING.equals(existing.get().getProposalStatus())) {
                logger.warn("Need {} is not a pending proposal, approve rejected", id);
                return Optional.empty();
            }
            Need need = existing.get();
            need.setProposal(false);
            need.setProposalStatus(Need.STATUS_APPROVED);
            logger.info("Proposal {} approved", id);
            return ufundRepository.update(id, need);
        }
    }

    public Optional<Need> reject(long id) {
        synchronized (lock) {
            Optional<Need> existing = ufundRepository.get(id);
            if (existing.isEmpty()
                    || !Need.STATUS_PENDING.equals(existing.get().getProposalStatus())) {
                logger.warn("Need {} is not a pending proposal, reject rejected", id);
                return Optional.empty();
            }
            Need need = existing.get();
            need.setProposal(false);
            need.setHidden(true);
            need.setProposalStatus(Need.STATUS_REJECTED);
            logger.info("Proposal {} rejected", id);
            return ufundRepository.update(id, need);
        }
    }

    public List<Need> listProposals(String username, String search) {
        synchronized (lock) {
            String term = search == null ? "" : search.trim().toLowerCase();
            return ufundRepository.getAll().stream()
                .filter(need -> need.getProposalStatus() != null)
                .filter(need -> !StringUtils.hasText(username)
                    || username.equals(need.getProposedBy()))
                .filter(need -> term.isEmpty()
                    || need.getName().toLowerCase().contains(term))
                .toList();
        }
    }
    
}