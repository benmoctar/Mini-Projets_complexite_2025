import fr.amu.m1info.Graphe;
import org.junit.jupiter.api.Test;

import java.util.Random;

public class GrapheTest {

    Random hasard = new Random(42);
    int nbSommets = 10;
    double probaArete = 0.7;
    int tailleClique = 5;

    Graphe grapheAleatoire = Graphe.genererGrapheAleatoire(nbSommets, probaArete, hasard);

    @Test
    public void testPresqueCliqueMaximale(){}

    @Test
    public void testPresqueCliqueMaximum(){}

    @Test
    public void testTrouverPresqueClique() {}

    @Test
    public void TestVerificationPresqueClique(){}


}
