package br.com.narvane.adapters.output.presenter;

import java.util.List;
import br.com.narvane.application.port.output.CategoryTemplateOutputPort;

public class CategoryTemplatePresenter implements CategoryTemplateOutputPort {
    private List<TemplateItem> state = List.of();
    private String errorMessage;
    @Override public void present(List<TemplateItem> items) { state = List.copyOf(items); errorMessage = null; }
    @Override public void presentFailure(String message) { errorMessage = message; }
    public List<TemplateItem> state() { return state; }
    public String errorMessage() { return errorMessage; }
}
