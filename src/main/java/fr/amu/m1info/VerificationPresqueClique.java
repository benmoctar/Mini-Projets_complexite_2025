package fr.amu.m1info;

public class VerificationPresqueClique {
    public static boolean estPresqueClique(Graphe graphe, int[] sommetsSousEnsemble) {
        int k = sommetsSousEnsemble.length;
        if (k <= 1) return true;
        int nbAretesExistantes = 0;
        int nbAretesPossibles = k * (k - 1) / 2;

        for (int i = 0; i < k; i++) {
            for (int j = i + 1; j < k; j++) {
                int u = sommetsSousEnsemble[i];
                int v = sommetsSousEnsemble[j];
                if (graphe.aretes[u][v]) {
                    nbAretesExistantes++;
                }
            }
        }
        return nbAretesExistantes >= nbAretesPossibles - 1;
    }

}
