package br.com.narvane.adapters.input.view.component;

import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

import br.com.narvane.application.port.output.BudgetMonitoringOutputPort.BalanceUpdateItem;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.ColumnTextAlign;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridSortOrder;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.data.provider.SortDirection;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.data.renderer.LocalDateRenderer;

/**
 * Builds the balance update history grid shown in the monitoring view, with
 * the balance, the recognized spending and the row actions.
 */
public final class BalanceUpdateGridBuilder {
    private static final Locale BRAZIL = Locale.forLanguageTag("pt-BR");
    private static final NumberFormat MONEY = NumberFormat.getCurrencyInstance(BRAZIL);
    private static final DateTimeFormatter FULL_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private BalanceUpdateGridBuilder() {
    }

    public static Grid<BalanceUpdateItem> build(List<BalanceUpdateItem> updates,
                                                boolean compact,
                                                Consumer<BalanceUpdateItem> onEdit,
                                                Consumer<BalanceUpdateItem> onRemove,
                                                String emptyStateText) {
        var grid = new Grid<BalanceUpdateItem>();
        grid.addClassName("monitoring-balance-grid");
        if (compact) grid.addClassName("monitoring-balance-grid-compact");
        grid.setWidthFull();
        grid.setEmptyStateText(emptyStateText);
        grid.setItems(updates);

        Grid.Column<BalanceUpdateItem> date = grid.addColumn(
                        new LocalDateRenderer<>(BalanceUpdateItem::effectiveOn, compact ? "dd/MM" : "dd/MM/yyyy"))
                .setHeader("Data")
                .setComparator(BalanceUpdateItem::effectiveOn)
                .setWidth(compact ? "60px" : "0px")
                .setFlexGrow(compact ? 0 : 1);
        grid.addColumn(update -> MONEY.format(update.balance()))
                .setHeader("Saldo")
                .setComparator(BalanceUpdateItem::balance)
                .setTextAlign(ColumnTextAlign.END)
                .setWidth("0px")
                .setFlexGrow(1);
        grid.addColumn(update -> update.recognizedSpending().signum() == 0
                        ? "—" : MONEY.format(update.recognizedSpending()))
                .setHeader(compact ? "Gasto" : "Gasto reconhecido")
                .setComparator(BalanceUpdateItem::recognizedSpending)
                .setTextAlign(ColumnTextAlign.END)
                .setWidth("0px")
                .setFlexGrow(1);
        grid.addColumn(new ComponentRenderer<>(update -> actionsCell(update, onEdit, onRemove)))
                .setHeader("Ações")
                .setSortable(false)
                .setTextAlign(ColumnTextAlign.END)
                .setWidth(compact ? "min(80px, 24vw)" : "min(104px, 26vw)")
                .setFlexGrow(0);

        grid.sort(List.of(new GridSortOrder<>(date, SortDirection.DESCENDING)));
        return grid;
    }

    private static Component actionsCell(BalanceUpdateItem update, Consumer<BalanceUpdateItem> onEdit,
                                         Consumer<BalanceUpdateItem> onRemove) {
        var edit = new Button(VaadinIcon.EDIT.create(), event -> onEdit.accept(update));
        edit.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        edit.setAriaLabel("Editar atualização de " + update.effectiveOn().format(FULL_DATE));
        var remove = new Button(VaadinIcon.TRASH.create(), event -> onRemove.accept(update));
        remove.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ERROR);
        remove.setAriaLabel("Remover atualização de " + update.effectiveOn().format(FULL_DATE));
        var actions = new Div(edit, remove);
        actions.addClassName("monitoring-balance-actions");
        return actions;
    }
}
