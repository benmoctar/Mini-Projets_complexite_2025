package fr.amu.m1info;

import java.util.*;

public class Graphe {
        public final int nbSommets;
        public final boolean[][] aretes;
        public final int[] sommetsPresqueClique; // sous-ensemble choisi pour la presque-clique

        public Graphe(int nbSommets, boolean[][] aretes, int[] sommetsPresqueClique) {
            this.nbSommets = nbSommets;
            this.aretes = aretes;
            this.sommetsPresqueClique = sommetsPresqueClique;
        }

        public boolean aArete(int u, int v) {
            return aretes[u][v];
        }

        public void afficherMatriceAdjacence() {
            for (int i = 0; i < nbSommets; i++) {
                for (int j = 0; j < nbSommets; j++) {
                    System.out.print(aretes[i][j] ? "1 " : "0 ");
                }
                System.out.println();
            }
        }
    public Set<genererFichierDimacs.Arete> getEnsembleAretes() {
        Set<genererFichierDimacs.Arete> ensembleAretes = new HashSet<>();
        for (int u = 0; u < nbSommets; u++) {
            for (int v = u + 1; v < nbSommets; v++) {
                if (aretes[u][v]) {
                    ensembleAretes.add(new genererFichierDimacs.Arete(u, v));
                }
            }
        }
        return ensembleAretes;
    }



    public static Graphe genererGrapheAleatoire(int nbSommets, double probaArete, Random hasard) {
        boolean[][] aretes = new boolean[nbSommets][nbSommets];

        for (int u = 0; u < nbSommets; u++) {
            for (int v = u + 1; v < nbSommets; v++) {
                if (hasard.nextDouble() < probaArete) {
                    aretes[u][v] = true;
                    aretes[v][u] = true;
                }
            }
        }

        return new Graphe(nbSommets, aretes, null);
    }

    public static Graphe genererGrapheAvecPresqueClique(int nbSommets, double probaArete, int k, Random hasard) {
        Graphe graphe = genererGrapheAleatoire(nbSommets, probaArete, hasard);

        if (k <= 1) {
            return new Graphe(nbSommets, graphe.aretes, new int[0]);
        }

        // Sélection aléatoire de k sommets
        List<Integer> tousLesSommets = new ArrayList<>();
        for (int i = 0; i < nbSommets; i++) {
            tousLesSommets.add(i);
        }
        Collections.shuffle(tousLesSommets, hasard);

        int[] choisis = tousLesSommets.subList(0, k).stream().mapToInt(Integer::intValue).toArray();

        // Vérifie combien d’arêtes existent déjà entre ces sommets
        List<int[]> aretesManquantes = new ArrayList<>();
        int nbAretesExistantes = 0;
        int nbAretesPossibles = k * (k - 1) / 2;

        for (int i = 0; i < k; i++) {
            for (int j = i + 1; j < k; j++) {
                int u = choisis[i];
                int v = choisis[j];
                if (graphe.aretes[u][v]) {
                    nbAretesExistantes++;
                } else {
                    aretesManquantes.add(new int[]{u, v});
                }
            }
        }

        int nbManquantes = nbAretesPossibles - nbAretesExistantes;

        // On ajoute des arêtes jusqu’à ce qu’il n’en manque qu’au plus une
        int nbAAjouter = nbManquantes - 1;
        Collections.shuffle(aretesManquantes, hasard);

        for (int i = 0; i < nbAAjouter && i < aretesManquantes.size(); i++) {
            int u = aretesManquantes.get(i)[0];
            int v = aretesManquantes.get(i)[1];
            graphe.aretes[u][v] = true;
            graphe.aretes[v][u] = true;
        }
        return new Graphe(nbSommets, graphe.aretes, choisis);
    }
/*

    List<int[]> aretesdejaPresentes = new ArrayList<>();
    int nbAretesExistantes = k * (k - 1) / 2;
    int nbAretesPossibles = k * (k - 1) / 2;

        for (int i = 0; i < k; i++) {
        for (int j = i + 1; j < k; j++) {
            int u = choisis[i];
            int v = choisis[j];
            aretesdejaPresentes.add(new int[]{u, v});

        }
    }

    int nbArestesCherches = nbAretesExistantes-1 ;

    // On ajoute des arêtes jusqu’à ce qu’il n’en manque qu’au plus une
    int nbAEnlever = nbManquantes - 1;
        Collections.shuffle(aretesManquantes, hasard);

        for (int i = 0; i < nbAAjouter && i < aretesManquantes.size(); i++) {
        int u = aretesManquantes.get(i)[0];
        int v = aretesManquantes.get(i)[1];
        graphe.aretes[u][v] = true;
        graphe.aretes[v][u] = true;
    }
        return new Graphe(nbSommets, graphe.aretes, choisis);
}






    */
    public static boolean estPresqueClique(Graphe graphe, int[] sommets) {
        int k = sommets.length;
        if (k <= 1) return true;
        int nbAretesExistantes = 0;
        int nbAretesPossibles = k * (k - 1) / 2;
        for (int i = 0; i < k; i++) {
            for (int j = i + 1; j < k; j++) {
                if (graphe.aretes[sommets[i]][sommets[j]]) {
                    nbAretesExistantes++;
                }
            }
        }
        return nbAretesExistantes >= nbAretesPossibles - 1;
    }
}
