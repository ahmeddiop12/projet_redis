import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        BaseDeDonneesAlpha bd = new BaseDeDonneesAlpha();
        Scanner scanner = new Scanner(System.in);

        System.out.println("=== Bienvenue dans alpha-Redis ===");
        System.out.println("Commandes disponibles : SET, GET, DEL, LPUSH, RPUSH, LPOP, RPOP");
        System.out.println("Tapez HELP pour voir l'explication de chaque commande.");
        System.out.println("Tapez EXIT pour quitter.");

        while (true) {
            System.out.print("> ");
            if (!scanner.hasNextLine())
                break;
            String ligne = scanner.nextLine().trim();
            if (ligne.isEmpty())
                continue;

            String[] parties = ligne.split("\\s+");
            String commande = parties[0].toUpperCase();

            if (commande.equals("EXIT")) {
                System.out.println("Au revoir !");
                break;
            }

            if (commande.equals("HELP")) {
                afficherAide();
                continue;
            }

            if (parties.length < 2) {
                System.out.println("(Erreur de syntaxe : Tapez HELP pour voir comment utiliser les commandes)");
                continue;
            }

            String cle = parties[1];

            switch (commande) {
                case "SET":
                    if (parties.length >= 3) {
                        String valeur = construireValeur(parties, 2);
                        bd.definir(cle, valeur);
                        System.out.println("-> OK");
                        System.out.println("   [Info] La clé '" + cle
                                + "' a été insérée/mise à jour dans le tableau via hachage O(1).");
                    } else {
                        System.out.println("(Erreur : il manque la valeur. Usage: SET clé valeur)");
                    }
                    break;
                case "GET":
                    String res = bd.recuperer(cle);
                    System.out.println("-> " + res);
                    System.out.println("   [Info] Recherche de la clé '" + cle
                            + "' terminée (Accès direct à la case du tableau).");
                    break;
                case "DEL":
                    boolean supprime = bd.supprimer(cle);
                    System.out.println(supprime ? "-> (integer) 1" : "-> (integer) 0");
                    if (supprime) {
                        System.out.println("   [Info] Le maillon contenant '" + cle
                                + "' a été retiré de la liste chaînée (gestion des collisions).");
                    }
                    break;
                case "LPUSH":
                    if (parties.length >= 3) {
                        String valeur = construireValeur(parties, 2);
                        bd.insererListeGauche(cle, valeur);
                        System.out.println("-> OK");
                        System.out.println("   [Info] L'élément '" + valeur
                                + "' a été inséré en TÊTE de la liste doublement chaînée '" + cle + "'.");
                    } else {
                        System.out.println("(Erreur : il manque la valeur. Usage: LPUSH clé valeur)");
                    }
                    break;
                case "RPUSH":
                    if (parties.length >= 3) {
                        String valeur = construireValeur(parties, 2);
                        bd.insererListeDroite(cle, valeur);
                        System.out.println("-> OK");
                        System.out.println("   [Info] L'élément '" + valeur
                                + "' a été inséré en QUEUE de la liste doublement chaînée '" + cle + "'.");
                    } else {
                        System.out.println("(Erreur : il manque la valeur. Usage: RPUSH clé valeur)");
                    }
                    break;
                case "LPOP":
                    String popG = bd.extraireListeGauche(cle);
                    System.out.println("-> " + popG);
                    if (!popG.equals("(nil)") && !popG.contains("Erreur")) {
                        System.out.println(
                                "   [Info] Le 1er élément (TÊTE) a été extrait et supprimé de la liste avec une complexité O(1).");
                    }
                    break;
                case "RPOP":
                    String popD = bd.extraireListeDroite(cle);
                    System.out.println("-> " + popD);
                    if (!popD.equals("(nil)") && !popD.contains("Erreur")) {
                        System.out.println(
                                "   [Info] Le dernier élément (QUEUE) a été extrait et supprimé de la liste avec une complexité O(1).");
                    }
                    break;
                default:
                    System.out.println("(Erreur : Commande inconnue '" + commande + "'. Tapez HELP pour l'aide.)");
            }
        }
        scanner.close();
    }

    private static void afficherAide() {
        System.out.println("\n--- AIDE EXPLICATIVE ---");
        System.out.println("Voici comment utiliser le moteur NoSQL Alpha-Redis (Complexité attendue : O(1)) :");
        System.out.println(
                "  SET key value   : Calcule le hash, stocke ou met à jour la chaîne 'value' pour la clé 'key'.");
        System.out.println("  GET key         : Calcule le hash et retourne la valeur chaîne associée à 'key'.");
        System.out.println(
                "  DEL key         : Calcule le hash et supprime le maillon correspondant de la liste des collisions.");
        System.out.println("");
        System.out.println("Opérations sur les listes doublement chaînées :");
        System.out.println("  LPUSH key val   : Insère 'val' tout à gauche (en tête) de la liste 'key'.");
        System.out.println("  RPUSH key val   : Insère 'val' tout à droite (en queue) de la liste 'key'.");
        System.out.println("  LPOP key        : Extrait et affiche l'élément tout à gauche (en tête) de la liste.");
        System.out.println("  RPOP key        : Extrait et affiche l'élément tout à droite (en queue) de la liste.");

    }

    private static String construireValeur(String[] parties, int indexDepart) {
        StringBuilder sb = new StringBuilder();
        for (int i = indexDepart; i < parties.length; i++) {
            sb.append(parties[i]);
            if (i < parties.length - 1) {
                sb.append(" ");
            }
        }
        return sb.toString();
    }
}
