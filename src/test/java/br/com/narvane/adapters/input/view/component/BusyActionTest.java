package br.com.narvane.adapters.input.view.component;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class BusyActionTest {
    @Test
    void indicatorStartsHiddenAndIndeterminate() {
        var indicator = BusyAction.indicator();

        assertTrue(indicator.isIndeterminate());
        assertFalse(indicator.isVisible());
        assertEquals("110px", indicator.getWidth());
        assertEquals("110px", indicator.getElement().getStyle().get("width"));
    }
}
