package software.ulpgc.kata6.Application;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.xy.IntervalXYDataset;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;
import software.ulpgc.kata6.Architecture.Histogram;

import javax.swing.*;
import java.awt.*;

public class Display extends JFrame {

    private Display() throws HeadlessException {
        this.setSize(800, 800);
        this.setLocationRelativeTo(null);
        this.setDefaultCloseOperation(EXIT_ON_CLOSE);
        this.setTitle("Display");
    }

    public static Display create() {
        return new Display();
    }

    public void show(Histogram histogram) {
        this.getContentPane().add(chartPanelWith(histogram));
        this.setVisible(true);
    }

    private Component chartPanelWith(Histogram histogram) {
        return new ChartPanel(chartOf(histogram));
    }

    private JFreeChart chartOf(Histogram histogram) {
        return ChartFactory.createHistogram(
                histogram.title(),
                histogram.x(),
                histogram.y(),
                datasetOf(histogram)
        );
    }

    private IntervalXYDataset datasetOf(Histogram histogram) {
        XYSeriesCollection collection = new XYSeriesCollection();
        collection.addSeries(serieOf(histogram));
        return collection;
    }

    private XYSeries serieOf(Histogram histogram) {
        XYSeries series = new XYSeries(histogram.legend());
        histogram.forEach(b -> series.add((double) b, histogram.count(b)));
        return series;
    }
}
