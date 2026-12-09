package br.com.narvane.adapters.input.view.flow;

import br.com.narvane.adapters.input.controller.ListBudgetsController;
import br.com.narvane.adapters.output.presenter.ListBudgetsPresenter;

public record ListBudgetsFlow(ListBudgetsController controller, ListBudgetsPresenter presenter) { }
