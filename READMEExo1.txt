
                    TP 02 - EXERCICE 1 : TRI DEUX-TIERS
                          Rapport et Documentation


Fichiers fournis :
- TriDeuxTiers.java : Implémentation complète de l'algorithme
- README.txt : Ce fichier (rapport et documentation)

Structure du code :
- triDeuxTiers(int[] arr, int debut, int fin) : Méthode récursive principale
- trier(int[] arr) : Interface publique pour trier un tableau
- echanger(int[] arr, int i, int j) : Utilitaire pour échanger deux éléments
- estTrie(int[] arr) : Vérification qu'un tableau est trié
- testsValidation() : Tests sur différents cas
- testsExperimentaux() : Mesures de performance



Le programme effectue automatiquement :
1. Des tests de validation sur divers cas
2. Des tests expérimentaux avec mesure du temps d'exécution
3. Génération de données pour tracer des graphiques


4. QUESTION 2 ⋆ : PREUVE DE CORRECTION


THÉORÈME : L'algorithme du tri deux-tiers trie correctement tout tableau.

PREUVE (par récurrence forte sur la taille n du tableau) :

--- Cas de base (n ≤ 2) ---
Pour n = 0 ou n = 1 : le tableau est déjà trié (rien à faire).
Pour n = 2 : on compare les deux éléments et on les échange si nécessaire.
✓ Correct.

--- Hypothèse de récurrence ---
Supposons que l'algorithme trie correctement tout tableau de taille < n.

--- Étape de récurrence (pour un tableau de taille n ≥ 3) ---

Soit T un tableau de taille n, divisé conceptuellement en trois tiers :
- Premier tiers : T[0 ... n/3-1]
- Deuxième tiers : T[n/3 ... 2n/3-1]
- Troisième tiers : T[2n/3 ... n-1]

Les trois étapes de l'algorithme :

Étape (a) : Trier les premiers 2/3 (tiers 1 et 2)
    Après cette étape, par hypothèse de récurrence :
    ➜ Les éléments dans T[0...2n/3-1] sont triés
    ➜ Le maximum de cette zone est en position 2n/3-1

Étape (b) : Trier les derniers 2/3 (tiers 2 et 3)
    Après cette étape :
    ➜ Les éléments dans T[n/3...n-1] sont triés
    ➜ Les éléments les plus grands du tableau se trouvent maintenant dans
      le troisième tiers

    OBSERVATION CLÉ : Après (a) et (b), le maximum global du tableau est
    nécessairement dans le troisième tiers (T[2n/3...n-1]).

    Pourquoi ?
    - Après (a), le max des 2 premiers tiers est en position ≥ n/3
    - Après (b), ce max est comparé avec le 3ème tiers et migre vers la droite

Étape (c) : Trier à nouveau les premiers 2/3 (tiers 1 et 2)
    À ce stade :
    ➜ Tous les éléments dans T[2n/3...n-1] sont à leur place finale
      (ce sont les n/3 plus grands éléments)
    ➜ Il reste à trier T[0...2n/3-1], ce qui est fait par cet appel

    Après cette étape :
    ➜ T[0...2n/3-1] est trié
    ➜ T[2n/3...n-1] était déjà trié et contient les plus grands éléments
    ➜ Tous les éléments de T[0...2n/3-1] sont ≤ tous les éléments
      de T[2n/3...n-1]

CONCLUSION : Le tableau complet T[0...n-1] est trié. ✓

I


5. QUESTION 3 ⋆ : ANALYSE DE COMPLEXITÉ


5.1. Relation de récurrence
-----------------------------

Soit T(n) le nombre d'opérations pour trier un tableau de taille n.

