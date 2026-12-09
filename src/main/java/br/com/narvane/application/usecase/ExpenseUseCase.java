package br.com.narvane.application.usecase;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import br.com.narvane.application.port.input.ExpenseInputPort;
import br.com.narvane.application.port.output.BudgetCategoryStore;
import br.com.narvane.application.port.output.BudgetStore;
import br.com.narvane.application.port.output.ExpenseOutputPort;
import br.com.narvane.application.port.output.ExpenseStore;
import br.com.narvane.domain.budget.Budget;
import br.com.narvane.domain.budget.BudgetCategory;
import br.com.narvane.domain.budget.Expense;

public class ExpenseUseCase implements ExpenseInputPort {
    private final BudgetStore budgets;
    private final BudgetCategoryStore categories;
    private final ExpenseStore expenses;
    private final ExpenseOutputPort output;
    public ExpenseUseCase(BudgetStore budgets, BudgetCategoryStore categories, ExpenseStore expenses, ExpenseOutputPort output) {
        this.budgets = budgets; this.categories = categories; this.expenses = expenses; this.output = output;
    }

    @Override public void save(UUID budgetId, UUID expenseId, UUID categoryId, LocalDate spentOn,
                               BigDecimal amount, String description) {
        try {
            Budget budget = requireBudget(budgetId);
            BudgetCategory category = requireCategory(budgetId, categoryId);
            UUID resolvedId = expenseId == null ? UUID.randomUUID() : expenseId;
            if (expenseId != null && expenses.findByBudgetId(budgetId).stream().noneMatch(item -> item.id().equals(expenseId))) {
                throw new IllegalArgumentException("Despesa não encontrada neste orçamento.");
            }
            expenses.save(Expense.forBudget(resolvedId, budget, category, spentOn, amount, description));
            output.present(budgetId, resolvedId, expenseId == null ? "Despesa registrada." : "Despesa atualizada.");
        } catch (IllegalArgumentException | IllegalStateException exception) {
            output.presentFailure(budgetId, exception.getMessage());
        }
    }

    @Override public void delete(UUID budgetId, UUID expenseId) {
        try {
            if (expenses.findByBudgetId(budgetId).stream().noneMatch(item -> item.id().equals(expenseId))) {
                throw new IllegalArgumentException("Despesa não encontrada neste orçamento.");
            }
            expenses.delete(expenseId);
            output.present(budgetId, expenseId, "Despesa removida.");
        } catch (IllegalArgumentException | IllegalStateException exception) {
            output.presentFailure(budgetId, exception.getMessage());
        }
    }

    private Budget requireBudget(UUID budgetId) {
        return budgets.findById(budgetId).orElseThrow(() -> new IllegalArgumentException("Orçamento não encontrado."));
    }
    private BudgetCategory requireCategory(UUID budgetId, UUID categoryId) {
        return categories.findByBudgetId(budgetId).stream().filter(category -> category.id().equals(categoryId)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Categoria não encontrada neste orçamento."));
    }
}
