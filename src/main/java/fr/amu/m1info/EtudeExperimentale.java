package fr.amu.m1info;

import java.io.FileWriter;
import java.io.IOException;
import java.util.*;

/**
 * Classe d’étude expérimentale pour comparer les algorithmes de presque-cliques :
 * - Vérification de presque-clique (analyse du coût de la fonction estPresqueClique)
 * - Recherche maximale
 * - Recherche compromis
 * - Recherche maximum (exacte, exponentielle)
 *
 * Génère un fichier CSV contenant les temps d’exécution moyens et les résultats obtenus.
 */
public class EtudeExperimentale {

    public static void main(String[] args) throws IOException {
        Random hasard = new Random(42);

        // --- paramètres expérimentaux ---
        int[] taillesGraphes = {20, 40, 60, 80, 100}; // tailles à tester
        double[] probabilites = {0.3, 0.5, 0.7};      // densités de graphe
        int nbEssais = 5;                             // nombre d’essais par configuration

        String nomFichierCSV = "resultats_presque_clique.csv";

        try (FileWriter fw = new FileWriter(nomFichierCSV)) {
            fw.write("n,p,"
                    + "temps_verification,taux_verification,"
                    + "temps_maximale,taille_maximale,"
                    + "temps_compromis,taille_compromis,"
                    + "temps_maximum,taille_maximum\n");

            // --- boucle principale sur paramètres (n, p) ---
            for (double p : probabilites) {
                for (int n : taillesGraphes) {
                    System.out.printf("→ Étude pour n=%d, p=%.2f%n", n, p);

                    double totalTempsVerif = 0, totalTauxVerif = 0;
                    double totalTempsMaximale = 0, totalTempsCompromis = 0, totalTempsMaximum = 0;
                    double totalTailleMaximale = 0, totalTailleCompromis = 0, totalTailleMaximum = 0;

                    for (int essai = 0; essai < nbEssais; essai++) {
                        Graphe g = Graphe.genererGrapheAleatoire(n, p, hasard);

                        // --- 1️Vérification de presque-clique ---
                        long t1 = System.nanoTime();
                        int essaisVerif = 20;
                        int nbPresqueCliquesValidees = 0;
                        for (int e = 0; e < essaisVerif; e++) {
                            int tailleSousEnsemble = 2 + hasard.nextInt(Math.max(1, g.nbSommets - 1));

                            // créer un sous-ensemble aléatoire
                            List<Integer> sommets = new ArrayList<>();
                            for (int i = 0; i < g.nbSommets; i++) sommets.add(i);
                            Collections.shuffle(sommets, hasard);
                            int[] sousEnsemble = sommets.subList(0, tailleSousEnsemble)
                                    .stream().mapToInt(Integer::intValue).toArray();

                            boolean estPresqueClique = VerificationPresqueClique.estPresqueClique(g, sousEnsemble);
                            if (estPresqueClique) nbPresqueCliquesValidees++;
                        }
                        long t2 = System.nanoTime();
                        totalTempsVerif += (t2 - t1);
                        totalTauxVerif += (double) nbPresqueCliquesValidees / essaisVerif;

                        // --- 2️Presque-clique maximale ---
                        long t3 = System.nanoTime();
                        int[] r2 = PresqueCliqueMaximale.trouverPresqueCliqueMaximale(g, hasard);
                        long t4 = System.nanoTime();
                        totalTempsMaximale += (t4 - t3);
                        totalTailleMaximale += r2.length;

                        // --- 3️Compromis ---
                        long t5 = System.nanoTime();
                        int[] r3 = PresqueCliqueCompromis.trouverPresqueCliqueCompromis(g, 5, hasard);
                        long t6 = System.nanoTime();
                        totalTempsCompromis += (t6 - t5);
                        totalTailleCompromis += r3.length;

                        // --- 4️Maximum (exact, coûteux) ---
                        long t7 = System.nanoTime();
                        int[] r4 = PresqueCliqueMaximum.trouverPresqueCliqueMaximum(g);
                        long t8 = System.nanoTime();
                        totalTempsMaximum += (t8 - t7);
                        totalTailleMaximum += r4.length;
                    }

                    // --- calcul des moyennes ---
                    double tempsVerifMoyen = totalTempsVerif / (nbEssais * 1e6);
                    double tauxVerifMoyen = totalTauxVerif / nbEssais;

                    double tempsMaximaleMoyen = totalTempsMaximale / (nbEssais * 1e6);
                    double tempsCompromisMoyen = totalTempsCompromis / (nbEssais * 1e6);
                    double tempsMaximumMoyen = totalTempsMaximum / (nbEssais * 1e6);

                    double tailleMaximaleMoyenne = totalTailleMaximale / nbEssais;
                    double tailleCompromisMoyenne = totalTailleCompromis / nbEssais;
                    double tailleMaximumMoyenne = totalTailleMaximum / nbEssais;

                    // --- écriture CSV ---
                    fw.write(String.format(Locale.US,
                            "%d,%.2f,%.3f,%.2f,%.3f,%.2f,%.3f,%.2f,%.3f,%.2f\n",
                            n, p,
                            tempsVerifMoyen, tauxVerifMoyen,
                            tempsMaximaleMoyen, tailleMaximaleMoyenne,
                            tempsCompromisMoyen, tailleCompromisMoyenne,
                            tempsMaximumMoyen, tailleMaximumMoyenne));
                }
            }
        }

        System.out.println("✅ Fichier CSV généré : resultats_presque_clique.csv");
    }
}
