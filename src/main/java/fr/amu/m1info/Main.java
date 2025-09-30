package fr.amu.m1info;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String [] args) {
        Random hasard = new Random(42);
        int nbSommets = 10;
        double probaArete = 0.;
        int tailleClique = 5;

        System.out.println("=== Graphe G(n,p) ===");
        Graphe grapheAleatoire = Graphe.genererGrapheAleatoire(nbSommets, probaArete, hasard);
        grapheAleatoire.afficherMatriceAdjacence();

        System.out.println("\n=== Graphe G(n,p) avec presque-clique de taille " + tailleClique + " ===");
        Graphe grapheAvecClique = Graphe.genererGrapheAvecPresqueClique(nbSommets, probaArete, tailleClique, hasard);
        grapheAvecClique.afficherMatriceAdjacence();

        System.out.print("Sommets de la presque-clique : ");
        for (int sommet : grapheAvecClique.sommetsPresqueClique) {
            System.out.print(sommet + " ");
        }
        System.out.println();

        System.out.println("Vérification : " + VerificationPresqueClique.estPresqueClique(grapheAvecClique, grapheAvecClique.sommetsPresqueClique));
        System.out.println("Trouver une presque-clique maximale : " + Arrays.toString(PresqueCliqueMaximale.trouverPresqueCliqueMaximale(grapheAleatoire, new Random(6))));
    }
}