package com.ufund.api.ufundapi.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ufund.api.ufundapi.entity.Need;
import com.ufund.api.ufundapi.service.UfundService;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

public class ControllerTests {

  private UfundService ufundService;
  private UfundController controller;

  @BeforeEach
  void setUp() {
    ufundService = mock(UfundService.class);
    controller = new UfundController(ufundService);
  }

  @Test
  void createShouldReturnCreatedResponseForValidNeed() {
    Need validNeed = buildValidNeed();
    when(ufundService.createNeed(validNeed)).thenReturn(Optional.of(validNeed));

    ResponseEntity<Object> response = controller.create(validNeed);

    assertEquals(HttpStatus.CREATED, response.getStatusCode());
    assertNotNull(response.getBody());
    assertEquals(validNeed, response.getBody());
    verify(ufundService).createNeed(validNeed);
  }

  @Test
  void createShouldReturnBadRequestForNullOrInvalidNeed() {
    ResponseEntity<Object> nullResponse = controller.create(null);
    assertEquals(HttpStatus.BAD_REQUEST, nullResponse.getStatusCode());

    Need invalidNeed = buildInvalidNeed();
    ResponseEntity<Object> invalidResponse = controller.create(invalidNeed);
    assertEquals(HttpStatus.BAD_REQUEST, invalidResponse.getStatusCode());
  }

  @Test
  void createShouldReturnConflictWhenServiceRejectsNeed() {
    Need validNeed = buildValidNeed();
    when(ufundService.createNeed(validNeed)).thenReturn(Optional.empty());

    ResponseEntity<Object> response = controller.create(validNeed);

    assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
    assertNull(response.getBody());
  }

  @Test
  void getShouldReturnNeedWhenFound() {
    Need need = buildValidNeed();
    when(ufundService.get(1L)).thenReturn(Optional.of(need));

    ResponseEntity<Need> response = controller.get(1L);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals(need, response.getBody());
  }

  @Test
  void getShouldReturnNotFoundWhenNeedDoesNotExist() {
    when(ufundService.get(99L)).thenReturn(Optional.empty());

    ResponseEntity<Need> response = controller.get(99L);

    assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
  }

  @Test
  void listShouldReturnNeedsFromService() {
    List<Need> needs = List.of(buildValidNeed(), buildValidNeed());
    when(ufundService.list("books")).thenReturn(needs);

    ResponseEntity<List<Need>> response = controller.list("books");

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals(needs, response.getBody());
  }

  @Test
  void updateShouldReturnUpdatedNeedWhenFound() {
    Need existingNeed = buildValidNeed();
    when(ufundService.update(1L, existingNeed)).thenReturn(
      Optional.of(existingNeed)
    );

    ResponseEntity<Object> response = controller.update(1L, existingNeed);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals(existingNeed, response.getBody());
  }

  @Test
  void updateShouldReturnBadRequestForNullOrInvalidNeed() {
    Need invalidNeed = buildInvalidNeed();

    ResponseEntity<Object> nullResponse = controller.update(1L, null);
    assertEquals(HttpStatus.BAD_REQUEST, nullResponse.getStatusCode());

    ResponseEntity<Object> invalidResponse = controller.update(1L, invalidNeed);
    assertEquals(HttpStatus.BAD_REQUEST, invalidResponse.getStatusCode());
  }

  @Test
  void updateShouldReturnNotFoundWhenNeedDoesNotExist() {
    Need validNeed = buildValidNeed();
    when(ufundService.update(42L, validNeed)).thenReturn(Optional.empty());

    ResponseEntity<Object> response = controller.update(42L, validNeed);

    assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
  }

  @Test
  void deleteShouldReturnOkWhenNeedIsDeleted() {
    when(ufundService.delete(7L)).thenReturn(true);

    ResponseEntity<Void> response = controller.delete(7L);

    assertEquals(HttpStatus.OK, response.getStatusCode());
  }

  @Test
  void deleteShouldReturnNotFoundWhenNeedDoesNotExist() {
    when(ufundService.delete(99L)).thenReturn(false);

    ResponseEntity<Void> response = controller.delete(99L);

    assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
  }

  private Need buildValidNeed() {
    return new Need(
      1L,
      "School Supplies",
      "Books for first-year students",
      500.0f,
      "Raleigh",
      LocalDate.of(2026, 1, 1),
      LocalDate.of(2026, 2, 1),
      0,
      false,
      false,
      0
    );
  }

  private Need buildInvalidNeed() {
    return new Need(
      2L,
      "",
      "",
      0.0f,
      "",
      LocalDate.of(2026, 2, 1),
      LocalDate.of(2026, 1, 1),
      0,
      false,
      false,
      0
    );
  }
}
