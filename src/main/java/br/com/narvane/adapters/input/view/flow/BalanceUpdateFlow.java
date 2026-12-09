package br.com.narvane.adapters.input.view.flow;

import br.com.narvane.adapters.input.controller.BalanceUpdateController;
import br.com.narvane.adapters.output.presenter.BalanceUpdatePresenter;

public record BalanceUpdateFlow(BalanceUpdateController controller, BalanceUpdatePresenter presenter) { }
