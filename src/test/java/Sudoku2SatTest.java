import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class Sudoku2SatTest {

    static final int N = 9;

    @Test
    public void testGrilleValideRetourneSAT() throws Exception {
        String grille = "53..7....6..195....98....6.8...6...34..8..6...3...2...6....28....419..5....8..79";
        char[] grid = Sudoku2Sat.parseGrid(grille);
        List<int[]> clauses = Sudoku2Sat.clausesForSudoku(grid, false);
        File cnf = File.createTempFile("sat", ".cnf");
        Sudoku2Sat.writeDimacs(clauses, N * N * N, cnf.getAbsolutePath());
        List<Integer> model = Sudoku2Sat.runMinisat(cnf.getAbsolutePath());
        cnf.delete();

        assertNotNull(model, "La grille valide devrait retourner SAT");
    }

    @Test
    public void testGrilleInvalideRetourneUNSAT() throws Exception {
        String grille = "111111111" + ".".repeat(72); // trop de '1' dans la première ligne
        char[] grid = Sudoku2Sat.parseGrid(grille);
        List<int[]> clauses = Sudoku2Sat.clausesForSudoku(grid, false);
        File cnf = File.createTempFile("unsat", ".cnf");
        Sudoku2Sat.writeDimacs(clauses, N * N * N, cnf.getAbsolutePath());
        List<Integer> model = Sudoku2Sat.runMinisat(cnf.getAbsolutePath());
        cnf.delete();

        assertNull(model, "La grille invalide devrait retourner UNSAT");
    }

    @Test
    public void testContrainteConsecutiveAjouteClauses() {
        String grille = ".".repeat(81);
        char[] grid = Sudoku2Sat.parseGrid(grille);
        List<int[]> sansContrainte = Sudoku2Sat.clausesForSudoku(grid, false);
        List<int[]> avecContrainte = Sudoku2Sat.clausesForSudoku(grid, true);

        assertTrue(avecContrainte.size() > sansContrainte.size(),
                "La contrainte d'adjacence devrait ajouter des clauses supplémentaires");
    }

    @Test
    public void testParseGridValide() {
        String grille = ".".repeat(81);
        char[] grid = Sudoku2Sat.parseGrid(grille);
        assertEquals(81, grid.length);
    }

    @Test
    public void testParseGridInvalideTaille() {
        String grille = ".".repeat(80);
        assertThrows(IllegalArgumentException.class, () -> Sudoku2Sat.parseGrid(grille));
    }

    @Test
    public void testParseGridInvalideCaractere() {
        String grille = ".".repeat(80) + "X";
        assertThrows(IllegalArgumentException.class, () -> Sudoku2Sat.parseGrid(grille));
    }

    @Test
    public void testModelToGridConversion() throws Exception {
        // Grille vide, solution triviale
        String grille = ".".repeat(81);
        char[] grid = Sudoku2Sat.parseGrid(grille);
        List<int[]> clauses = Sudoku2Sat.clausesForSudoku(grid, false);
        File cnf = File.createTempFile("model", ".cnf");
        Sudoku2Sat.writeDimacs(clauses, N * N * N, cnf.getAbsolutePath());
        List<Integer> model = Sudoku2Sat.runMinisat(cnf.getAbsolutePath());
        cnf.delete();

        int[][] solution = Sudoku2Sat.modelToGrid(model);
        assertEquals(9, solution.length);
        assertEquals(9, solution[0].length);
    }
}
