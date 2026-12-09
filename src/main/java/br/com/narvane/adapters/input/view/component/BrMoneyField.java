package br.com.narvane.adapters.input.view.component;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Optional;

import com.vaadin.flow.component.InputMode;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;

public class BrMoneyField extends TextField {
    private static final Locale BRAZIL = Locale.forLanguageTag("pt-BR");

    public BrMoneyField(String label) {
        super(label);
        var prefix = new Span("R$");
        prefix.addClassName("amount-prefix");
        setPrefixComponent(prefix);
        setInputMode(InputMode.DECIMAL);
        setPlaceholder("0,00");
        setClearButtonVisible(true);
        setValueChangeMode(ValueChangeMode.EAGER);
        addAttachListener(event -> getElement().executeJs("""
                const field = this;
                if (field.__brCurrencyMaskInstalled) return;
                field.__brCurrencyMaskInstalled = true;
                // TextField renders its input in the light DOM; inputElement is
                // the component's reference to that native input.
                const input = field.inputElement || field.querySelector('input[slot="input"]');
                if (!input) return;
                input.inputMode = 'decimal';
                input.addEventListener('input', () => {
                  if (field.__brCurrencyMasking) return;
                  const digits = input.value.replace(/\\D/g, '');
                  if (!digits) return;
                  const cents = BigInt(digits);
                  const whole = (cents / 100n).toLocaleString('pt-BR');
                  const fraction = (cents % 100n).toString().padStart(2, '0');
                  const formatted = whole + ',' + fraction;
                  if (formatted === input.value) return;
                  field.__brCurrencyMasking = true;
                  input.value = formatted;
                  input.dispatchEvent(new Event('input', { bubbles: true, composed: true }));
                  input.setSelectionRange(formatted.length, formatted.length);
                  field.__brCurrencyMasking = false;
                }, true);
                """));
        addValueChangeListener(event -> validateCurrentInput());
    }

    public Optional<BigDecimal> moneyValue() {
        String text = getValue() == null ? "" : getValue().trim();
        if (text.isEmpty()) return Optional.empty();
        return Optional.of(parsePtBr(text));
    }

    public boolean validateRequired() {
        try {
            Optional<BigDecimal> amount = moneyValue();
            if (amount.isEmpty()) {
                setErrorMessage("Informe um valor.");
                setInvalid(true);
                return false;
            }
            setInvalid(false);
            return true;
        } catch (IllegalArgumentException exception) {
            setErrorMessage(exception.getMessage());
            setInvalid(true);
            return false;
        }
    }

    public void setMoneyValue(BigDecimal value) {
        if (value == null) {
            clear();
            return;
        }
        NumberFormat format = NumberFormat.getNumberInstance(BRAZIL);
        format.setMinimumFractionDigits(2);
        format.setMaximumFractionDigits(2);
        format.setGroupingUsed(true);
        setValue(format.format(value));
    }

    public static BigDecimal parsePtBr(String text) {
        return BrMoneyParser.parsePtBr(text);
    }

    private void validateCurrentInput() {
        String text = getValue() == null ? "" : getValue().trim();
        if (text.isEmpty()) {
            setInvalid(false);
            return;
        }
        try {
            parsePtBr(text);
            setInvalid(false);
        } catch (IllegalArgumentException exception) {
            setErrorMessage(exception.getMessage());
            setInvalid(true);
        }
    }
}
