package br.com.narvane.adapters.input.view.flow;

import br.com.narvane.adapters.input.controller.BudgetPlanningController;
import br.com.narvane.adapters.output.presenter.BudgetPlanningPresenter;

public record BudgetPlanningFlow(BudgetPlanningController controller, BudgetPlanningPresenter presenter) { }
