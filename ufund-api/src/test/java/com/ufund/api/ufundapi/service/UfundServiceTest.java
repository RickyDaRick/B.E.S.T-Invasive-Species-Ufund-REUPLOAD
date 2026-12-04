package com.ufund.api.ufundapi.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.ufund.api.ufundapi.entity.Need;
import com.ufund.api.ufundapi.repository.UfundRepository;

/**
 * Unit tests for {@link UfundService}. The repository is mocked so only the
 * service logic is exercised.
 */
@Tag("Service-tier")
public class UfundServiceTest {

    private UfundRepository mockRepository;
    private UfundService service;
    private Need need;

    @BeforeEach
    public void setup() {
        mockRepository = mock(UfundRepository.class);
        service = new UfundService(mockRepository);
        need = new Need(1L, "Blankets", "Warm blankets", 100f, "Rochester",
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 2, 1), 0, false, false, 0);
    }

    // ---------- createNeed ----------

    @Test
    public void testCreateNeedSuccess() {
        when(mockRepository.create(need)).thenReturn(Optional.of(need));

        Optional<Need> result = service.createNeed(need);

        assertTrue(result.isPresent());
        assertSame(need, result.get());
        verify(mockRepository).create(need);
    }

    @Test
    public void testCreateNeedFailure() {
        when(mockRepository.create(need)).thenReturn(Optional.empty());

        Optional<Need> result = service.createNeed(need);

        assertTrue(result.isEmpty());
        verify(mockRepository).create(need);
    }

    // ---------- get ----------

    @Test
    public void testGetFound() {
        when(mockRepository.get(1L)).thenReturn(Optional.of(need));

        Optional<Need> result = service.get(1L);

        assertTrue(result.isPresent());
        assertSame(need, result.get());
    }

    @Test
    public void testGetNotFound() {
        when(mockRepository.get(99L)).thenReturn(Optional.empty());

        assertTrue(service.get(99L).isEmpty());
        verify(mockRepository).get(99L);
    }

    // ---------- list ----------

    @Test
    public void testListWithSearchTextCallsSearch() {
        List<Need> matches = List.of(need);
        when(mockRepository.search("blank")).thenReturn(matches);

        List<Need> result = service.list("blank");

        assertEquals(matches, result);
        verify(mockRepository).search("blank");
        verify(mockRepository, never()).getAll();
    }

    @Test
    public void testListWithNullSearchCallsGetAll() {
        List<Need> all = List.of(need);
        when(mockRepository.getAll()).thenReturn(all);

        List<Need> result = service.list(null);

        assertEquals(all, result);
        verify(mockRepository).getAll();
        verify(mockRepository, never()).search(anyString());
    }

    @Test
    public void testListWithEmptySearchCallsGetAll() {
        when(mockRepository.getAll()).thenReturn(List.of());

        service.list("");

        verify(mockRepository).getAll();
        verify(mockRepository, never()).search(anyString());
    }

    @Test
    public void testListWithBlankSearchCallsGetAll() {
        when(mockRepository.getAll()).thenReturn(List.of());

        service.list("   ");

        verify(mockRepository).getAll();
        verify(mockRepository, never()).search(anyString());
    }

    // ---------- update ----------

    @Test
    public void testUpdateSuccess() {
        when(mockRepository.update(1L, need)).thenReturn(Optional.of(need));

        Optional<Need> result = service.update(1L, need);

        assertTrue(result.isPresent());
        assertSame(need, result.get());
        verify(mockRepository).update(1L, need);
    }

    @Test
    public void testUpdateNotFound() {
        when(mockRepository.update(99L, need)).thenReturn(Optional.empty());

        assertTrue(service.update(99L, need).isEmpty());
        verify(mockRepository).update(99L, need);
    }

    // ---------- delete ----------

    @Test
    public void testDeleteSuccess() {
        when(mockRepository.delete(1L)).thenReturn(true);

        assertTrue(service.delete(1L));
        verify(mockRepository).delete(1L);
    }

    @Test
    public void testDeleteNotFound() {
        when(mockRepository.delete(anyLong())).thenReturn(false);

        assertFalse(service.delete(99L));
        verify(mockRepository).delete(99L);
    }
}
