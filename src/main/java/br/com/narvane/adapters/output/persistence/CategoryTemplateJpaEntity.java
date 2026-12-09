package br.com.narvane.adapters.output.persistence;

import java.math.BigDecimal;
import java.util.UUID;
import br.com.narvane.domain.budget.AccountType;
import br.com.narvane.domain.budget.CategoryTemplate;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "category_template")
public class CategoryTemplateJpaEntity {
    @Id private UUID id;
    @Column(nullable = false, length = 120) private String name;
    @Enumerated(EnumType.STRING) @Column(name = "account_type", nullable = false, length = 24) private AccountType accountType;
    @Column(name = "default_total", nullable = false, precision = 14, scale = 2) private BigDecimal defaultTotal;
    @Column(nullable = false) private int position;
    protected CategoryTemplateJpaEntity() { }
    public static CategoryTemplateJpaEntity from(CategoryTemplate template) {
        var entity = new CategoryTemplateJpaEntity(); entity.id = template.id(); entity.name = template.name();
        entity.accountType = template.accountType(); entity.defaultTotal = template.defaultTotal(); entity.position = template.position();
        return entity;
    }
    public CategoryTemplate toDomain() { return new CategoryTemplate(id, name, accountType, defaultTotal, position); }
}
