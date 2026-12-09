package br.com.narvane.application.usecase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import br.com.narvane.adapters.output.presenter.DeleteBudgetPresenter;
import br.com.narvane.application.port.output.BudgetStore;
import br.com.narvane.domain.budget.Budget;

class DeleteBudgetUseCaseTest {
    private final BudgetStore store = mock(BudgetStore.class);
    private final DeleteBudgetPresenter presenter = new DeleteBudgetPresenter();
    private final DeleteBudgetUseCase useCase = new DeleteBudgetUseCase(store, presenter);

    private static final UUID ID = UUID.randomUUID();

    private static Budget budget() {
        return Budget.create(ID, "Casa", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 2, 1),
                new BigDecimal("1000.00"), Instant.parse("2026-01-01T00:00:00Z"));
    }

    @Test
    void deletesExistingBudget() {
        when(store.findById(ID)).thenReturn(Optional.of(budget()));

        useCase.delete(ID);

        verify(store).delete(ID);
        assertEquals(ID, presenter.state().budgetId());
        assertEquals("Orçamento excluído.", presenter.state().message());
    }

    @Test
    void reportsMissingBudget() {
        when(store.findById(ID)).thenReturn(Optional.empty());

        useCase.delete(ID);

        verify(store, never()).delete(any());
        assertNull(presenter.state().budgetId());
        assertEquals("Orçamento não encontrado.", presenter.state().message());
    }
}
