package br.com.narvane.adapters.input.view.component;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;

/**
 * Single entry point for user feedback messages. Every toast uses the same
 * position, the same card layout and a visual variant that distinguishes
 * success, error and informational messages, instead of scattering raw
 * {@link Notification#show} calls across the views.
 */
public final class Feedback {
    private static final int SUCCESS_DURATION_MS = 4000;
    private static final int INFO_DURATION_MS = 4000;
    private static final int ERROR_DURATION_MS = 6000;
    private static final Notification.Position POSITION = Notification.Position.BOTTOM_END;

    private Feedback() {
    }

    public static void success(String message) {
        show(message, "success", NotificationVariant.SUCCESS, VaadinIcon.CHECK_CIRCLE.create(),
                SUCCESS_DURATION_MS, false);
    }

    public static void error(String message) {
        show(message, "error", NotificationVariant.ERROR, VaadinIcon.WARNING.create(),
                ERROR_DURATION_MS, true);
    }

    public static void info(String message) {
        show(message, "info", NotificationVariant.INFO, VaadinIcon.INFO_CIRCLE.create(),
                INFO_DURATION_MS, false);
    }

    private static void show(String message, String kind, NotificationVariant variant, Component icon,
                             int durationMs, boolean assertive) {
        if (message == null || message.isBlank()) {
            return;
        }
        var text = new Span(message);
        text.addClassName("feedback-toast-text");
        icon.addClassName("feedback-toast-icon");
        var content = new HorizontalLayout(icon, text);
        content.addClassName("feedback-toast-content");
        content.setAlignItems(FlexComponent.Alignment.CENTER);

        var notification = new Notification();
        notification.add(content);
        notification.addThemeVariants(variant);
        notification.addClassNames("feedback-toast", "feedback-toast-" + kind);
        notification.setPosition(POSITION);
        notification.setDuration(durationMs);
        notification.setAssertive(assertive);
        notification.open();
    }
}
