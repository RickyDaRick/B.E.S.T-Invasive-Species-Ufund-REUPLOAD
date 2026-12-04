package com.ufund.api.ufundapi.repository;

import java.util.List;
import java.util.Optional;

import com.ufund.api.ufundapi.entity.Need;

public interface UfundRepository {
    /**
     * Creates a new need in the data storage.
     * @param need The need to create
     * @return Optional containing the created need, or empty if it already exists
     */
    Optional<Need> create(Need need);

    /**
     * Retrieves a need by its unique identifier.
     * @param id The id of the need
     * @return Optional containing the need if found
     */
    Optional<Need> get(long id);

    /**
     * Retrieves all needs from storage.
     * @return List of all needs
     */
    List<Need> getAll();

    /**
     * Finds needs that match a search string.
     * @param search The search query string
     * @return List of matching needs
     */
    List<Need> search(String search);

    /**
     * Updates an existing need.
     * @param id The id of the need to update
     * @param need The updated need object
     * @return Optional containing the updated need, or empty if not found
     */
    Optional<Need> update(long id, Need need);

    /**
     * Deletes a need by its id.
     * @param id The id of the need to delete
     * @return true if successfully deleted, false if not found
     */
    boolean delete(long id);
}
