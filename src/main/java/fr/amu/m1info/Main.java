package fr.amu.m1info;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String [] args) {
        Random hasard = new Random();
        int nbSommets = 10;
        double probaArete = 0.8;
        int taillePresqueClique = 6;
        int [] tabDeSommets = new int[]{1, 0, 8, 4, 9};

        System.out.println("=== Graphe G(n,p) ===");
        Graphe grapheAleatoire = Graphe.genererGrapheAleatoire(nbSommets, probaArete, hasard);
        //grapheAleatoire.afficherMatriceAdjacence();

        System.out.println("\n=== Graphe G(n,p) avec presque-clique de taille " + taillePresqueClique + " ===");
        Graphe grapheAvecPresqueClique = Graphe.genererGrapheAvecPresqueClique(nbSommets, probaArete, taillePresqueClique, hasard);
        //grapheAvecPresqueClique.afficherMatriceAdjacence();

        /*System.out.print("Sommets de la presque-clique : ");
        for (int sommet : grapheAvecPresqueClique.sommetsPresqueClique) {
            System.out.print(sommet + " ");
        }
        System.out.println();

        System.out.println("Vérification : " + VerificationPresqueClique.estPresqueClique(grapheAvecPresqueClique, grapheAvecPresqueClique.sommetsPresqueClique));
        System.out.println("Trouver une presque-clique maximale : " + Arrays.toString(PresqueCliqueMaximale.trouverPresqueCliqueMaximale(grapheAleatoire, new Random(6))));
*/
        // Etude expérimentale avec le 1er générateur de graphe
        long debutPC = System.nanoTime();
        VerificationPresqueClique.estPresqueClique(grapheAleatoire, tabDeSommets);
        long finPC = System.nanoTime();
        long dureePC = (finPC - debutPC)/1_000_000;
        System.out.println("Temps d'exécution de l'algorithme de vérification d'une presque-clique : " + dureePC + "ms");

        long debutMal = System.nanoTime();
        PresqueCliqueMaximale.trouverPresqueCliqueMaximale(grapheAleatoire, hasard);
        long finMal = System.nanoTime();
        long dureeMal = (finMal - debutMal)/1_000_000;
        System.out.println("Temps d'exécution de l'algorithme de recherche d'une presque-clique maximale : " + dureeMal + "ms");

        long debutMum = System.nanoTime();
        PresqueCliqueMaximum.trouverPresqueCliqueMaximum(grapheAvecPresqueClique);
        long finMum = System.nanoTime();
        long dureeMum = (finMum - debutMum)/1_000_000;
        System.out.println("Temps d'exécution de l'algorithme de recherche d'une presque-clique maximum : " + dureeMum + "ms");

        long debutComp = System.nanoTime();
        PresqueCliqueCompromis.trouverPresqueCliqueCompromis(grapheAvecPresqueClique, 9, hasard);
        long finComp = System.nanoTime();
        long dureeComp = (finComp - debutComp)/1_000_000;
        System.out.println("Temps d'exécution de l'algorithme compromis : " + dureeComp + "ms \n");

        // Etude expérimentale avec le 2e générateur de graphe
        System.out.println("2e générateur du graphe : \n");
        long debutPC2 = System.nanoTime();
        VerificationPresqueClique.estPresqueClique(grapheAvecPresqueClique, tabDeSommets);
        long finPC2 = System.nanoTime();
        long dureePC2 = (finPC2 - debutPC2)/1_000_000;
        System.out.println("Temps d'exécution de l'algorithme de vérification d'une presque-clique : " + dureePC2 + "ms");

        long debutMal2 = System.nanoTime();
        PresqueCliqueMaximale.trouverPresqueCliqueMaximale(grapheAvecPresqueClique, hasard);
        long finMal2 = System.nanoTime();
        long dureeMal2 = (finMal2 - debutMal2)/1_000_000;
        System.out.println("Temps d'exécution de l'algorithme de recherche d'une presque-clique maximale : " + dureeMal2 + "ms");

        long debutMum2 = System.nanoTime();
        PresqueCliqueMaximum.trouverPresqueCliqueMaximum(grapheAvecPresqueClique);
        long finMum2 = System.nanoTime();
        long dureeMum2 = (finMum2 - debutMum2)/1_000_000;
        System.out.println("Temps d'exécution de l'algorithme de recherche d'une presque-clique maximum : " + dureeMum2 + "ms");

        long debutComp2 = System.nanoTime();
        PresqueCliqueCompromis.trouverPresqueCliqueCompromis(grapheAvecPresqueClique, 9, hasard);
        long finComp2 = System.nanoTime();
        long dureeComp2 = (finComp2 - debutComp2)/1_000_000;
        System.out.println("Temps d'exécution de l'algorithme compromis : " + dureeComp2 + "ms");

    }
}