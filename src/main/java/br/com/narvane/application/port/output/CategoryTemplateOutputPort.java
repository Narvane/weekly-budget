package br.com.narvane.application.port.output;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface CategoryTemplateOutputPort {
    void present(List<TemplateItem> items);
    void presentFailure(String message);
    record TemplateItem(UUID id, String name, BigDecimal defaultTotal, int position) { }
}
