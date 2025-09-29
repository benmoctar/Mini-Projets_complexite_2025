package fr.amu.m1info;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.random.RandomGenerator;

import static fr.amu.m1info.RandomGenerators.*;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String [] args) {
        Random hasard = new Random(42);
        int nbSommets = 5;
        double probaArete = 0.3;
        int tailleClique = 3;

        System.out.println("=== Graphe G(n,p) ===");
        RandomGenerators.Graphe grapheAleatoire = genererGrapheAleatoire(nbSommets, probaArete, hasard);
        grapheAleatoire.afficherMatriceAdjacence();

        System.out.println("\n=== Graphe G(n,p) avec presque-clique de taille " + tailleClique + " ===");
        RandomGenerators.Graphe grapheAvecClique = genererGrapheAvecPresqueClique(nbSommets, probaArete, tailleClique, hasard);
        grapheAvecClique.afficherMatriceAdjacence();

        System.out.print("Sommets de la presque-clique : ");
        for (int sommet : grapheAvecClique.sommetsPresqueClique) {
            System.out.print(sommet + " ");
        }
        System.out.println();

        System.out.println("Vérification : " + estPresqueClique(grapheAvecClique, grapheAvecClique.sommetsPresqueClique));
    }
}