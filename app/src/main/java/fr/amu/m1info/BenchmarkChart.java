package fr.amu.m1info;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;

import javax.swing.*;
import java.io.*;

/**
 * Génère un graphique PNG à partir du CSV du benchmark Sudoku.
 */
public class BenchmarkChart extends JFrame {

    public static void generateChart(String csvPath, String outputFile) throws IOException {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();

        try (BufferedReader br = new BufferedReader(new FileReader(csvPath))) {
            String line;
            boolean first = true;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;

                if (first && line.toLowerCase().contains("grille")) {
                    first = false;
                    continue;
                }

                String[] parts = line.split(",");
                try {
                    int grille = Integer.parseInt(parts[0].trim());
                    double temps = Double.parseDouble(parts[1].trim().replace(",", "."));
                    dataset.addValue(temps, "Temps (s)", "Grille " + grille);
                } catch (Exception e) {
                    System.err.println("Ligne ignorée : " + line);
                }
            }
        }

        JFreeChart chart = ChartFactory.createLineChart(
                "Benchmark Sudoku SAT",
                "Grille",
                "Temps (s)",
                dataset,
                PlotOrientation.VERTICAL,
                true,
                true,
                false
        );

        ChartUtils.saveChartAsPNG(new File(outputFile), chart, 1000, 600);
        System.out.println("✅ Graphique PNG généré : " + outputFile);
    }

    public static void main(String[] args) {
        try {
            generateChart("benchmark_result.csv", "benchmark_result.png");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
