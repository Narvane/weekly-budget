package br.com.narvane.adapters.input.view;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.UUID;

import br.com.narvane.adapters.input.view.component.BrMoneyField;
import br.com.narvane.adapters.input.view.flow.CategoryTemplateFlow;
import br.com.narvane.application.port.output.CategoryTemplateOutputPort.TemplateItem;
import br.com.narvane.domain.budget.AccountType;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route(value = "settings/categories", layout = MainLayout.class)
@PageTitle("Categorias padrão | Narvane")
public class CategorySettingsView extends VerticalLayout {
    private final CategoryTemplateFlow flow;
    private final VerticalLayout rows = new VerticalLayout();

    public CategorySettingsView(CategoryTemplateFlow flow) {
        this.flow = flow;
        setMaxWidth("980px");
        addClassName("page-shell");
        var back = new Button("Orçamentos", VaadinIcon.ARROW_LEFT.create(), event -> getUI().ifPresent(ui -> ui.navigate("")));
        var add = new Button("Adicionar categoria", VaadinIcon.PLUS.create(), event -> openAddDialog());
        add.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        back.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        var title = new H1("Categorias padrão");
        var eyebrow = new Span("PREFERÊNCIAS"); eyebrow.addClassName("eyebrow");
        var heading = new VerticalLayout(eyebrow, title, new Paragraph("Defina os valores iniciais que serão sugeridos em novos orçamentos."));
        heading.addClassName("page-heading");
        var notice = new Paragraph("As alterações se aplicam aos próximos orçamentos. Os já criados mantêm suas categorias atuais.");
        notice.addClassName("soft-note");
        var list = new VerticalLayout(new H2("Modelos salvos"), notice, rows);
        list.addClassName("surface-card"); list.setPadding(true);
        var actions = new HorizontalLayout(add);
        actions.setWidthFull();
        actions.setJustifyContentMode(JustifyContentMode.END);
        add(back, heading, actions, list);
        refresh();
    }

    private void refresh() {
        flow.controller().open();
        rows.removeAll();
        for (TemplateItem template : flow.presenter().state()) rows.add(templateRow(template));
        if (flow.presenter().errorMessage() != null) Notification.show(flow.presenter().errorMessage());
    }

    private VerticalLayout templateRow(TemplateItem template) {
        var name = new TextField("Nome");
        name.setValue(template.name());
        var account = accountSelect(template.accountType());
        var amount = new BrMoneyField("Valor padrão");
        amount.setMoneyValue(template.defaultTotal());
        var save = new Button("Salvar", VaadinIcon.CHECK.create(), event -> {
            if (name.isEmpty()) { name.setErrorMessage("Informe um nome."); name.setInvalid(true); return; }
            if (!amount.validateRequired()) return;
            flow.controller().save(template.id(), name.getValue(), account.getValue(), amount.moneyValue().orElseThrow(), template.position());
            refresh();
        });
        var delete = new Button("Remover", VaadinIcon.TRASH.create(), event -> {
            flow.controller().delete(template.id());
            refresh();
        });
        delete.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY);
        var controls = new HorizontalLayout(name, account, amount, save, delete);
        controls.addClassName("mobile-wrap");
        controls.setWidthFull();
        controls.setAlignItems(Alignment.END);
        controls.setFlexGrow(2, name);
        var row = new VerticalLayout(controls);
        row.addClassName("surface-card"); row.setPadding(true);
        return row;
    }

    private void openAddDialog() {
        var name = new TextField("Nome da categoria");
        var account = accountSelect(AccountType.SAVINGS);
        var amount = new BrMoneyField("Valor padrão");
        amount.setMoneyValue(BigDecimal.ZERO.setScale(2));
        var content = new VerticalLayout(name, account, amount);
        content.setPadding(false);
        var dialog = new Dialog();
        dialog.setHeaderTitle("Nova categoria padrão");
        var cancel = new Button("Cancelar", event -> dialog.close());
        var save = new Button("Adicionar", event -> {
            if (name.isEmpty()) { name.setErrorMessage("Informe um nome."); name.setInvalid(true); return; }
            if (!amount.validateRequired()) return;
            int nextPosition = flow.presenter().state().stream().mapToInt(TemplateItem::position).max().orElse(-1) + 1;
            flow.controller().save(UUID.randomUUID(), name.getValue(), account.getValue(), amount.moneyValue().orElseThrow(), nextPosition);
            if (flow.presenter().errorMessage() != null) { Notification.show(flow.presenter().errorMessage()); return; }
            dialog.close();
            refresh();
        });
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        var actions = new HorizontalLayout(cancel, save);
        actions.setJustifyContentMode(JustifyContentMode.END);
        dialog.add(content, actions);
        dialog.open();
    }

    private Select<AccountType> accountSelect(AccountType value) {
        var select = new Select<AccountType>();
        select.setLabel("Conta");
        select.setItems(AccountType.values());
        select.setItemLabelGenerator(type -> type == AccountType.CURRENT_ACCOUNT ? "Conta corrente" : "Poupança");
        select.setValue(value);
        return select;
    }
}
