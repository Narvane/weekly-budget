package br.com.narvane.adapters.input.view.flow;

import br.com.narvane.adapters.input.controller.ExpenseController;
import br.com.narvane.adapters.output.presenter.ExpensePresenter;

public record ExpenseFlow(ExpenseController controller, ExpensePresenter presenter) { }
