package com.ufund.api.ufundapi.repository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;

import com.ufund.api.ufundapi.entity.Need;

import tools.jackson.databind.ObjectMapper;

/**
 * Unit tests for {@link UfundFileRepository}. The ObjectMapper is mocked so no
 * real JSON is read or written; a temp file is created only so the
 * repository's {@code file.exists()} check passes and it calls readValue.
 */
@Tag("Persistence-tier")
public class UfundFileRepositoryTest {

    @TempDir
    Path tempDir;

    private ObjectMapper mockObjectMapper;
    private UfundFileRepository repository;
    private Need[] testNeeds;
    private File needsFile;

    private static Need need(long id, String name) {
        return new Need(id, name, name + " description", 100f, "Rochester",
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31), 0, false, false, 0);
    }

    @BeforeEach
    public void setup() throws IOException {
        needsFile = tempDir.resolve("needs.json").toFile();
        Files.writeString(needsFile.toPath(), "[]");

        testNeeds = new Need[] {
            need(0L, "Winter Blankets"),
            need(1L, "Canned Food"),
            need(2L, "Blanket Drive Volunteers")
        };

        mockObjectMapper = mock(ObjectMapper.class);
        when(mockObjectMapper.readValue(needsFile, Need[].class)).thenReturn(testNeeds);

        repository = new UfundFileRepository(needsFile.getPath(), mockObjectMapper);
    }

    // ---------- constructor / load ----------

    @Test
    public void testConstructorLoadsNeedsFromFile() {
        for (Need n : testNeeds) {
            Optional<Need> loaded = repository.get(n.getId());
            assertTrue(loaded.isPresent(), "need " + n.getId() + " should be loaded");
            assertSame(n, loaded.get());
        }
        verify(mockObjectMapper).readValue(needsFile, Need[].class);
    }

    @Test
    public void testConstructorWithMissingFileStartsEmpty() {
        ObjectMapper mapper = mock(ObjectMapper.class);
        String missing = tempDir.resolve("does_not_exist.json").toString();

        UfundFileRepository emptyRepo = new UfundFileRepository(missing, mapper);

        assertTrue(emptyRepo.get(0L).isEmpty());
        verify(mapper, never()).readValue(any(File.class), eq(Need[].class));
    }

    // ---------- get ----------

    @Test
    public void testGetExisting() {
        Optional<Need> result = repository.get(1L);

        assertTrue(result.isPresent());
        assertEquals("Canned Food", result.get().getName());
    }

    @Test
    public void testGetMissing() {
        assertTrue(repository.get(99L).isEmpty());
    }

    // ---------- getAll ----------

    @Test
    public void testGetAllReturnsEveryNeed() {
        List<Need> all = repository.getAll();

        assertNotNull(all);
        assertEquals(testNeeds.length, all.size());
        for (Need n : testNeeds) {
            assertTrue(all.contains(n));
        }
    }

    @Test
    public void testGetAllOnEmptyRepositoryReturnsEmptyList() {
        UfundFileRepository emptyRepo = new UfundFileRepository(
                tempDir.resolve("none.json").toString(), mock(ObjectMapper.class));

        List<Need> all = emptyRepo.getAll();

        assertNotNull(all);
        assertTrue(all.isEmpty());
    }

    // ---------- create ----------

    @Test
    public void testCreateAddsNeedAndSaves() {
        Need newNeed = new Need(null, "Coats", "Winter coats", 50f, "Buffalo",
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 3, 1), 0, false, false, 0);

        Optional<Need> result = repository.create(newNeed);

        assertTrue(result.isPresent());
        assertNotNull(result.get().getId());
        assertSame(newNeed, repository.get(result.get().getId()).orElseThrow());
        verify(mockObjectMapper).writeValue(eq(needsFile), any(Object.class));
    }

    @Test
    public void testCreateAssignsIdNotAlreadyInUse() {
        Need newNeed = new Need(null, "Coats", "Winter coats", 50f, "Buffalo",
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 3, 1), 0, false, false, 0);

        Need created = repository.create(newNeed).orElseThrow();

        // Existing ids are 0, 1, 2, so the new need must get a fresh id
        // and must not overwrite an existing need.
        assertEquals(3L, created.getId());
        assertEquals("Blanket Drive Volunteers", repository.get(2L).orElseThrow().getName());
    }

    @Test
    public void testCreateAssignsUniqueIdsToConsecutiveNeeds() {
        Need a = repository.create(need(-1L, "A")).orElseThrow();
        Need b = repository.create(need(-1L, "B")).orElseThrow();

        assertNotEquals(a.getId(), b.getId());
    }

    @Test
    @SuppressWarnings("unchecked")
    public void testCreateWritesAllNeedsToFile() {
        repository.create(need(-1L, "Coats"));

        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(mockObjectMapper).writeValue(eq(needsFile), captor.capture());
        Collection<Need> written = new ArrayList<>((Collection<Need>) captor.getValue());
        assertEquals(testNeeds.length + 1, written.size());
    }

    @Test
    public void testCreateReturnsEmptyWhenSaveFails() {
        doThrow(new RuntimeException("disk full"))
                .when(mockObjectMapper).writeValue(any(File.class), any(Object.class));

        Optional<Need> result = repository.create(need(-1L, "Coats"));

        assertTrue(result.isEmpty());
    }

    @Test
    public void testCreateDoesNotKeepNeedWhenSaveFails() {
        doThrow(new RuntimeException("disk full"))
                .when(mockObjectMapper).writeValue(any(File.class), any(Object.class));

        repository.create(need(-1L, "Coats"));

        // A failed create should not leave the need in the cupboard.
        assertTrue(repository.search("Coats").isEmpty());
    }

    // ---------- search ----------

    @Test
    public void testSearchMatchesSubstringCaseInsensitive() {
        List<Need> results = repository.search("BLANKET");

        assertEquals(2, results.size());
        assertTrue(results.contains(testNeeds[0]));
        assertTrue(results.contains(testNeeds[2]));
    }

    @Test
    public void testSearchTrimsWhitespace() {
        List<Need> results = repository.search("  canned  ");

        assertEquals(1, results.size());
        assertSame(testNeeds[1], results.get(0));
    }

    @Test
    public void testSearchNoMatches() {
        assertTrue(repository.search("zzz").isEmpty());
    }

    @Test
    public void testSearchNullReturnsEmpty() {
        List<Need> results = repository.search(null);

        assertNotNull(results);
        assertTrue(results.isEmpty());
    }

    @Test
    public void testSearchEmptyStringReturnsEmpty() {
        assertTrue(repository.search("").isEmpty());
    }

    @Test
    public void testSearchSkipsNeedsWithNullName() {
        testNeeds[1].setName(null);

        List<Need> results = repository.search("blanket");

        assertEquals(0, results.size());
    }

    // ---------- update ----------

    @Test
    public void testUpdateExistingNeed() {
        Need updated = need(1L, "Canned Soup");

        Optional<Need> result = repository.update(1L, updated);

        assertTrue(result.isPresent());
        assertEquals("Canned Soup", result.get().getName());
        assertEquals(1L, result.get().getId());
        assertEquals("Canned Soup", repository.get(1L).orElseThrow().getName());
        verify(mockObjectMapper).writeValue(eq(needsFile), any(Object.class));
    }

    @Test
    public void testUpdateUsesPathIdEvenIfBodyIdDiffers() {
        Need updated = need(55L, "Canned Soup");

        Optional<Need> result = repository.update(1L, updated);

        assertTrue(result.isPresent());
        assertEquals(1L, result.get().getId());
        assertTrue(repository.get(55L).isEmpty());
    }

    @Test
    public void testUpdateMissingNeedReturnsEmpty() {
        Optional<Need> result = repository.update(99L, need(99L, "Ghost"));

        assertTrue(result.isEmpty());
        assertTrue(repository.get(99L).isEmpty());
    }

    // ---------- delete ----------

    @Test
    public void testDeleteExistingNeed() {
        assertTrue(repository.delete(1L));

        assertTrue(repository.get(1L).isEmpty());
        verify(mockObjectMapper).writeValue(eq(needsFile), any(Object.class));
    }

    @Test
    public void testDeleteMissingNeedReturnsFalse() {
        assertFalse(repository.delete(99L));

        for (Need n : testNeeds) {
            assertTrue(repository.get(n.getId()).isPresent());
        }
    }

    @Test
    public void testDeleteTwiceSecondReturnsFalse() {
        assertTrue(repository.delete(0L));
        assertFalse(repository.delete(0L));
    }
}