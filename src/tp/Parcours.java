package tp;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.LinkedList;

/** Calcul du coût minimal avec Bellman-Ford, y compris pour les poids négatifs.
 * @author Cybor Kalema Daniel Jonathan
 */
final class Parcours {
    // Les quatre derniers sommets après Z sont AA, AB, AC et AD.
    static String nom(int i) {
        return (i >= 26 ? "A" : "") + (char)('A' + i % 26);
    }

    static String nombre(BigDecimal valeur) {
        return valeur.stripTrailingZeros().toPlainString().replace('.', ',');
    }

    static String calculer(BigDecimal[][] poids, int source, int cible) {
        int n = poids.length;
        BigDecimal[] distance = new BigDecimal[n];
        int[] precedent = new int[n];
        Arrays.fill(precedent, -1);
        distance[source] = BigDecimal.ZERO;

        // Un chemin simple traverse au maximum n-1 arcs. Chaque passage améliore les coûts connus.
        for (int tour=1; tour<n; tour++) {
            boolean changement = false;
            for (int i=0; i<n; i++) {
                if (distance[i] == null) continue;
                for (int j=0; j<n; j++) {
                    if (poids[i][j] == null) continue;
                    BigDecimal essai = distance[i].add(poids[i][j]);
                    if (distance[j] == null || essai.compareTo(distance[j]) < 0) {
                        distance[j] = essai;
                        precedent[j] = i;
                        changement = true;
                    }
                }
            }
            if (!changement) break;
        }
        if (distance[cible] == null) return "Aucun chemin de " + nom(source) + " vers " + nom(cible) + ".";

        // Un cycle négatif ne gêne le résultat que si l'on peut ensuite rejoindre la cible.
        boolean[] instable = new boolean[n];
        for (int tour=0; tour<n; tour++) {
            for (int i=0; i<n; i++) {
                if (distance[i] == null) continue;
                for (int j=0; j<n; j++) {
                    if (poids[i][j] != null && (instable[i] ||
                            distance[i].add(poids[i][j]).compareTo(distance[j]) < 0))
                        instable[j] = true;
                }
            }
        }
        if (instable[cible]) return "Aucun coût minimal. Un cycle négatif permet de réduire le coût indéfiniment.";

        // Remonter les prédécesseurs puis détailler chaque addition dans le sens du parcours.
        LinkedList<Integer> chemin = new LinkedList<>();
        for (int v=cible; v!=-1; v=precedent[v]) chemin.addFirst(v);
        StringBuilder route = new StringBuilder(nom(source));
        StringBuilder etapes = new StringBuilder();
        BigDecimal cumul = BigDecimal.ZERO;
        int avant = source;
        chemin.removeFirst();
        for (int v : chemin) {
            BigDecimal valeur = poids[avant][v];
            route.append(" → ").append(nom(v));
            etapes.append(nom(avant)).append(" → ").append(nom(v)).append("     ")
                    .append(nombre(cumul)).append(valeur.signum()<0 ? " − " : " + ")
                    .append(nombre(valeur.abs()));
            cumul = cumul.add(valeur);
            etapes.append(" = ").append(nombre(cumul)).append('\n');
            avant = v;
        }
        return route + "\nCoût total = " + nombre(cumul) + "\n\n" + etapes;
    }
}