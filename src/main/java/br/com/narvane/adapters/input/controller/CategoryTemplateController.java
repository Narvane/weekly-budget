package br.com.narvane.adapters.input.controller;

import java.util.List;
import br.com.narvane.application.port.input.CategoryTemplateInputPort;

public class CategoryTemplateController implements CategoryTemplateInputPort {
    private final CategoryTemplateInputPort input;
    public CategoryTemplateController(CategoryTemplateInputPort input) { this.input = input; }
    @Override public void open() { input.open(); }
    @Override public void saveAll(List<TemplateUpdate> templates) { input.saveAll(templates); }
}
