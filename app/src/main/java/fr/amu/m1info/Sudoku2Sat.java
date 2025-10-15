package fr.amu.m1info;

import java.io.*;
import java.util.*;

/**
 * Sudoku -> SAT -> Résolution via Minisat
 * Inclut un mode benchmark qui génère benchmark_result.csv avec un format compatible graphique.
 */
public class Sudoku2Sat {

    public static final int N = 9;
    public static final int BLOCK = 3;

    public static int varnum(int i, int j, int k) {
        return (i - 1) * N * N + (j - 1) * N + k;
    }

    public static char[] parseGrid(String s) {
        s = s.trim();
        if (s.length() != N * N)
            throw new IllegalArgumentException("Grille doit avoir 81 caractères");
        for (char c : s.toCharArray()) {
            if (!(c == '.' || (c >= '1' && c <= '9')))
                throw new IllegalArgumentException("Caractères autorisés: '.' ou '1'..'9'");
        }
        return s.toCharArray();
    }

    public static List<int[]> clausesForSudoku(char[] grid, boolean consecutive) {
        List<int[]> clauses = new ArrayList<>();

        // 1. Chaque case contient un chiffre
        for (int i = 1; i <= N; i++) {
            for (int j = 1; j <= N; j++) {
                int[] clause = new int[N];
                for (int k = 1; k <= N; k++) clause[k - 1] = varnum(i, j, k);
                clauses.add(clause);
                for (int k = 1; k <= N; k++) {
                    for (int kp = k + 1; kp <= N; kp++) {
                        clauses.add(new int[]{-varnum(i, j, k), -varnum(i, j, kp)});
                    }
                }
            }
        }

        // 2. Contraintes lignes / colonnes / blocs
        for (int k = 1; k <= N; k++) {
            for (int i = 1; i <= N; i++) {
                int[] rowClause = new int[N];
                for (int j = 1; j <= N; j++) rowClause[j - 1] = varnum(i, j, k);
                clauses.add(rowClause);
                for (int j = 1; j <= N; j++) {
                    for (int jp = j + 1; jp <= N; jp++) {
                        clauses.add(new int[]{-varnum(i, j, k), -varnum(i, jp, k)});
                    }
                }
            }

            for (int j = 1; j <= N; j++) {
                int[] colClause = new int[N];
                for (int i = 1; i <= N; i++) colClause[i - 1] = varnum(i, j, k);
                clauses.add(colClause);
                for (int i = 1; i <= N; i++) {
                    for (int ip = i + 1; ip <= N; ip++) {
                        clauses.add(new int[]{-varnum(i, j, k), -varnum(ip, j, k)});
                    }
                }
            }

            for (int bi = 0; bi < BLOCK; bi++) {
                for (int bj = 0; bj < BLOCK; bj++) {
                    List<int[]> cells = new ArrayList<>();
                    int[] blockClause = new int[N];
                    int idx = 0;
                    for (int di = 1; di <= BLOCK; di++) {
                        for (int dj = 1; dj <= BLOCK; dj++) {
                            int i = bi * BLOCK + di;
                            int j = bj * BLOCK + dj;
                            blockClause[idx++] = varnum(i, j, k);
                            cells.add(new int[]{i, j});
                        }
                    }
                    clauses.add(blockClause);
                    for (int a = 0; a < cells.size(); a++) {
                        for (int b = a + 1; b < cells.size(); b++) {
                            int i1 = cells.get(a)[0], j1 = cells.get(a)[1];
                            int i2 = cells.get(b)[0], j2 = cells.get(b)[1];
                            clauses.add(new int[]{-varnum(i1, j1, k), -varnum(i2, j2, k)});
                        }
                    }
                }
            }
        }

        // 3. Contraintes des valeurs connues
        for (int i = 1; i <= N; i++) {
            for (int j = 1; j <= N; j++) {
                char c = grid[(i - 1) * N + (j - 1)];
                if (c != '.') {
                    int k = c - '0';
                    clauses.add(new int[]{varnum(i, j, k)});
                }
            }
        }

        return clauses;
    }

    public static void writeDimacs(List<int[]> clauses, int numVars, String path) throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter(path))) {
            pw.println("p cnf " + numVars + " " + clauses.size());
            for (int[] c : clauses) {
                for (int lit : c) pw.print(lit + " ");
                pw.println("0");
            }
        }
    }

    public static List<Integer> runMinisat(String cnfPath) throws IOException, InterruptedException {
        File out = File.createTempFile("sat_output", ".txt");
        Process process = new ProcessBuilder("minisat", cnfPath, out.getAbsolutePath())
                .redirectErrorStream(true)
                .start();
        process.waitFor();
        List<Integer> model = null;
        try (BufferedReader br = new BufferedReader(new FileReader(out))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.startsWith("SAT")) model = new ArrayList<>();
                else if (model != null) {
                    for (String s : line.trim().split("\\s+")) {
                        if (s.equals("0")) break;
                        model.add(Integer.parseInt(s));
                    }
                }
            }
        }
        out.delete();
        return model;
    }

    public static int[][] modelToGrid(List<Integer> model) {
        int[][] grid = new int[N][N];
        for (int v : model) {
            if (v > 0) {
                v--;
                int k = v % N + 1;
                v /= N;
                int j = v % N + 1;
                int i = v / N + 1;
                grid[i - 1][j - 1] = k;
            }
        }
        return grid;
    }

    /**
     * Mode benchmark appelé avec --benchmark chemin_fichier
     */
    public static void benchmark(String path) throws Exception {
        List<String> lines = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String l;
            while ((l = br.readLine()) != null) {
                l = l.trim();
                if (!l.isEmpty()) lines.add(l);
            }
        }

        int solvedCount = 0;
        double[] times = new double[lines.size()];

        for (int idx = 0; idx < lines.size(); idx++) {
            String line = lines.get(idx);
            long start = System.nanoTime();
            char[] grid = parseGrid(line);
            List<int[]> clauses = clausesForSudoku(grid, false);
            File cnf = File.createTempFile("sudoku", ".cnf");
            writeDimacs(clauses, N * N * N, cnf.getAbsolutePath());
            List<Integer> model = runMinisat(cnf.getAbsolutePath());
            cnf.delete();
            long end = System.nanoTime();
            double time = (end - start) / 1e9;
            times[idx] = time;
            boolean solved = (model != null);
            if (solved && time < 1.0) solvedCount++;
            System.out.printf(Locale.FRANCE, "Grille %d : %.3f sec%n", idx + 1, time);
        }

        // --- Ecriture du CSV (corrigé avec Locale.US pour le graphique)
        try (PrintWriter writer = new PrintWriter("benchmark_result.csv")) {
            writer.println("grille,temps,resolue");
            for (int i = 0; i < lines.size(); i++) {
                writer.printf(Locale.US, "%d,%.3f,%d%n", i + 1, times[i], 1);
            }
        }

        System.out.printf("Résultat : %d grilles < 1s sur %d%n", solvedCount, lines.size());
        System.out.println("Résultats enregistrés dans benchmark_result.csv");

        // --- Génération automatique du graphique
        BenchmarkChart.generateChart("benchmark_result.csv", "benchmark_result.png");
    }

    public static void main(String[] args) throws Exception {
        if (args.length >= 2 && args[0].equals("--benchmark")) {
            benchmark(args[1]);
        } else {
            System.out.println("Usage : java Sudoku2Sat --benchmark fichier.txt");
        }
    }
}
