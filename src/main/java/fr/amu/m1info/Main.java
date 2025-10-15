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


    }
}