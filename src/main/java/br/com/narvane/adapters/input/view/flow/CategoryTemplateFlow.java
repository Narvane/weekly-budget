package br.com.narvane.adapters.input.view.flow;

import br.com.narvane.adapters.input.controller.CategoryTemplateController;
import br.com.narvane.adapters.output.presenter.CategoryTemplatePresenter;

public record CategoryTemplateFlow(CategoryTemplateController controller, CategoryTemplatePresenter presenter) { }
