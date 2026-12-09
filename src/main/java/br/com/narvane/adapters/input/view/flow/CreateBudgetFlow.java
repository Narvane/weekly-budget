package br.com.narvane.adapters.input.view.flow;

import br.com.narvane.adapters.input.controller.CreateBudgetController;
import br.com.narvane.adapters.output.presenter.CreateBudgetPresenter;

public record CreateBudgetFlow(CreateBudgetController controller, CreateBudgetPresenter presenter) { }
