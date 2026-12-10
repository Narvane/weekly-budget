package br.com.narvane.adapters.input.view;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import br.com.narvane.adapters.input.view.component.BrMoneyField;
import br.com.narvane.adapters.input.view.component.BusyAction;
import br.com.narvane.adapters.input.view.component.Feedback;
import br.com.narvane.adapters.input.view.flow.CategoryTemplateFlow;
import br.com.narvane.application.port.input.CategoryTemplateInputPort.TemplateUpdate;
import br.com.narvane.application.port.output.CategoryTemplateOutputPort.TemplateItem;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.textfield.TextFieldVariant;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route(value = "settings/categories", layout = MainLayout.class)
@PageTitle("Categorias padrão | WeeklyBudget")
public class CategorySettingsView extends VerticalLayout {
    private final CategoryTemplateFlow flow;
    private final VerticalLayout rows = new VerticalLayout();
    private final Paragraph emptyNote = new Paragraph(
            "Nenhuma categoria padrão. Adicione a primeira para sugerir valores em novos orçamentos.");
    private final Div columnHeader = new Div(new Span("Categoria"), new Span("Valor padrão"), new Span());
    private final List<TemplateRow> draft = new ArrayList<>();
    private final ProgressBar busy = BusyAction.indicator();
    private Button saveButton;

    public CategorySettingsView(CategoryTemplateFlow flow) {
        this.flow = flow;
        setMaxWidth("980px");
        addClassName("page-shell");
        var back = new Button("Orçamentos", VaadinIcon.ARROW_LEFT.create(), event -> getUI().ifPresent(ui -> ui.navigate("")));
        var add = new Button("Adicionar categoria", VaadinIcon.PLUS.create(), event -> openAddDialog());
        add.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        saveButton = new Button("Salvar", VaadinIcon.CHECK.create(), event -> saveAll());
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        back.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        var title = new H1("Categorias padrão");
        var eyebrow = new Span("PREFERÊNCIAS"); eyebrow.addClassName("eyebrow");
        var heading = new VerticalLayout(eyebrow, title, new Paragraph("Defina os valores iniciais que serão sugeridos em novos orçamentos."));
        heading.addClassName("page-heading");
        var notice = new Paragraph("As alterações se aplicam aos próximos orçamentos. Os já criados mantêm suas categorias atuais.");
        notice.addClassName("soft-note");
        emptyNote.addClassName("soft-note");
        columnHeader.addClassName("category-template-header");
        rows.setPadding(false);
        rows.setSpacing(false);
        rows.addClassName("category-template-list");
        var list = new VerticalLayout(new H2("Modelos salvos"), notice, columnHeader, emptyNote, rows);
        list.addClassName("surface-card"); list.setPadding(true);
        var actions = new HorizontalLayout(add, busy, saveButton);
        actions.addClassName("category-template-actions");
        actions.addClassName("mobile-wrap");
        actions.setWidthFull();
        actions.setAlignItems(Alignment.CENTER);
        actions.setJustifyContentMode(JustifyContentMode.END);
        add(back, heading, actions, list);
        refresh();
    }

    private void refresh() {
        flow.controller().open();
        draft.clear();
        rows.removeAll();
        for (TemplateItem template : flow.presenter().state()) addRow(template);
        updateEmptyState();
        if (flow.presenter().errorMessage() != null) Feedback.error(flow.presenter().errorMessage());
    }

    private TemplateRow addRow(TemplateItem template) {
        var name = new TextField();
        name.setPlaceholder("Nome da categoria");
        name.setAriaLabel("Nome da categoria");
        name.setValue(template.name());
        name.addThemeVariants(TextFieldVariant.LUMO_SMALL);
        var amount = new BrMoneyField("");
        amount.setAriaLabel("Valor padrão");
        amount.setMoneyValue(template.defaultTotal());
        amount.addThemeVariants(TextFieldVariant.LUMO_SMALL);
        var row = new TemplateRow(template.id(), name, amount);
        var remove = new Button(VaadinIcon.TRASH.create(), event -> removeRow(row));
        remove.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY,
                ButtonVariant.LUMO_ICON, ButtonVariant.LUMO_SMALL);
        remove.setAriaLabel("Remover categoria " + template.name());
        remove.getElement().setAttribute("title", "Remover categoria");
        row.controls = new HorizontalLayout(name, amount, remove);
        row.controls.addClassName("category-template-row");
        row.controls.setWidthFull();
        draft.add(row);
        rows.add(row.controls);
        updateEmptyState();
        return row;
    }

    private void removeRow(TemplateRow row) {
        draft.remove(row);
        rows.remove(row.controls);
        updateEmptyState();
    }

    private void updateEmptyState() {
        emptyNote.setVisible(draft.isEmpty());
        columnHeader.setVisible(!draft.isEmpty());
    }

    private void saveAll() {
        if (!validateDraft()) {
            Feedback.error("Revise os campos destacados antes de salvar as categorias.");
            return;
        }
        BusyAction.run(this, busy, () -> {
            List<TemplateUpdate> updates = draft.stream()
                    .map(row -> new TemplateUpdate(row.id, row.name.getValue(),
                            row.amount.moneyValue().orElseThrow()))
                    .toList();
            flow.controller().saveAll(updates);
            if (flow.presenter().errorMessage() != null) {
                Feedback.error(flow.presenter().errorMessage());
                return;
            }
            refresh();
            Feedback.success("Categorias padrão salvas.");
        }, saveButton);
    }

    private boolean validateDraft() {
        boolean valid = true;
        for (TemplateRow row : draft) {
            if (row.name.isEmpty()) {
                row.name.setErrorMessage("Informe um nome.");
                row.name.setInvalid(true);
                valid = false;
            } else {
                row.name.setInvalid(false);
            }
            if (!row.amount.validateRequired()) valid = false;
        }
        return valid;
    }

    private void openAddDialog() {
        var name = new TextField("Nome da categoria");
        name.setWidthFull();
        var amount = new BrMoneyField("Valor padrão");
        amount.setMoneyValue(BigDecimal.ZERO.setScale(2));
        amount.setWidthFull();
        var fields = new VerticalLayout(name, amount);
        fields.setPadding(false);
        fields.addClassName("category-dialog-fields");
        var dialog = new Dialog();
        dialog.setCloseOnOutsideClick(false);
        dialog.setHeaderTitle("Nova categoria padrão");
        var cancel = new Button("Cancelar", event -> dialog.close());
        cancel.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        var add = new Button("Adicionar", event -> {
            if (name.isEmpty()) { name.setErrorMessage("Informe um nome."); name.setInvalid(true); return; }
            if (!amount.validateRequired()) return;
            addRow(new TemplateItem(UUID.randomUUID(), name.getValue(),
                    amount.moneyValue().orElseThrow(), draft.size()));
            dialog.close();
        });
        add.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        var actions = new HorizontalLayout(cancel, add);
        actions.setWidthFull();
        actions.setAlignItems(Alignment.CENTER);
        actions.setJustifyContentMode(JustifyContentMode.END);
        dialog.add(fields);
        dialog.getFooter().add(actions);
        dialog.open();
    }

    private static final class TemplateRow {
        private final UUID id;
        private final TextField name;
        private final BrMoneyField amount;
        private HorizontalLayout controls;

        private TemplateRow(UUID id, TextField name, BrMoneyField amount) {
            this.id = id;
            this.name = name;
            this.amount = amount;
        }
    }
}
