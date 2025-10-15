package fr.amu.m1info;

import java.util.ArrayList;
import java.util.List;

public class PresqueCliqueMaximum {

    private static int[] meilleureClique;
    private static int meilleureTaille;

    public static int[] trouverPresqueCliqueMaximum(Graphe graphe) {
        int n = graphe.nbSommets;
        meilleureClique = new int[0];
        meilleureTaille = 0;

        // On explore toutes les parties de {0..n-1}
        backtrack(graphe, new ArrayList<>(), 0);

        return meilleureClique;
    }

    private static void backtrack(Graphe graphe, List<Integer> courant, int prochain) {
        int n = graphe.nbSommets;

        // Vérifier si courant est une presque-clique
        int[] courantArray = courant.stream().mapToInt(Integer::intValue).toArray();
        if (VerificationPresqueClique.estPresqueClique(graphe, courantArray)) {
            if (courant.size() > meilleureTaille) {
                meilleureTaille = courant.size();
                meilleureClique = courantArray;
            }
        } else {
            return; // inutile de continuer
        }

        // Essayer d’ajouter d’autres sommets
        for (int v = prochain; v < n; v++) {
            courant.add(v);
            backtrack(graphe, courant, v + 1);
            courant.remove(courant.size() - 1);
        }
    }
}

