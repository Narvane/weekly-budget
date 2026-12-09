package br.com.narvane.adapters.input.view.flow;

import br.com.narvane.adapters.input.controller.OpenBudgetController;
import br.com.narvane.adapters.output.presenter.OpenBudgetPresenter;

public record OpenBudgetFlow(OpenBudgetController controller, OpenBudgetPresenter presenter) { }
