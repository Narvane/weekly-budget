package br.com.narvane.adapters.output.persistence;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

public class WeeklyAllocationKey implements Serializable {
    public UUID categoryId;
    public UUID weekId;
    public WeeklyAllocationKey() { }
    public WeeklyAllocationKey(UUID categoryId, UUID weekId) { this.categoryId = categoryId; this.weekId = weekId; }
    @Override public boolean equals(Object other) {
        return other instanceof WeeklyAllocationKey key && Objects.equals(categoryId, key.categoryId) && Objects.equals(weekId, key.weekId);
    }
    @Override public int hashCode() { return Objects.hash(categoryId, weekId); }
}
