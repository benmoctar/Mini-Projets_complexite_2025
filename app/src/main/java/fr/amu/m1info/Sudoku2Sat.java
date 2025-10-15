package fr.amu.m1info;

import java.io.*;
import java.util.*;
import fr.amu.m1info.BenchmarkChart;


public class Sudoku2Sat {

    public static final int N = 9;
    public static final int BLOCK = 3;

    public static int varnum(int i, int j, int k) {
        return (i - 1) * N * N + (j - 1) * N + k;
    }

    public static char[] parseGrid(String s) {
        s = s.trim();
        if (s.length() != N * N) throw new IllegalArgumentException("Grille doit avoir 81 caractères");
        for (char c : s.toCharArray()) {
            if (!(c == '.' || (c >= '1' && c <= '9')))
                throw new IllegalArgumentException("Caractères autorisés: '.' ou '1'..'9'");
        }
        return s.toCharArray();
    }

    public static List<int[]> clausesForSudoku(char[] grid, boolean consecutive) {
        List<int[]> clauses = new ArrayList<>();

        // Contraintes classiques (1 à 9)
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

        for (int i = 1; i <= N; i++) {
            for (int j = 1; j <= N; j++) {
                char c = grid[(i - 1) * N + (j - 1)];
                if (c != '.') {
                    int k = c - '0';
                    clauses.add(new int[]{varnum(i, j, k)});
                }
            }
        }

        if (consecutive) {
            for (int i = 1; i <= N; i++) {
                for (int j = 1; j < N; j++) {
                    for (int k = 1; k <= N; k++) {
                        if (k + 1 <= N)
                            clauses.add(new int[]{-varnum(i, j, k), -varnum(i, j + 1, k + 1)});
                        if (k - 1 >= 1)
                            clauses.add(new int[]{-varnum(i, j, k), -varnum(i, j + 1, k - 1)});
                    }
                }
            }
        }

        return clauses;
    }

    public static void writeDimacs(List<int[]> clauses, int numVars, String outFile) throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter(outFile))) {
            pw.println("p cnf " + numVars + " " + clauses.size());
            for (int[] cl : clauses) {
                for (int lit : cl) pw.print(lit + " ");
                pw.println("0");
            }
        }
    }

    public static List<Integer> runMinisat(String cnfFile) throws IOException, InterruptedException {
        File tmpOut = File.createTempFile("minisat_out", ".txt");
        Process p = new ProcessBuilder("minisat", cnfFile, tmpOut.getAbsolutePath()).redirectErrorStream(true).start();
        p.waitFor();

        List<Integer> model = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(tmpOut))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.equals("SAT")) continue;
                if (line.equals("UNSAT")) return null;
                for (String tok : line.trim().split("\\s+")) {
                    if (tok.equals("0") || tok.isEmpty()) continue;
                    model.add(Integer.parseInt(tok));
                }
            }
        }
        tmpOut.delete();
        return model;
    }

    public static int[][] modelToGrid(List<Integer> model) {
        int[][] grid = new int[N][N];
        for (int lit : model) {
            if (lit > 0) {
                int v = lit - 1;
                int i = v / (N * N) + 1;
                int rem = v % (N * N);
                int j = rem / N + 1;
                int k = rem % N + 1;
                grid[i - 1][j - 1] = k;
            }
        }
        return grid;
    }

    public static void printGrid(int[][] grid) {
        for (int i = 0; i < N; i++) {
            for (int j = 0; j < N; j++) {
                System.out.print(grid[i][j] == 0 ? "." : grid[i][j]);
                System.out.print(" ");
                if ((j + 1) % BLOCK == 0 && j != N - 1) System.out.print("| ");
            }
            System.out.println();
            if ((i + 1) % BLOCK == 0 && i != N - 1)
                System.out.println("---------------------");
        }
    }

    public static void benchmark(String filename) throws IOException{
        int count = 0, total = 0;
        List<Double> times = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(filename));
             PrintWriter pw = new PrintWriter(new FileWriter("benchmark_result.csv"))) {

            pw.println("grille,temps,resolue"); // en-tête CSV

            String line;
            while ((line = br.readLine()) != null) {
                total++;
                try {
                    char[] grid = parseGrid(line);
                    List<int[]> clauses = clausesForSudoku(grid, false);
                    File cnf = File.createTempFile("sudoku", ".cnf");
                    writeDimacs(clauses, N * N * N, cnf.getAbsolutePath());

                    long start = System.nanoTime();
                    List<Integer> model = runMinisat(cnf.getAbsolutePath());
                    long end = System.nanoTime();
                    double seconds = (end - start) / 1e9;
                    times.add(seconds);

                    boolean solved = (model != null && seconds < 1.0);
                    pw.printf("%d,%.3f,%s%n", total, seconds, solved ? "1" : "0");

                    if (solved) count++;
                    cnf.delete();

                    System.out.printf("Grille %d : %.3f sec%n", total, seconds);

                } catch (Exception e) {
                    System.out.println("Erreur sur la grille " + total + " : " + e.getMessage());
                }
            }

            System.out.printf("Résultat : %d grilles < 1s sur %d%n", count, total);
            System.out.println("Résultats enregistrés dans benchmark_result.csv");
            try {
                BenchmarkChart.generateChart("benchmark_result.csv", "benchmark_result.png");
            } catch (IOException e) {
                System.out.println("Erreur lors de la génération du graphique : " + e.getMessage());
            }
        }
    }
    public static void main(String[] args) throws Exception {
        if (args.length == 2 && args[0].equals("--benchmark")) {
            benchmark(args[1]);
            return;
        }

        BenchmarkChart.main(new String[] { "benchmark_result.csv" });


        if (args.length < 1) {
            System.out.println("Usage : java Sudoku2Sat <grille81> [--solve] [--consecutive]");
            System.out.println("       java Sudoku2Sat --benchmark <fichier_grilles>");
            return;
        }
        if (args.length == 1 && args[0].equals("--test-negative")) {
            String grilleInvalide = "111111111" + ".".repeat(72); // trop de '1' dans la première ligne
            char[] grid = parseGrid(grilleInvalide);
            List<int[]> clauses = clausesForSudoku(grid, false);
            int numVars = N * N * N;

            File cnf = File.createTempFile("unsat", ".cnf");
            writeDimacs(clauses, numVars, cnf.getAbsolutePath());
            List<Integer> model = runMinisat(cnf.getAbsolutePath());
            System.out.println(model == null ? "UNSAT (grille invalide détectée)" : "SAT (erreur)");
            cnf.delete();
            return;
        }

        String gridStr = args[0];
        boolean solve = Arrays.asList(args).contains("--solve");
        boolean consecutive = Arrays.asList(args).contains("--consecutive");

        char[] grid = parseGrid(gridStr);
        List<int[]> clauses = clausesForSudoku(grid, consecutive);
        int numVars = N * N * N;

        File cnf = File.createTempFile("sudoku", ".cnf");
        writeDimacs(clauses, numVars, cnf.getAbsolutePath());
        System.out.println("DIMACS écrit : " + cnf);

        if (solve) {
            long start = System.nanoTime();
            List<Integer> model = runMinisat(cnf.getAbsolutePath());
            long end = System.nanoTime();
            double seconds = (end - start) / 1e9;
            System.out.printf("Temps de résolution : %.3f secondes%n", seconds);

            if (model == null) {
                System.out.println("UNSAT");
            } else {
                int[][] sol = modelToGrid(model);
                System.out.println("Solution trouvée :");
                printGrid(sol);
            }
        } else {
            System.out.println("Option --solve non utilisée (CNF seulement).");
        }
    }
}
