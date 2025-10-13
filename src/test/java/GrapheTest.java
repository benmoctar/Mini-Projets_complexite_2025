import fr.amu.m1info.*;

import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires pour la recherche de presque-cliques
 */
public class GrapheTest {

    Random rand = new Random(42);
    int nbSommets = 10;
    double probaArete = 0.7;
    int tailleClique = 5;

    Graphe grapheAleatoire = Graphe.genererGrapheAleatoire(nbSommets, probaArete, rand);
    Graphe grapheAvecPresqueClique = Graphe.genererGrapheAvecPresqueClique(nbSommets, probaArete, tailleClique, rand);

    /** Vérifie que l’algorithme de presque-clique maximale renvoie bien un ensemble valide */
    @Test
    public void testPresqueCliqueMaximale() {
        int [] pc = PresqueCliqueMaximale.trouverPresqueCliqueMaximale(grapheAleatoire, rand);
        assertNotNull(pc, "La presque-clique maximale ne doit pas être nulle");
        assertTrue(VerificationPresqueClique.estPresqueClique(grapheAleatoire, pc),
                "L'ensemble renvoyé doit être une presque-clique valide");
        System.out.println("Presque-clique maximale trouvée : " + pc + " (taille = " + pc.length + ")");
    }

    /** Vérifie que l’algorithme de presque-clique maximum renvoie bien la plus grande presque-clique */
    @Test
    public void testPresqueCliqueMaximum() {
        int [] pc = PresqueCliqueMaximum.trouverPresqueCliqueMaximum(grapheAvecPresqueClique);
        assertNotNull(pc, "La presque-clique maximum ne doit pas être nulle");
        assertTrue(VerificationPresqueClique.estPresqueClique(grapheAvecPresqueClique, pc),
                "Le résultat doit être une presque-clique valide");
        assertTrue(pc.length >= tailleClique,
                "La presque-clique trouvée doit être d'au moins la taille de la clique forcée");
        System.out.println("Presque-clique maximum trouvée : " + pc + " (taille = " + pc.length + ")");
    }

    @Test
    public void TestVerificationPresqueClique() {
        boolean estPresqueClique = VerificationPresqueClique.estPresqueClique(grapheAvecPresqueClique, grapheAvecPresqueClique.sommetsPresqueClique);
        assertTrue(estPresqueClique, "Le sous-ensemble généré devrait être une presque-clique");
    }
    @Test
    public void testPresqueCliqueCompromis() {
        int nbDemarrages = 10;

        int[] presqueClique = PresqueCliqueCompromis.trouverPresqueCliqueCompromis(
                grapheAvecPresqueClique, nbDemarrages, rand);
        assertNotNull(presqueClique, "La presque-clique trouvée ne doit pas être nulle");
        assertTrue(presqueClique.length > 0, "Il doit contenir au moins un sommet");
        boolean estValide = VerificationPresqueClique.estPresqueClique(grapheAvecPresqueClique, presqueClique);
        assertTrue(estValide, "L'ensemble renvoyé doit être une presque-clique valide");

        // Vérifie que la taille est raisonnable (doit être >= à celle de la clique injectée)
        assertTrue(presqueClique.length >= tailleClique - 1,
                "La presque-clique trouvée doit être au moins proche de la taille de la clique forcée");
        System.out.println("Presque-clique (compromis) trouvée : " +
                java.util.Arrays.toString(presqueClique) +
                " (taille = " + presqueClique.length + ")");
    }

}
