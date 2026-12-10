package br.com.narvane.adapters.input.view;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import com.vaadin.flow.component.ComponentUtil;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.shared.Registration;

/**
 * Estado compartilhado do shell da aplicação, com escopo por UI.
 *
 * <p>As views publicam o totalizador principal do contexto atual e o
 * {@link MainLayout} o exibe na barra de navegação. O estado vive enquanto a
 * UI existir, mas cada view é responsável por publicar o valor; o layout limpa
 * o totalizador a cada navegação para não exibir valores de telas anteriores.</p>
 */
public final class AppShellState implements Serializable {

    /**
     * Totalizador principal exibido na barra de navegação.
     *
     * @param label    rótulo curto do valor, por exemplo "Saldo a distribuir"
     * @param value    valor já formatado para exibição
     * @param sourceId id do elemento que contém o mesmo valor na área de
     *                 conteúdo, usado para decidir quando exibi-lo na navbar
     */
    public record Totalizer(String label, String value, String sourceId) implements Serializable {
        public Totalizer {
            if (label == null || label.isBlank()) {
                throw new IllegalArgumentException("O rótulo do totalizador é obrigatório.");
            }
            if (value == null || value.isBlank()) {
                throw new IllegalArgumentException("O valor do totalizador é obrigatório.");
            }
        }
    }

    private final List<Consumer<Totalizer>> listeners = new ArrayList<>();
    private Totalizer totalizer;

    private AppShellState() {
    }

    /**
     * Retorna o estado da UI atual, criando-o sob demanda.
     *
     * @return o estado da UI atual, ou {@code null} quando não há UI corrente
     *         (por exemplo, em testes que não criam uma UI)
     */
    public static AppShellState of() {
        return of(UI.getCurrent());
    }

    public static AppShellState of(UI ui) {
        if (ui == null) {
            return null;
        }
        AppShellState state = ComponentUtil.getData(ui, AppShellState.class);
        if (state == null) {
            state = new AppShellState();
            ComponentUtil.setData(ui, AppShellState.class, state);
        }
        return state;
    }

    public Totalizer totalizer() {
        return totalizer;
    }

    public Registration addTotalizerListener(Consumer<Totalizer> listener) {
        listeners.add(listener);
        return () -> listeners.remove(listener);
    }

    public void publishTotalizer(String label, String value, String sourceId) {
        totalizer = new Totalizer(label, value, sourceId);
        notifyListeners();
    }

    public void clearTotalizer() {
        if (totalizer == null) {
            return;
        }
        totalizer = null;
        notifyListeners();
    }

    private void notifyListeners() {
        for (Consumer<Totalizer> listener : List.copyOf(listeners)) {
            listener.accept(totalizer);
        }
    }
}
