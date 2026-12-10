package br.com.narvane.adapters.input.view;

import com.github.appreciated.apexcharts.ApexCharts;
import com.github.appreciated.apexcharts.ApexChartsBuilder;
import com.github.appreciated.apexcharts.config.builder.ChartBuilder;
import com.github.appreciated.apexcharts.config.builder.DataLabelsBuilder;
import com.github.appreciated.apexcharts.config.builder.GridBuilder;
import com.github.appreciated.apexcharts.config.builder.LegendBuilder;
import com.github.appreciated.apexcharts.config.builder.StrokeBuilder;
import com.github.appreciated.apexcharts.config.builder.TooltipBuilder;
import com.github.appreciated.apexcharts.config.builder.XAxisBuilder;
import com.github.appreciated.apexcharts.config.builder.YAxisBuilder;
import com.github.appreciated.apexcharts.config.chart.Type;
import com.github.appreciated.apexcharts.config.chart.builder.ToolbarBuilder;
import com.github.appreciated.apexcharts.config.legend.HorizontalAlign;
import com.github.appreciated.apexcharts.config.legend.Position;
import com.github.appreciated.apexcharts.config.stroke.Curve;
import com.github.appreciated.apexcharts.helper.Series;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route(value = "charts/sample", layout = MainLayout.class)
@PageTitle("Gráfico de exemplo | WeeklyBudget")
public class ApexChartsSampleView extends VerticalLayout {
    private static final String[] WEEKS = {
            "Semana 1", "Semana 2", "Semana 3", "Semana 4", "Semana 5", "Semana 6"
    };
    private static final Double[] PLANNED = {
            3000.0, 3000.0, 3200.0, 3200.0, 3400.0, 3400.0
    };
    private static final Double[] SPENT = {
            2600.0, 2900.0, 3050.0, 3350.0, 3180.0, 3520.0
    };

    public ApexChartsSampleView() {
        setMaxWidth("1120px");
        addClassName("page-shell");

        var back = new Button("Orçamentos", VaadinIcon.ARROW_LEFT.create(),
                event -> getUI().ifPresent(ui -> ui.navigate("")));
        back.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        var eyebrow = new Span("VALIDAÇÃO TÉCNICA");
        eyebrow.addClassName("eyebrow");
        var heading = new VerticalLayout(eyebrow,
                new H1("Orçamento previsto vs. gasto"),
                new Paragraph("Exemplo de gráfico de linhas para validar a integração do ApexCharts ao Vaadin Flow."));
        heading.addClassName("page-heading");

        var note = new Paragraph("Os valores abaixo são fictícios e servem apenas para demonstrar o componente. "
                + "Esta página não consulta nem altera os orçamentos reais.");
        note.addClassName("soft-note");

        var chartCard = new VerticalLayout(new H2("Acompanhamento semanal"), note, buildChart());
        chartCard.addClassName("surface-card");
        chartCard.setPadding(true);
        chartCard.setWidthFull();

        add(back, heading, chartCard);
    }

    private ApexCharts buildChart() {
        var planned = new Series<>("Orçamento previsto", PLANNED);
        var spent = new Series<>("Gasto", SPENT);

        var chart = ApexChartsBuilder.get()
                .withChart(ChartBuilder.get()
                        .withType(Type.LINE)
                        .withToolbar(ToolbarBuilder.get().withShow(false).build())
                        .build())
                .withColors("#16796f", "#b96b32")
                .withStroke(StrokeBuilder.get()
                        .withCurve(Curve.SMOOTH)
                        .withWidth(3.0)
                        .build())
                .withDataLabels(DataLabelsBuilder.get().withEnabled(false).build())
                .withGrid(GridBuilder.get()
                        .withBorderColor("#e5ece5")
                        .withStrokeDashArray(4.0)
                        .build())
                .withXaxis(XAxisBuilder.get().withCategories(WEEKS).build())
                .withYaxis(YAxisBuilder.get()
                        .withTitle(com.github.appreciated.apexcharts.config.yaxis.builder.TitleBuilder.get()
                                .withText("Valor (R$)")
                                .build())
                        .build())
                .withLegend(LegendBuilder.get()
                        .withPosition(Position.BOTTOM)
                        .withHorizontalAlign(HorizontalAlign.CENTER)
                        .build())
                .withTooltip(TooltipBuilder.get()
                        .withShared(true)
                        .withTheme("light")
                        .build())
                .withSeries(planned, spent)
                .build();
        chart.setWidth("100%");
        chart.setHeight("380px");
        chart.addClassName("sample-chart");
        return chart;
    }
}
