package br.com.narvane.adapters.output.persistence;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

public class CurrentAccountAllocationKey implements Serializable {
    public UUID budgetId;
    public UUID weekId;
    public CurrentAccountAllocationKey() { }
    public CurrentAccountAllocationKey(UUID budgetId, UUID weekId) { this.budgetId = budgetId; this.weekId = weekId; }
    @Override public boolean equals(Object other) {
        return other instanceof CurrentAccountAllocationKey key
                && Objects.equals(budgetId, key.budgetId) && Objects.equals(weekId, key.weekId);
    }
    @Override public int hashCode() { return Objects.hash(budgetId, weekId); }
}
