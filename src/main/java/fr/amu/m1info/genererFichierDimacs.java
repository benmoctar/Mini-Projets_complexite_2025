package fr.amu.m1info;

import java.io.FileWriter;
import java.io.IOException;
import java.util.*;

/**
 * Encodeur d'une instance (G, k) du problème de presque-clique en CNF (format DIMACS).
 */
public class genererFichierDimacs {
    static class Arete {
        int u, v;
        Arete(int u, int v) {
            this.u = Math.min(u, v);
            this.v = Math.max(u, v);
        }
        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Arete)) return false;
            Arete a = (Arete) o;
            return u == a.u && v == a.v;
        }
        @Override
        public int hashCode() {
            return Objects.hash(u, v);
        }
        @Override
        public String toString() {
            return "(" + u + "," + v + ")";
        }
    }

    /**
     * Génère un fichier DIMACS CNF pour le problème de presque-clique.
     *
     * @param n           nombre de sommets
     * @param aretes      ensemble d’arêtes (non orientées)
     * @param k           taille recherchée
     * @param nomFichier  nom du fichier de sortie
     */
    public static void genererFichierDIMACS(int n, Set<Arete> aretes, int k, String nomFichier) throws IOException {
        List<String> clauses = new ArrayList<>();
        int varCount = n;
        int nextVar = n + 1;

        // 1️⃣ Identifier les non-arêtes
        Set<Arete> nonAretes = new HashSet<>();
        for (int i = 1; i <= n; i++) {
            for (int j = i + 1; j <= n; j++) {
                Arete a = new Arete(i, j);
                if (!aretes.contains(a)) nonAretes.add(a);
            }
        }

        // Associer une variable à chaque non-arête
        Map<Arete, Integer> varNonArete = new HashMap<>();
        for (Arete a : nonAretes) {
            varNonArete.put(a, nextVar++);
        }

        // 2️⃣ Clauses : si les deux sommets d’une non-arête sont pris, y doit être vrai
        for (Arete a : nonAretes) {
            int xi = a.u;
            int xj = a.v;
            int yij = varNonArete.get(a);
            clauses.add(String.format("-%d -%d %d 0", xi, xj, yij));
        }

        // 3️⃣ Clause : au plus une non-arête tolérée
        List<Integer> yVars = new ArrayList<>(varNonArete.values());
        for (int i = 0; i < yVars.size(); i++) {
            for (int j = i + 1; j < yVars.size(); j++) {
                clauses.add(String.format("-%d -%d 0", yVars.get(i), yVars.get(j)));
            }
        }

        // 4️⃣ Contraintes de cardinalité : exactement k sommets choisis
        // Au moins k (sous-ensembles de taille k)
        int[] sommets = new int[n];
        for (int i = 0; i < n; i++) sommets[i] = i + 1;
        combinaisonsAuMoinsK(sommets, n - k + 1, clauses);
        // Au plus k
        clauses.addAll(interdirePlusDeK(sommets, k));

        // 5️⃣ Écriture du fichier DIMACS
        int nbClauses = clauses.size();
        try (FileWriter fw = new FileWriter(nomFichier)) {
            fw.write("c Encodage presque-clique\n");
            fw.write(String.format("p cnf %d %d\n", nextVar - 1, nbClauses));
            for (String clause : clauses) {
                fw.write(clause + "\n");
            }
        }

        System.out.println("✅ Fichier CNF généré : " + nomFichier);
        System.out.println("Variables : " + (nextVar - 1) + ", Clauses : " + nbClauses);
    }

    // Génère les clauses pour "au moins k" sommets
    private static void combinaisonsAuMoinsK(int[] sommets, int nMoinsKPlus1, List<String> clauses) {
        List<int[]> combs = combinaisons(sommets, nMoinsKPlus1);
        for (int[] c : combs) {
            StringBuilder sb = new StringBuilder();
            for (int i : c) sb.append(i).append(" ");
            sb.append("0");
            clauses.add(sb.toString());
        }
    }

    // Génère les clauses pour "au plus k" sommets choisis
    private static List<String> interdirePlusDeK(int[] sommets, int k) {
        List<String> clauses = new ArrayList<>();
        List<int[]> combs = combinaisons(sommets, k + 1);
        for (int[] c : combs) {
            StringBuilder sb = new StringBuilder();
            for (int i : c) sb.append("-").append(i).append(" ");
            sb.append("0");
            clauses.add(sb.toString());
        }
        return clauses;
    }

    // Générateur de combinaisons simples
    private static List<int[]> combinaisons(int[] elements, int k) {
        List<int[]> resultat = new ArrayList<>();
        combinaisonsRec(elements, k, 0, new int[k], 0, resultat);
        return resultat;
    }

    private static void combinaisonsRec(int[] elements, int k, int start, int[] courant, int index, List<int[]> res) {
        if (index == k) {
            res.add(courant.clone());
            return;
        }
        for (int i = start; i < elements.length; i++) {
            courant[index] = elements[i];
            combinaisonsRec(elements, k, i + 1, courant, index + 1, res);
        }
    }

    // --- Exemple d’utilisation ---
    public static void main(String[] args) throws IOException {
        Graphe grapheAleatoire = Graphe.genererGrapheAleatoire(10, 0.8, new Random());

        genererFichierDIMACS(grapheAleatoire.nbSommets, grapheAleatoire.getEnsembleAretes(), 8, "presqueClique_exemple.cnf");
    }
}
