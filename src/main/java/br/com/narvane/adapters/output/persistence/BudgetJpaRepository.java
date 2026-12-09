package br.com.narvane.adapters.output.persistence;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface BudgetJpaRepository extends JpaRepository<BudgetJpaEntity, UUID> { }
