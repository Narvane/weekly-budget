package br.com.narvane.adapters.input.view.component;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

class BrMoneyParserTest {
    @Test
    void parsesUngroupedValue() {
        assertEquals(new BigDecimal("1500.00"), BrMoneyParser.parsePtBr("1500,00"));
    }

    @Test
    void parsesGroupedValue() {
        assertEquals(new BigDecimal("1500.00"), BrMoneyParser.parsePtBr("1.500,00"));
    }

    @Test
    void parsesCurrencyPrefixedValue() {
        assertEquals(new BigDecimal("1500.00"), BrMoneyParser.parsePtBr("R$ 1.500,00"));
    }

    @Test
    void rejectsNonNumericValue() {
        assertThrows(IllegalArgumentException.class, () -> BrMoneyParser.parsePtBr("abc"));
    }

    @Test
    void rejectsMalformedValue() {
        assertThrows(IllegalArgumentException.class, () -> BrMoneyParser.parsePtBr("1,234,56"));
    }
}
