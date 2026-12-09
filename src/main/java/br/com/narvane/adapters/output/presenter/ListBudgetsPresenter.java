package br.com.narvane.adapters.output.presenter;

import java.util.List;
import br.com.narvane.application.port.output.ListBudgetsOutputPort;

public class ListBudgetsPresenter implements ListBudgetsOutputPort {
    private List<BudgetListItem> state = List.of();
    @Override public void present(List<BudgetListItem> budgets) { state = List.copyOf(budgets); }
    public List<BudgetListItem> state() { return state; }
}
