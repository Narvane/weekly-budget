package br.com.narvane.adapters.input.view.component;

import java.util.Arrays;
import java.util.Objects;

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
import com.github.appreciated.apexcharts.config.tooltip.builder.YBuilder;
import com.github.appreciated.apexcharts.config.xaxis.builder.LabelsBuilder;
import com.github.appreciated.apexcharts.helper.Formatter;
import com.github.appreciated.apexcharts.helper.Series;

public final class MonitoringChart {
    private static final Formatter BRL_TOOLTIP = () ->
            "function(val) { if (val === null || val === undefined) return ''; "
                    + "return new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' }).format(val); }";
    private static final Formatter BRL_AXIS = () ->
            "function(val) { if (val === null || val === undefined) return ''; "
                    + "return new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL', "
                    + "maximumFractionDigits: 0 }).format(val); }";

    private MonitoringChart() { }

    public static ApexCharts line(String[] categories, Double[] planned, Double[] spent, Double[] trend,
                                  String yTitle, double height) {
        var builder = ApexChartsBuilder.get()
                .withChart(ChartBuilder.get()
                        .withType(Type.LINE)
                        .withToolbar(ToolbarBuilder.get().withShow(false).build())
                        .build())
                .withColors("#16796f", "#b96b32", "#7b8a83")
                .withStroke(StrokeBuilder.get()
                        .withCurve(Curve.STRAIGHT)
                        .withWidthArray(2.5, 2.5, 1.5)
                        .build())
                .withDataLabels(DataLabelsBuilder.get().withEnabled(false).build())
                .withGrid(GridBuilder.get()
                        .withBorderColor("#e5ece5")
                        .withStrokeDashArray(4.0)
                        .build())
                .withXaxis(XAxisBuilder.get()
                        .withCategories(categories)
                        .withLabels(LabelsBuilder.get()
                                .withRotate(-35.0)
                                .withHideOverlappingLabels(true)
                                .build())
                        .build())
                .withYaxis(YAxisBuilder.get()
                        .withLabels(com.github.appreciated.apexcharts.config.yaxis.builder.LabelsBuilder.get()
                                .withFormatter(BRL_AXIS)
                                .build())
                        .withTitle(com.github.appreciated.apexcharts.config.yaxis.builder.TitleBuilder.get()
                                .withText(yTitle)
                                .build())
                        .build())
                .withLegend(LegendBuilder.get()
                        .withPosition(Position.BOTTOM)
                        .withHorizontalAlign(HorizontalAlign.CENTER)
                        .build())
                .withTooltip(TooltipBuilder.get()
                        .withShared(true)
                        .withTheme("light")
                        .withY(YBuilder.get().withFormatter(BRL_TOOLTIP).build())
                        .build());
        var plannedSeries = new Series<Double>("Orçado", planned);
        var spentSeries = new Series<Double>("Gasto", spent);
        if (trend != null && Arrays.stream(trend).anyMatch(Objects::nonNull)) {
            builder.withSeries(plannedSeries, spentSeries, new Series<Double>("Tendência", trend));
        } else {
            builder.withSeries(plannedSeries, spentSeries);
        }
        var chart = builder.build();
        chart.setWidth("100%");
        chart.setHeight(height + "px");
        chart.addClassName("monitoring-chart");
        return chart;
    }
}
