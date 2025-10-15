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
 * Version finale - Benchmark Sudoku SAT
 * Compatible avec CSV généré par ./gradlew run --args="--benchmark ..."
 * Fonctionne avec formats : 1,0,128,1 ou 1;0,128;1
 * Produit automatiquement benchmark_result.png
 */
public class BenchmarkChart extends JFrame {

    /**
     * Génère un graphique PNG à partir du fichier CSV donné.
     */
    public static void generateChart(String csvPath, String outputFile) throws IOException {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();

        try (BufferedReader br = new BufferedReader(new FileReader(csvPath))) {
            String line;
            boolean firstLine = true;

            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;

                // Ignorer l'en-tête
                if (firstLine && line.toLowerCase().contains("grille")) {
                    firstLine = false;
                    continue;
                }

                // Support des séparateurs ',' ou ';'
                line = line.replace(';', ',');
                String[] parts = line.split(",");

                // Cas : format français "1,0,128,1" → reconstruire 0.128
                if (parts.length >= 4) {
                    try {
                        int grille = Integer.parseInt(parts[0].trim());
                        String timeStr = parts[1].trim() + "." + parts[2].trim(); // 0 + . + 128
                        double temps = Double.parseDouble(timeStr);
                        dataset.addValue(temps, "Temps (s)", "Grille " + grille);
                    } catch (Exception e) {
                        System.err.println("Ligne ignorée (format invalide): " + line);
                    }
                }
                // Cas : format standard 1,0.128,1
                else if (parts.length >= 3) {
                    try {
                        int grille = Integer.parseInt(parts[0].trim());
                        double temps = Double.parseDouble(parts[1].trim().replace(",", "."));
                        dataset.addValue(temps, "Temps (s)", "Grille " + grille);
                    } catch (Exception e) {
                        System.err.println("Ligne ignorée (format invalide): " + line);
                    }
                }
            }
        }

        if (dataset.getColumnCount() == 0) {
            System.err.println("⚠️ Aucun point valide lu dans le CSV !");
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

    /**
     * Mode graphique (si exécuté directement)
     */
    public BenchmarkChart(String csvPath) {
        super("Benchmark Sudoku SAT");
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();

        try (BufferedReader br = new BufferedReader(new FileReader(csvPath))) {
            String line;
            boolean firstLine = true;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                if (firstLine && line.toLowerCase().contains("grille")) {
                    firstLine = false;
                    continue;
                }
                line = line.replace(';', ',');
                String[] parts = line.split(",");
                if (parts.length >= 4) {
                    int grille = Integer.parseInt(parts[0].trim());
                    String timeStr = parts[1].trim() + "." + parts[2].trim();
                    double temps = Double.parseDouble(timeStr);
                    dataset.addValue(temps, "Temps (s)", "Grille " + grille);
                } else if (parts.length >= 3) {
                    int grille = Integer.parseInt(parts[0].trim());
                    double temps = Double.parseDouble(parts[1].trim().replace(",", "."));
                    dataset.addValue(temps, "Temps (s)", "Grille " + grille);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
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

        ChartPanel panel = new ChartPanel(chart);
        setContentPane(panel);
    }

    /**
     * Méthode principale
     */
    public static void main(String[] args) {
        String csvPath = "benchmark_result.csv";
        String pngPath = "benchmark_result.png";

        try {
            generateChart(csvPath, pngPath);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
