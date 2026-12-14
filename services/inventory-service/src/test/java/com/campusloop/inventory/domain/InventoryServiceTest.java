package com.campusloop.inventory.domain;

import com.campusloop.inventory.data.InventoryMapper;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** Pure unit tests of the service logic, with the mapper mocked. */
class InventoryServiceTest {

    private final InventoryMapper mapper = mock(InventoryMapper.class);
    private final InventoryService service = new InventoryService(mapper);

    @Test
    void searchLowercasesTrimsAndWrapsInWildcards() {
        when(mapper.findByName("%calc%")).thenReturn(List.of());
        service.findByName("  CALC ");
        verify(mapper).findByName("%calc%");
    }

    @Test
    void searchEscapesLikeWildcards() {
        service.findByName("50%_off!");
        verify(mapper).findByName("%50!%!_off!!%");
    }

    @Test
    void lookupTrimsId() {
        when(mapper.findById("cl-001")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.findById(" cl-001 ")).isInstanceOf(ItemNotFoundException.class);
        verify(mapper).findById("cl-001");
    }

    @Test
    void idOutsideTheAllowedCharactersIsNotFoundWithoutQuerying() { // AC-16b
        assertThatThrownBy(() -> service.findById("\u0107l-001")).isInstanceOf(ItemNotFoundException.class);
        assertThatThrownBy(() -> service.findById("cl-0000000000000001")).isInstanceOf(ItemNotFoundException.class);
        verifyNoInteractions(mapper);
    }

    @Test
    void unknownIdThrowsNotFound() {
        when(mapper.findById("cl-999")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.findById("cl-999"))
                .isInstanceOf(ItemNotFoundException.class)
                .hasMessage("Item not found: cl-999");
    }
}
