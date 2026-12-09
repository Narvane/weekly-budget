package br.com.narvane.adapters.input.view.flow;

import br.com.narvane.adapters.input.controller.BudgetMonitoringController;
import br.com.narvane.adapters.output.presenter.BudgetMonitoringPresenter;

public record BudgetMonitoringFlow(BudgetMonitoringController controller, BudgetMonitoringPresenter presenter) { }
