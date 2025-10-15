package fr.amu.m1info;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class PresqueCliqueMaximale {

    /**
     * Trouve une presque-clique maximale en partant d’un sommet choisi aléatoirement.
     */
    public static int[] trouverPresqueCliqueMaximale(Graphe graphe, Random hasard) {
        int n = graphe.nbSommets;
        int sommetInitial = hasard.nextInt(n);

        List<Integer> clique = new ArrayList<>();
        clique.add(sommetInitial);

        boolean progression = true;
        while (progression) {
            progression = false;

            // tenter d’ajouter un sommet extérieur
            for (int v = 0; v < n; v++) {
                if (clique.contains(v)) continue; // déjà dedans

                // tester si clique ∪ {v} est encore une presque-clique
                List<Integer> tentative = new ArrayList<>(clique);
                tentative.add(v);

                int[] tentativeArray = tentative.stream().mapToInt(Integer::intValue).toArray();
                if (VerificationPresqueClique.estPresqueClique(graphe, tentativeArray)) {
                    clique = tentative; // on agrandit
                    progression = true;
                    break; // on repart d’ici
                }
            }
        }

        return clique.stream().mapToInt(Integer::intValue).toArray();
    }
}