Pour n > 2 :
- On effectue 3 appels récursifs sur des sous-tableaux de taille 2n/3
- Le travail hors récursion est en O(1) (calcul d'indices)

Donc :
    T(n) = 3·T(2n/3) + O(1)

Avec la condition de base : T(n) = O(1) pour n ≤ 2

5.2. Application du Master Théorème
------------------------------------

Le Master Théorème s'applique aux récurrences de la forme :
    T(n) = a·T(n/b) + f(n)

Dans notre cas :
- a = 3 (nombre d'appels récursifs)
- b = 3/2 (facteur de réduction : n/(2n/3) = 3/2)
- f(n) = O(1)

Calcul de n^(log_b(a)) :
    log_b(a) = log_(3/2)(3)

    En utilisant le changement de base :
    log_(3/2)(3) = ln(3) / ln(3/2) = ln(3) / ln(1.5)
                 ≈ 1.0986 / 0.4055
                 ≈ 2.709

Donc : n^(log_b(a)) = n^2.709

Comparaison avec f(n) = O(1) = O(n^0) :
    n^0 << n^2.709

Nous sommes dans le CAS 1 du Master Théorème :
    Si f(n) = O(n^c) avec c < log_b(a), alors T(n) = Θ(n^(log_b(a)))

CONCLUSION :
    T(n) = Θ(n^(log_(3/2)(3))) = Θ(n^2.709)

5.3. Interprétation
-------------------

La complexité est super-quadratique mais sous-cubique :
    n² < n^2.709 < n³

Ceci est significativement MOINS efficace que les algorithmes de tri optimaux
comme MergeSort ou QuickSort qui sont en O(n log n).

Comparaison pour n = 1000 :
- MergeSort : ≈ 1000 × 10 = 10,000 opérations
- Tri deux-tiers : ≈ 1000^2.709 ≈ 5,120,000 opérations

Le tri deux-tiers est un algorithme d'intérêt théorique mais pas pratique.


6. QUESTION 4 : TESTS EXPÉRIMENTAUX ET GRAPHIQUE


6.1. Méthodologie


Tests effectués :
- Tableaux remplis avec des valeurs aléatoires (0 à 9999)
- Tailles variées : 10, 20, 50, 100, 200, 500, 1000, 2000
- Mesure du temps d'exécution en millisecondes
- Vérification systématique que le résultat est trié

6.2. Résultats attendus
-----------------------

Format de sortie :
    Taille  Temps(ms)  Comparaisons  Trié?
    ------  ---------  ------------  -----
    10      0.XXX      XXX           Oui
    20      0.XXX      XXX           Oui
    ...

Les temps suivent approximativement la relation : T(n) ∝ n^2.709


6.4. Observations
-----------------

Observations attendues :
1. Le temps croît de manière super-quadratique
2. Pour de petites tailles (n < 50), l'overhead de la récursion domine
3. Pour de grandes tailles, la tendance n^2.709 devient claire
4. L'algorithme reste correct pour toutes les tailles testées

Limites pratiques :
- Pour n > 5000, le temps devient prohibitif
- Risque de débordement de pile pour de très grandes tailles
  (profondeur de récursion ≈ log_(3/2)(n))




7. CONCLUSION

Le tri deux-tiers est un algorithme élégant qui illustre :

✓ AVANTAGES :
  - Simple à implémenter (quelques lignes de code)
  - Correction non triviale (preuve instructive)
  - Bon exemple pour le Master Théorème

✗ INCONVÉNIENTS :
  - Complexité sous-optimale : O(n^2.709) vs O(n log n)
  - Nombreux appels récursifs (overhead)
  - Aucun intérêt pratique

Cet algorithme démontre qu'un algorithme "diviser-pour-régner" n'est pas
automatiquement efficace. La clé est le nombre d'appels récursifs (a) et
le facteur de division (b). Pour être optimal en tri, il faut a ≤ b.

Ici : a = 3, b = 3/2, donc a > b → complexité super-quadratique.
Comparaison avec MergeSort : a = 2, b = 2, donc a = b → O(n log n).




8. RÉFÉRENCES


- Introduction to Algorithms (CLRS), 3rd Edition
  Chapitre 4 : Divide-and-Conquer, Master Theorem

- The Art of Computer Programming, Volume 3 (Knuth)
  Section 5.2.2 : Sorting by Exchanging

- Master Theorem :
  https://en.wikipedia.org/wiki/Master_theorem_(analysis_of_algorithms)

