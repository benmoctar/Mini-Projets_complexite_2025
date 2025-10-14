package fr.amu.m1info;

import java.io.FileWriter;
import java.io.IOException;
import java.util.*;

public class EtudeExperimentale {

    public static void main(String[] args) throws IOException {
        Random hasard = new Random(42);
        int[] taillesGraphes = {20, 40, 60, 80, 100};
        double[] probabilites = {0.3, 0.5, 0.7};

        int nbEssais = 5; // répéter plusieurs fois pour moyenne
        String nomFichierCSV = "resultats_presque_clique.csv";

        try (FileWriter fw = new FileWriter(nomFichierCSV)) {
            fw.write("n,p,temps_maximale,taille_maximale,temps_compromis,taille_compromis\n");

            for (double p : probabilites) {
                for (int n : taillesGraphes) {
                    System.out.printf("→ Graphe n=%d p=%.2f%n", n, p);

                    long totalTempsMax = 0;
                    long totalTempsComp = 0;
                    double totalTailleMax = 0;
                    double totalTailleComp = 0;

                    for (int essai = 0; essai < nbEssais; essai++) {
                        Graphe g = Graphe.genererGrapheAleatoire(n, p, hasard);

                        // --- Algorithme 1 : presque-clique maximale ---
                        long t1 = System.nanoTime();
                        int[] cliqueMaximale = PresqueCliqueMaximale.trouverPresqueCliqueMaximale(g, hasard);
                        long t2 = System.nanoTime();

                        double densiteMax = densiteSousGraphe(g, cliqueMaximale);
                        totalTempsMax += (t2 - t1);
                        totalTailleMax += cliqueMaximale.length;

                        // --- Algorithme 2 : compromis ---
                        long t3 = System.nanoTime();
                        int[] cliqueCompromis = PresqueCliqueCompromis.trouverPresqueCliqueCompromis(g, 5, hasard);
                        long t4 = System.nanoTime();

                        double densiteComp = densiteSousGraphe(g, cliqueCompromis);
                        totalTempsComp += (t4 - t3);
                        totalTailleComp += cliqueCompromis.length;
                    }

                    double tempsMaxMoyen = totalTempsMax / (nbEssais * 1e6); // ms
                    double tempsCompMoyen = totalTempsComp / (nbEssais * 1e6);
                    double tailleMaxMoyenne = totalTailleMax / nbEssais;
                    double tailleCompMoyenne = totalTailleComp / nbEssais;

                    fw.write(String.format(Locale.US,
                            "%d,%.2f,%.3f,%.2f,%.3f,%.2f%n",
                            n, p, tempsMaxMoyen, tailleMaxMoyenne,
                            tempsCompMoyen, tailleCompMoyenne));
                }
            }
        }

        System.out.println("✅ Résultats enregistrés dans resultats_presque_clique.csv");
    }

    // --- Calcul densité sous-graphe ---
    private static double densiteSousGraphe(Graphe g, int[] sommets) {
        if (sommets.length <= 1) return 0;
        int m = 0;
        for (int i = 0; i < sommets.length; i++) {
            for (int j = i + 1; j < sommets.length; j++) {
                if (g.aArete(sommets[i], sommets[j])) m++;
            }
        }
        return (2.0 * m) / (sommets.length * (sommets.length - 1));
    }
}
