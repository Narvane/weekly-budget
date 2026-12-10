package br.com.narvane.application.port.input;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface CategoryTemplateInputPort {
    void open();
    void saveAll(List<TemplateUpdate> templates);

    record TemplateUpdate(UUID id, String name, BigDecimal defaultTotal) { }
}
