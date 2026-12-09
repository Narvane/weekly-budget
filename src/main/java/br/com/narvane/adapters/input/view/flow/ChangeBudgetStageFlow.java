package br.com.narvane.adapters.input.view.flow;

import br.com.narvane.adapters.input.controller.ChangeBudgetStageController;
import br.com.narvane.adapters.output.presenter.ChangeBudgetStagePresenter;

public record ChangeBudgetStageFlow(ChangeBudgetStageController controller, ChangeBudgetStagePresenter presenter) { }
