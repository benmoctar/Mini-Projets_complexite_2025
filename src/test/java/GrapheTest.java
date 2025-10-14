import fr.amu.m1info.*;

import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires pour la recherche de presque-cliques
 */
public class GrapheTest {

    Random rand = new Random();
    int nbSommets = 10;
    double probaArete = 0.7;
    int tailleClique = 5;

    Graphe grapheAleatoire = Graphe.genererGrapheAleatoire(nbSommets, probaArete, rand);
    Graphe grapheAvecPresqueClique = Graphe.genererGrapheAvecPresqueClique(nbSommets, probaArete, tailleClique, rand);

    /** Vérifie que l’algorithme de presque-clique maximale renvoie bien un ensemble valide */
    @Test
    public void testPresqueCliqueMaximale() {
        int [] pc = PresqueCliqueMaximale.trouverPresqueCliqueMaximale(grapheAleatoire, rand);
        assertNotNull(pc);
        assertTrue(VerificationPresqueClique.estPresqueClique(grapheAleatoire, pc));
    }


    @Test
    public void testPresqueCliqueMaximum() {
        int [] pc = PresqueCliqueMaximum.trouverPresqueCliqueMaximum(grapheAvecPresqueClique);
        assertNotNull(pc);
        assertTrue(VerificationPresqueClique.estPresqueClique(grapheAvecPresqueClique, pc));
        assertTrue(pc.length >= tailleClique);
    }

    @Test
    public void TestVerificationPresqueClique() {
        boolean estPresqueClique = VerificationPresqueClique.estPresqueClique(grapheAvecPresqueClique, grapheAvecPresqueClique.sommetsPresqueClique);
        assertTrue(estPresqueClique);
    }
    @Test
    public void testPresqueCliqueCompromis() {
        int nbDemarrages = 10;

        int[] presqueClique = PresqueCliqueCompromis.trouverPresqueCliqueCompromis(
                grapheAvecPresqueClique, nbDemarrages, rand);
        assertNotNull(presqueClique, "La presque-clique trouvée ne doit pas être nulle");
        assertTrue(presqueClique.length > 0);
        boolean estValide = VerificationPresqueClique.estPresqueClique(grapheAvecPresqueClique, presqueClique);
        assertTrue(estValide);
        assertTrue(presqueClique.length >= tailleClique - 1);
    }

}
