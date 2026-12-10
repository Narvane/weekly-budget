package br.com.narvane.application.port.output;

import java.util.List;
import java.util.UUID;
import br.com.narvane.domain.budget.WeeklyAllocation;

public interface WeeklyAllocationStore {
    void replaceForCategory(UUID categoryId, List<WeeklyAllocation> allocations);
    List<WeeklyAllocation> findByCategoryId(UUID categoryId);
    void deleteForCategory(UUID categoryId);
}
