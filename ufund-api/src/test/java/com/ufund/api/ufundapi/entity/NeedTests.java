package com.ufund.api.ufundapi.entity;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

public class NeedTests {

	@Test
	void constructorAndGettersShouldReturnNeedValues() {
		Need need = buildValidNeed();

		assertEquals(1L, need.getId());
		assertEquals("School Supplies", need.getName());
		assertEquals("Books for students", need.getDescription());
		assertEquals(500.0f, need.getGoal());
		assertEquals("Rochester", need.getLocation());
		assertEquals(LocalDate.of(2026, 1, 1), need.getStartDate());
		assertEquals(LocalDate.of(2026, 2, 1), need.getEndDate());
	}

	@Test
	void settersShouldUpdateNeedValues() {
		Need need = buildValidNeed();

		need.setId(2L);
		need.setName("Food Pantry");
		need.setDescription("Food for families");
		need.setGoal(750.0f);
		need.setLocation("Buffalo");
		need.setStartDate(LocalDate.of(2026, 3, 1));
		need.setEndDate(LocalDate.of(2026, 4, 1));

		assertEquals(2L, need.getId());
		assertEquals("Food Pantry", need.getName());
		assertEquals("Food for families", need.getDescription());
		assertEquals(750.0f, need.getGoal());
		assertEquals("Buffalo", need.getLocation());
		assertEquals(LocalDate.of(2026, 3, 1), need.getStartDate());
		assertEquals(LocalDate.of(2026, 4, 1), need.getEndDate());
	}

	@Test
	void validNeedShouldNotBeInvalid() {
		assertFalse(buildValidNeed().isInvalid());
	}

	@Test
	void blankNameShouldBeInvalid() {
		Need need = buildValidNeed();
		need.setName("");

		assertTrue(need.isInvalid());
	}

	@Test
	void blankDescriptionShouldBeInvalid() {
		Need need = buildValidNeed();
		need.setDescription("");

		assertTrue(need.isInvalid());
	}

	@Test
	void zeroGoalShouldBeInvalid() {
		Need need = buildValidNeed();
		need.setGoal(0.0f);

		assertTrue(need.isInvalid());
	}

	@Test
	void blankLocationShouldBeInvalid() {
		Need need = buildValidNeed();
		need.setLocation("");

		assertTrue(need.isInvalid());
	}

	@Test
	void endDateBeforeStartDateShouldBeInvalid() {
		Need need = buildValidNeed();
		need.setEndDate(LocalDate.of(2025, 12, 31));

		assertTrue(need.isInvalid());
	}

	@Test
	void missingDateShouldBeInvalid() {
		Need need = buildValidNeed();
		need.setStartDate(null);

		assertFalse(need.isInvalid());
	}

	private Need buildValidNeed() {
		return new Need(
			1L,
			"School Supplies",
			"Books for students",
			500.0f,
			"Rochester",
			LocalDate.of(2026, 1, 1),
			LocalDate.of(2026, 2, 1),
			0,
			false,
			false,
			0
		);
	}
}
