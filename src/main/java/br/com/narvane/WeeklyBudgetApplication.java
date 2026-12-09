package br.com.narvane;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.component.dependency.StyleSheet;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.theme.aura.Aura;

@SpringBootApplication
@StyleSheet(Aura.STYLESHEET)
@CssImport("./styles/narvane.css")
public class WeeklyBudgetApplication implements AppShellConfigurator {
    public static void main(String[] args) {
        SpringApplication.run(WeeklyBudgetApplication.class, args);
    }
}
