package fr.amu.m1info;

public class VerificationPresqueClique {
    /**
     * Vérifie si un sous-ensemble de sommets forme une presque-clique.
     *
     * @param graphe graphe d’entrée (avec matrice d’adjacence)
     * @param sommetsSousEnsemble liste des sommets X à vérifier
     * @return true si X est une presque-clique, false sinon
     */
    public static boolean estPresqueClique(Graphe graphe, int[] sommetsSousEnsemble) {
        int k = sommetsSousEnsemble.length;

        if (k <= 1) return true; // trivialement presque-clique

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
