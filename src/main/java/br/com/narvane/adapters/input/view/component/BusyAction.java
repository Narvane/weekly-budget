package br.com.narvane.adapters.input.view.component;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.HasEnabled;
import com.vaadin.flow.component.progressbar.ProgressBar;

/**
 * Runs a server-side action after a fresh client round trip, so the browser can
 * paint the busy state (disabled controls and the indeterminate progress bar)
 * before the action starts. The busy state is always cleared afterwards,
 * whether the action succeeds or fails.
 */
public final class BusyAction {
    private static final String YIELD_TO_BROWSER =
            "return new Promise(resolve => requestAnimationFrame(() => setTimeout(() => resolve(true), 0)))";

    private BusyAction() {
    }

    public static ProgressBar indicator() {
        var indicator = new ProgressBar();
        indicator.setIndeterminate(true);
        indicator.setWidth("110px");
        indicator.setVisible(false);
        return indicator;
    }

    public static void run(Component owner, Component loader, Runnable action, HasEnabled... controls) {
        owner.getUI().ifPresentOrElse(
                ui -> {
                    setBusy(true, loader, controls);
                    ui.getPage().executeJs(YIELD_TO_BROWSER)
                            .then(result -> execute(action, loader, controls),
                                    error -> setBusy(false, loader, controls));
                },
                () -> execute(action, loader, controls));
    }

    private static void execute(Runnable action, Component loader, HasEnabled... controls) {
        try {
            action.run();
        } finally {
            setBusy(false, loader, controls);
        }
    }

    private static void setBusy(boolean busy, Component loader, HasEnabled... controls) {
        if (loader != null) {
            loader.setVisible(busy);
        }
        for (HasEnabled control : controls) {
            control.setEnabled(!busy);
        }
    }
}
