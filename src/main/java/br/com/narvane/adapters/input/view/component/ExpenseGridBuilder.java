package br.com.narvane.adapters.input.view.component;

import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Function;

import br.com.narvane.application.port.output.BudgetMonitoringOutputPort.ExpenseItem;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.ColumnTextAlign;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridSortOrder;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.data.provider.SortDirection;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.data.renderer.LocalDateRenderer;

/**
 * Builds the expense grid shared by the weekly and the budget-wide listings.
 * The week column is optional, and a compact layout keeps the row actions
 * usable when the window is narrow.
 */
public final class ExpenseGridBuilder {
    private static final Locale BRAZIL = Locale.forLanguageTag("pt-BR");
    private static final NumberFormat MONEY = NumberFormat.getCurrencyInstance(BRAZIL);
    private static final DateTimeFormatter FULL_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private ExpenseGridBuilder() {
    }

    public static Grid<ExpenseItem> build(List<ExpenseItem> expenses,
                                          Function<ExpenseItem, String> weekLabel,
                                          boolean compact,
                                          Consumer<ExpenseItem> onEdit,
                                          Consumer<ExpenseItem> onRemove,
                                          String emptyStateText) {
        var grid = new Grid<ExpenseItem>();
        grid.addClassName("monitoring-expense-grid");
        if (compact) grid.addClassName("monitoring-expense-grid-compact");
        grid.setWidthFull();
        grid.setEmptyStateText(emptyStateText);
        grid.setItems(expenses);

        Grid.Column<ExpenseItem> date;
        if (compact) {
            date = grid.addColumn(new LocalDateRenderer<>(ExpenseItem::spentOn, "dd/MM"))
                    .setHeader("Data")
                    .setComparator(ExpenseItem::spentOn)
                    .setWidth("64px")
                    .setFlexGrow(0);
            grid.addColumn(new ComponentRenderer<>(expense -> summaryCell(expense, weekLabel)))
                    .setHeader("Despesa")
                    .setWidth("0px")
                    .setFlexGrow(1);
        } else {
            date = grid.addColumn(new LocalDateRenderer<>(ExpenseItem::spentOn, "dd/MM/yyyy"))
                    .setHeader("Data")
                    .setComparator(ExpenseItem::spentOn)
                    .setWidth("0px")
                    .setFlexGrow(1);
            if (weekLabel != null) {
                grid.addColumn(weekLabel::apply)
                        .setHeader("Semana")
                        .setSortable(false)
                        .setWidth("0px")
                        .setFlexGrow(1);
            }
            grid.addColumn(ExpenseItem::categoryName)
                    .setHeader("Categoria")
                    .setWidth("0px")
                    .setFlexGrow(1);
            grid.addColumn(expense -> expense.description().isBlank() ? "—" : expense.description())
                    .setHeader("Descrição")
                    .setComparator(ExpenseItem::description)
                    .setWidth("0px")
                    .setFlexGrow(2);
            grid.addColumn(expense -> MONEY.format(expense.amount()))
                    .setHeader("Valor")
                    .setComparator(ExpenseItem::amount)
                    .setTextAlign(ColumnTextAlign.END)
                    .setWidth("0px")
                    .setFlexGrow(1);
        }
        grid.addColumn(new ComponentRenderer<>(expense -> actionsCell(expense, onEdit, onRemove)))
                .setHeader("Ações")
                .setSortable(false)
                .setTextAlign(ColumnTextAlign.END)
                .setWidth(compact ? "min(92px, 26vw)" : "min(104px, 26vw)")
                .setFlexGrow(0);

        grid.sort(List.of(new GridSortOrder<>(date, SortDirection.DESCENDING)));
        return grid;
    }

    private static Component summaryCell(ExpenseItem expense, Function<ExpenseItem, String> weekLabel) {
        String title = expense.description().isBlank() ? expense.categoryName() : expense.description();
        var titleSpan = new Span(title);
        titleSpan.addClassName("monitoring-expense-summary-title");
        var amount = new Span(MONEY.format(expense.amount()));
        amount.addClassName("monitoring-expense-summary-amount");
        var metaLine = new Div(amount);
        metaLine.addClassName("monitoring-expense-summary-meta-line");
        if (!expense.description().isBlank()) {
            var category = new Span(expense.categoryName());
            category.addClassName("monitoring-expense-summary-meta");
            metaLine.add(category);
        }
        if (weekLabel != null) {
            var week = new Span(weekLabel.apply(expense));
            week.addClassName("monitoring-expense-summary-meta");
            metaLine.add(week);
        }
        var summary = new Div(titleSpan, metaLine);
        summary.addClassName("monitoring-expense-summary");
        return summary;
    }

    private static Component actionsCell(ExpenseItem expense, Consumer<ExpenseItem> onEdit,
                                         Consumer<ExpenseItem> onRemove) {
        var edit = new Button(VaadinIcon.EDIT.create(), event -> onEdit.accept(expense));
        edit.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        edit.setAriaLabel("Editar " + describe(expense));
        var remove = new Button(VaadinIcon.TRASH.create(), event -> onRemove.accept(expense));
        remove.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ERROR);
        remove.setAriaLabel("Remover " + describe(expense));
        var actions = new Div(edit, remove);
        actions.addClassName("monitoring-expense-actions");
        return actions;
    }

    private static String describe(ExpenseItem expense) {
        String name = expense.description().isBlank() ? expense.categoryName() : expense.description();
        return name + " de " + expense.spentOn().format(FULL_DATE);
    }
}
