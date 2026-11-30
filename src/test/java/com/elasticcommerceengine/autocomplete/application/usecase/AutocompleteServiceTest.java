package com.elasticcommerceengine.autocomplete.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.elasticcommerceengine.autocomplete.application.port.out.AutocompleteMetricsPort;
import com.elasticcommerceengine.autocomplete.application.port.out.AutocompletePort;
import com.elasticcommerceengine.autocomplete.domain.AutocompleteResult;
import com.elasticcommerceengine.autocomplete.domain.AutocompleteSuggestion;
import com.elasticcommerceengine.autocomplete.domain.InvalidAutocompleteQueryException;
import java.util.List;
import org.junit.jupiter.api.Test;

class AutocompleteServiceTest {

    private final AutocompletePort autocompletePort = mock(AutocompletePort.class);
    private final AutocompleteMetricsPort metricsPort = mock(AutocompleteMetricsPort.class);
    private final AutocompleteService service = new AutocompleteService(autocompletePort, metricsPort);

    @Test
    void stripsQueryBeforeSuggestingAndReturnsResult() {
        AutocompleteResult expected = new AutocompleteResult(
                List.of(new AutocompleteSuggestion("Trail Runner", 4)));
        when(autocompletePort.suggest("trail")).thenReturn(expected);

        AutocompleteResult result = service.execute("  trail  ");

        assertThat(result).isEqualTo(expected);
        verify(metricsPort).recordRequest(any(), eq(false));
    }

    @Test
    void recordsEmptyOutcomeWhenNoSuggestions() {
        when(autocompletePort.suggest("zzz")).thenReturn(new AutocompleteResult(List.of()));

        assertThat(service.execute("zzz").isEmpty()).isTrue();
        verify(metricsPort).recordRequest(any(), eq(true));
    }

    @Test
    void rejectsBlankQueryWithoutCallingPort() {
        assertThatThrownBy(() -> service.execute("   "))
                .isInstanceOf(InvalidAutocompleteQueryException.class);
        verify(autocompletePort, never()).suggest(any());
    }
}
