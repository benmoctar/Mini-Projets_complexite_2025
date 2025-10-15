package fr.amu.m1info;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.util.List;

public class Sudoku2SatTest {

    private static final int N = 9;

    @Test
    void testGrilleValideRetourneSAT() throws Exception {
        // Grille bien formée avec uniquement '.' et chiffres de 1 à 9
        //String grille = "53..7....6..195....98....6.8...6...34..8..6...3...2...6....28....419..5....8..79";
        String grille = "534678912672195348198342567859761423426853791713924856961537284287419635345286179";
        System.out.println("Longueur grille : " + grille.length());

        char[] grid = Sudoku2Sat.parseGrid(grille);
        List<int[]> clauses = Sudoku2Sat.clausesForSudoku(grid, false);

        File cnf = File.createTempFile("sat", ".cnf");
        try {
            Sudoku2Sat.writeDimacs(clauses, N * N * N, cnf.getAbsolutePath());
            List<Integer> model = Sudoku2Sat.runMinisat(cnf.getAbsolutePath());
            assertNotNull(model, "La grille valide devrait retourner SAT");
        } finally {
            cnf.delete();
        }
    }

    @Test
    void testGrilleInvalideRetourneUNSAT() throws Exception {
        // Trop de '1' dans la première ligne → violation des règles du Sudoku
        String grille = "111111111" + ".".repeat(72);
        char[] grid = Sudoku2Sat.parseGrid(grille);
        List<int[]> clauses = Sudoku2Sat.clausesForSudoku(grid, false);

        File cnf = File.createTempFile("unsat", ".cnf");
        try {
            Sudoku2Sat.writeDimacs(clauses, N * N * N, cnf.getAbsolutePath());
            List<Integer> model = Sudoku2Sat.runMinisat(cnf.getAbsolutePath());
            assertNull(model, "La grille invalide devrait retourner UNSAT");
        } finally {
            cnf.delete();
        }
    }

    @Test
    void testContrainteConsecutiveAjouteClauses() {
        String grille = ".".repeat(81);
        char[] grid = Sudoku2Sat.parseGrid(grille);
        List<int[]> sansContrainte = Sudoku2Sat.clausesForSudoku(grid, false);
        List<int[]> avecContrainte = Sudoku2Sat.clausesForSudoku(grid, true);

        assertTrue(avecContrainte.size() > sansContrainte.size(),
                "La contrainte d'adjacence devrait ajouter des clauses supplémentaires");
    }

    @Test
    void testParseGridValide() {
        String grille = ".".repeat(81);
        char[] grid = Sudoku2Sat.parseGrid(grille);
        assertEquals(81, grid.length);
    }

    @Test
    void testParseGridInvalideTaille() {
        String grille = ".".repeat(80);
        assertThrows(IllegalArgumentException.class, () -> Sudoku2Sat.parseGrid(grille));
    }

    @Test
    void testParseGridInvalideCaractere() {
        String grille = ".".repeat(80) + "X";
        assertThrows(IllegalArgumentException.class, () -> Sudoku2Sat.parseGrid(grille));
    }

    @Test
    void testModelToGridConversion() throws Exception {
        String grille = ".".repeat(81);
        char[] grid = Sudoku2Sat.parseGrid(grille);
        List<int[]> clauses = Sudoku2Sat.clausesForSudoku(grid, false);

        File cnf = File.createTempFile("model", ".cnf");
        try {
            Sudoku2Sat.writeDimacs(clauses, N * N * N, cnf.getAbsolutePath());
            List<Integer> model = Sudoku2Sat.runMinisat(cnf.getAbsolutePath());
            int[][] solution = Sudoku2Sat.modelToGrid(model);

            assertEquals(N, solution.length);
            assertEquals(N, solution[0].length);
        } finally {
            cnf.delete();
        }
    }
}
