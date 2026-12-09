package br.com.narvane.adapters.output.persistence;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WeeklyAllocationJpaRepository extends JpaRepository<WeeklyAllocationJpaEntity, WeeklyAllocationKey> {
    List<WeeklyAllocationJpaEntity> findAllByCategoryId(UUID categoryId);
    void deleteAllByCategoryId(UUID categoryId);
}
