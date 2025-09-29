package fr.amu.m1info;

import java.util.*;

public class PresqueCliqueCompromis {

    /**
     * Algorithme compromis :
     * - Plusieurs démarrages
     * - Agrandissement glouton
     * - Amélioration locale par swap
     */
    public static int[] trouverPresqueCliqueCompromis(Graphe graphe, int nbDemarrages, Random hasard) {
        int n = graphe.nbSommets;
        int[] meilleureClique = new int[0];

        for (int d = 0; d < nbDemarrages; d++) {
            // Point de départ : un sommet aléatoire
            int sommetInitial = hasard.nextInt(n);
            List<Integer> clique = new ArrayList<>();
            clique.add(sommetInitial);

            // Agrandissement glouton (comme Q3)
            boolean progression = true;
            while (progression) {
                progression = false;
                for (int v = 0; v < n; v++) {
                    if (clique.contains(v)) continue;
                    List<Integer> tentative = new ArrayList<>(clique);
                    tentative.add(v);
                    int[] tentativeArray = tentative.stream().mapToInt(Integer::intValue).toArray();
                    if (VerificationPresqueClique.estPresqueClique(graphe, tentativeArray)) {
                        clique = tentative;
                        progression = true;
                        break;
                    }
                }
            }

            // Amélioration locale : swap (enlever 1, ajouter 2, etc.)
            boolean amelioration = true;
            while (amelioration) {
                amelioration = false;
                for (int v = 0; v < n; v++) {
                    if (clique.contains(v)) continue;
                    for (int u : new ArrayList<>(clique)) {
                        List<Integer> tentative = new ArrayList<>(clique);
                        tentative.remove((Integer) u);
                        tentative.add(v);
                        int[] tentativeArray = tentative.stream().mapToInt(Integer::intValue).toArray();
                        if (VerificationPresqueClique.estPresqueClique(graphe, tentativeArray) && tentative.size() > clique.size()) {
                            clique = tentative;
                            amelioration = true;
                            break;
                        }
                    }
                    if (amelioration) break;
                }
            }

            // Mise à jour du meilleur
            if (clique.size() > meilleureClique.length) {
                meilleureClique = clique.stream().mapToInt(Integer::intValue).toArray();
            }
        }

        return meilleureClique;
    }
}

