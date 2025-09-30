import fr.amu.m1info.Graphe;
import org.junit.jupiter.api.Test;

import java.util.Random;

public class GrapheTest {

    Random rand = new Random(42);
    int nbSommets = 10, tailleClique = 5;
    double probaArete = 0.7;

    Graphe grapheAleatoire = Graphe.genererGrapheAleatoire(nbSommets, probaArete, rand);
    Graphe grapheAvecPresqueClique = Graphe.genererGrapheAvecPresqueClique(nbSommets, probaArete,5, rand);

    @Test
    public void testPresqueCliqueMaximale(){}

    @Test
    public void testPresqueCliqueMaximum(){}

    @Test
    public void testTrouverPresqueClique() {}

    @Test
    public void TestVerificationPresqueClique(){}


}
