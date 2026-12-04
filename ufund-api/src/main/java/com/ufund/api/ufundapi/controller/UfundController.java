package com.ufund.api.ufundapi.controller;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

import com.ufund.api.ufundapi.entity.Need;
import com.ufund.api.ufundapi.service.UfundService;
import java.util.List;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * The {@code UfundController} class handles the HTTPS request and configures a response.
 * <p>
 * This class provides methods for creating, getting , updating, and deleting a need.
 * </p>
 *
 * @author SWEN-261 Group 5e
 * @version 1.1
 * @since 1.0
 */
@RestController
@RequestMapping("/ufund")
@CrossOrigin(origins = "http://localhost:4200")
public class UfundController {

  /**
   * Constructor of the {@code UfundController}
   * Prevents external instantiation.
   * <p>
   * The service is intentionally made {@code private} to prevent
   * direct instantiation by other classes.
   * </p>
   */
  private final UfundService ufundService;

  public UfundController(UfundService ufundService) {
    this.ufundService = ufundService;
  }

  /**
   * Handles a CREATE request of a need.
   * Checks is the need is valid before handing it over to the service.
   * If invalid or need wasn't created will return a negative HTTP response.
   * Otherwise need is CREATED.
   *
   * @param need The need object to be created (must be converted from JSON).
   * @return The need that was created and the HTTP Response code.
   */
  @PostMapping(
    consumes = APPLICATION_JSON_VALUE,
    produces = APPLICATION_JSON_VALUE
  )
  public ResponseEntity<Object> create(@RequestBody Need need) {
    if (need == null) {
      return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    } else if (need.isInvalid()) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
        need.getError()
      );
    }
    Optional<Need> createdNeed = ufundService.createNeed(need);
    if (createdNeed.isEmpty()) {
      return ResponseEntity.status(HttpStatus.CONFLICT).build();
    }
    return new ResponseEntity<>(createdNeed.get(), HttpStatus.CREATED);
  }

  /**
   * Handles a GET request of a single need.
   * Asks the service to get the need via ID.
   * If need is valid will return. Otherwise,
   * 404 RESPONSE.
   *
   * @param id The id of the need to get).
   * @return The need with the HTTP Response code.
   */
  @GetMapping(value = "/{id}", produces = APPLICATION_JSON_VALUE)
  public ResponseEntity<Need> get(@PathVariable long id) {
    Optional<Need> need = ufundService.get(id);
    if (need.isEmpty()) return ResponseEntity.notFound().build();
    return ResponseEntity.ok(need.get());
  }

  /**
   * Handles a GET request of all needs.
   * Asks the service to get all the needs
   * that are stored in the repository.
   *
   * @param search The string to filter the list of needs returned.
   * @return The needs list with the HTTP Response code.
   */
  @GetMapping(produces = APPLICATION_JSON_VALUE)
  public ResponseEntity<List<Need>> list(
    @RequestParam(required = false) String search
  ) {
    List<Need> needs = ufundService.list(search);
    return new ResponseEntity<>(needs, HttpStatus.OK);
  }

  /**
   * Handles an UPDATE request of a single need.
   * Asks the service to update a need via ID.
   * If need and id is found and valid will return 200.
   * Otherwise, it will send a negative RESPONSE.
   *
   * @param id The id of the need to get.
   * @param need The need that will replace the {@link id} returned.
   * @return The updated need with the HTTP Response code.
   */
  @PutMapping(
    value = "/{id}",
    consumes = APPLICATION_JSON_VALUE,
    produces = APPLICATION_JSON_VALUE
  )
  public ResponseEntity<Object> update(
    @PathVariable long id,
    @RequestBody Need need
  ) {
    if (need == null) {
      return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    } else if (need.isInvalid()) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
        need.getError()
      );
    }
    Optional<Need> updatedNeed = ufundService.update(id, need);
    if (updatedNeed.isEmpty()) {
      if (ufundService.get(id).isEmpty()) {
        return ResponseEntity.notFound().build();
      }
      return ResponseEntity.status(HttpStatus.CONFLICT).body(
        "Failed to update need because its name is already in use."
      );
    }
    return new ResponseEntity<>(updatedNeed.get(), HttpStatus.OK);
  }

  /**
   * Handles an DELETE request of a single need.
   * Asks the service to delete a need via ID.
   * If need of the {@link id} is found and valid will return 200.
   * and delete the need. Otherwise, 404 Response code.
   *
   * @param id The id of the need to get.
   * @return The HTTP Response code.
   */
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable long id) {
    boolean deleted = ufundService.delete(id);
    if (deleted) {
      return new ResponseEntity<>(HttpStatus.OK);
    }
    return new ResponseEntity<>(HttpStatus.NOT_FOUND);
  }

  @PostMapping(value = "/{id}/donate", produces = APPLICATION_JSON_VALUE)
public ResponseEntity<Object> donate(
  @PathVariable long id,
  @RequestParam double amount
) {
  if (amount <= 0) {
    return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
  }
  Optional<Need> updated = ufundService.donate(id, amount);
  if (updated.isEmpty()) {
    return new ResponseEntity<>(HttpStatus.NOT_FOUND);
  }
  return new ResponseEntity<>(updated.get(), HttpStatus.OK);
}
  @PostMapping(value = "/{id}/vote", produces = APPLICATION_JSON_VALUE)
  public ResponseEntity<Object> vote(
    @PathVariable long id,
    @RequestParam String username
  ) {
    if (ufundService.get(id).isEmpty()) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
    Optional<Need> voted = ufundService.vote(id, username);
    if (voted.isEmpty()) {
      return ResponseEntity.status(HttpStatus.CONFLICT)
        .body("Already voted, or this need is not a proposal.");
    }
    return new ResponseEntity<>(voted.get(), HttpStatus.OK);
  }
    @GetMapping(value = "/proposals", produces = APPLICATION_JSON_VALUE)
  public ResponseEntity<List<Need>> listProposals(
    @RequestParam(required = false) String username,
    @RequestParam(required = false) String search
  ) {
    return new ResponseEntity<>(
      ufundService.listProposals(username, search),
      HttpStatus.OK
    );
  }

  @PostMapping(value = "/{id}/approve", produces = APPLICATION_JSON_VALUE)
  public ResponseEntity<Object> approve(@PathVariable long id) {
    if (ufundService.get(id).isEmpty()) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
    Optional<Need> approved = ufundService.approve(id);
    if (approved.isEmpty()) {
      return ResponseEntity.status(HttpStatus.CONFLICT)
        .body("Only proposals in consideration can be approved.");
    }
    return new ResponseEntity<>(approved.get(), HttpStatus.OK);
  }

  @PostMapping(value = "/{id}/reject", produces = APPLICATION_JSON_VALUE)
  public ResponseEntity<Object> reject(@PathVariable long id) {
    if (ufundService.get(id).isEmpty()) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
    Optional<Need> rejected = ufundService.reject(id);
    if (rejected.isEmpty()) {
      return ResponseEntity.status(HttpStatus.CONFLICT)
        .body("Only proposals in consideration can be rejected.");
    }
    return new ResponseEntity<>(rejected.get(), HttpStatus.OK);
  }
}
