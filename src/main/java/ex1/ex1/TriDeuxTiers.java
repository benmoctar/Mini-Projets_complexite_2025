package ex1;

import java.util.Arrays;
import java.util.Random;

public class TriDeuxTiers {

    private static long comparaisons = 0;


    public static void triDeuxTiers(int[] arr, int debut, int fin) {
        int taille = fin - debut;


        if (taille <= 1) {
            return;
        }


        if (taille == 2) {
            comparaisons++;
            if (arr[debut] > arr[debut + 1]) {
                echanger(arr, debut, debut + 1);
            }
            return;
        }

        // Calcul des deux tiers (arrondi vers le haut pour être sûr)
        int deuxTiers = debut + (int)Math.ceil(2.0 * taille / 3.0);
        int unTiers = debut + (int)Math.ceil(taille / 3.0);

        // (a) Trier les premiers 2/3
        triDeuxTiers(arr, debut, deuxTiers);

        // (b) Trier les derniers 2/3
        triDeuxTiers(arr, unTiers, fin);

        // (c) Trier les premiers 2/3 à nouveau
        triDeuxTiers(arr, debut, deuxTiers);
    }

    public static void trier(int[] arr) {
        comparaisons = 0;
        triDeuxTiers(arr, 0, arr.length);
    }

    private static void echanger(int[] arr, int i, int j) {
        int temp = arr[i];
        arr[i] = arr[j];
        arr[j] = temp;
    }

    public static boolean estTrie(int[] arr) {
        for (int i = 0; i < arr.length - 1; i++) {
            if (arr[i] > arr[i + 1]) {
                return false;
            }
        }
        return true;
    }


    public static int[] genererTableauAleatoire(int taille, int max) {
        Random rand = new Random();
        int[] arr = new int[taille];
        for (int i = 0; i < taille; i++) {
            arr[i] = rand.nextInt(max);
        }
        return arr;
    }


    public static long mesurerTemps(int[] arr) {
        long debut = System.nanoTime();
        trier(arr);
        long fin = System.nanoTime();
        return fin - debut;
    }

    /**
     * Tests expérimentaux
     */
    public static void testsExperimentaux() {
        System.out.println("=== Tests Expérimentaux du Tri Deux-Tiers ===\n");
        System.out.println("Taille\tTemps(ms)\tComparaisons\tTrié?");
        System.out.println("------\t---------\t------------\t-----");

        int[] tailles = {10, 20, 50, 100, 200, 500, 1000, 2000};

        for (int taille : tailles) {
            int[] arr = genererTableauAleatoire(taille, 10000);
            long temps = mesurerTemps(arr);
            boolean trie = estTrie(arr);

            System.out.printf("%d\t%.3f\t\t%d\t\t%s%n",
                    taille, temps / 1_000_000.0, comparaisons, trie ? "Oui" : "Non");
        }

        // Données pour graphique
        System.out.println("\n=== Données pour graphique (format CSV) ===");
        System.out.println("Taille,Temps_ms");

        for (int taille : tailles) {
            int[] arr = genererTableauAleatoire(taille, 10000);
            long temps = mesurerTemps(arr);
            System.out.printf("%d,%.3f%n", taille, temps / 1_000_000.0);
        }
    }

    /**
     * Tests de validation
     */
    public static void testsValidation() {
        System.out.println("\n=== Tests de Validation ===\n");

        // Test 1: Tableau déjà trié
        int[] test1 = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10};
        System.out.println("Test 1 - Tableau trié: " + Arrays.toString(test1));
        trier(test1);
        System.out.println("Résultat: " + Arrays.toString(test1));
        System.out.println("Correctement trié? " + estTrie(test1) + "\n");

        // Test 2: Tableau inversé
        int[] test2 = {10, 9, 8, 7, 6, 5, 4, 3, 2, 1};
        System.out.println("Test 2 - Tableau inversé: " + Arrays.toString(test2));
        trier(test2);
        System.out.println("Résultat: " + Arrays.toString(test2));
        System.out.println("Correctement trié? " + estTrie(test2) + "\n");

        // Test 3: Tableau avec doublons
        int[] test3 = {5, 2, 8, 2, 9, 1, 5, 5, 3};
        System.out.println("Test 3 - Avec doublons: " + Arrays.toString(test3));
        trier(test3);
        System.out.println("Résultat: " + Arrays.toString(test3));
        System.out.println("Correctement trié? " + estTrie(test3) + "\n");

        // Test 4: Petit tableau
        int[] test4 = {3, 1, 2};
        System.out.println("Test 4 - Petit tableau: " + Arrays.toString(test4));
        trier(test4);
        System.out.println("Résultat: " + Arrays.toString(test4));
        System.out.println("Correctement trié? " + estTrie(test4) + "\n");
    }

    public static void main(String[] args) {
        System.out.println("TP 02 - Exercice 1: Tri Deux-Tiers");
        System.out.println("===================================\n");

        testsValidation();
        testsExperimentaux();
    }
}