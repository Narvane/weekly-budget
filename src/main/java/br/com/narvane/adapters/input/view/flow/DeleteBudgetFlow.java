package br.com.narvane.adapters.input.view.flow;

import br.com.narvane.adapters.input.controller.DeleteBudgetController;
import br.com.narvane.adapters.output.presenter.DeleteBudgetPresenter;

public record DeleteBudgetFlow(DeleteBudgetController controller, DeleteBudgetPresenter presenter) { }
