package br.com.narvane.adapters.output.persistence;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryTemplateJpaRepository extends JpaRepository<CategoryTemplateJpaEntity, UUID> {
    List<CategoryTemplateJpaEntity> findAllByOrderByPosition();
}
