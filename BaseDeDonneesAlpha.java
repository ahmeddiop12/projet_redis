public class BaseDeDonneesAlpha {
    private NoeudHachage[] tableau;
    private int capacite;
    private int taille;

    public BaseDeDonneesAlpha() {
        this.capacite = 1024; // Taille initiale du tableau dynamique
        this.tableau = new NoeudHachage[capacite];
        this.taille = 0;
    }

    // Fonction de hachage DJB2
    private int calculerIndexHachage(String cle) {
        long hachage = 5381;
        for (int i = 0; i < cle.length(); i++) {
            hachage = ((hachage << 5) + hachage) + cle.charAt(i);
        }
        return (int) (Math.abs(hachage) % capacite);
    }

    private void redimensionnerSiBesoin() {
        if (taille >= capacite * 0.75) {
            int ancienneCapacite = capacite;
            NoeudHachage[] ancienTableau = tableau;

            capacite = capacite * 2;
            tableau = new NoeudHachage[capacite];
            taille = 0;

            for (int i = 0; i < ancienneCapacite; i++) {
                NoeudHachage courant = ancienTableau[i];
                while (courant != null) {
                    definirElement(courant.cle, courant.valeur);
                    courant = courant.suivant;
                }
            }
        }
    }

    private void definirElement(String cle, ValeurDonnee valeur) {
        int index = calculerIndexHachage(cle);
        NoeudHachage courant = tableau[index];

        while (courant != null) {
            if (courant.cle.equals(cle)) {
                courant.valeur = valeur;
                return;
            }
            courant = courant.suivant;
        }

        redimensionnerSiBesoin();
        index = calculerIndexHachage(cle);
        
        NoeudHachage nouveauNoeud = new NoeudHachage(cle, valeur);
        nouveauNoeud.suivant = tableau[index];
        tableau[index] = nouveauNoeud;
        taille++;
    }

    public void definir(String cle, String valeur) {
        definirElement(cle, new ValeurDonnee(valeur));
    }

    public String recuperer(String cle) {
        int index = calculerIndexHachage(cle);
        NoeudHachage courant = tableau[index];

        while (courant != null) {
            if (courant.cle.equals(cle)) {
                if (courant.valeur.estUneListe) {
                    return "(Erreur : Cette clé contient une liste)";
                }
                return courant.valeur.valeurChaine;
            }
            courant = courant.suivant;
        }
        return "(nil)";
    }

    public boolean supprimer(String cle) {
        int index = calculerIndexHachage(cle);
        NoeudHachage courant = tableau[index];
        NoeudHachage precedent = null;

        while (courant != null) {
            if (courant.cle.equals(cle)) {
                if (precedent == null) {
                    tableau[index] = courant.suivant;
                } else {
                    precedent.suivant = courant.suivant;
                }
                taille--;
                return true;
            }
            precedent = courant;
            courant = courant.suivant;
        }
        return false;
    }

    private ListeDouble recupererOuCreerListe(String cle) {
        int index = calculerIndexHachage(cle);
        NoeudHachage courant = tableau[index];

        while (courant != null) {
            if (courant.cle.equals(cle)) {
                if (!courant.valeur.estUneListe) {
                    return null;
                }
                return courant.valeur.valeurListe;
            }
            courant = courant.suivant;
        }

        ListeDouble nouvelleListe = new ListeDouble();
        definirElement(cle, new ValeurDonnee(nouvelleListe));
        return nouvelleListe;
    }

    public void insererListeGauche(String cle, String valeur) {
        ListeDouble liste = recupererOuCreerListe(cle);
        if (liste != null) {
            liste.insererEnTete(valeur);
        } else {
            System.out.println("(Erreur : Cette clé contient déjà une chaîne)");
        }
    }

    public void insererListeDroite(String cle, String valeur) {
        ListeDouble liste = recupererOuCreerListe(cle);
        if (liste != null) {
            liste.insererEnQueue(valeur);
        } else {
            System.out.println("(Erreur : Cette clé contient déjà une chaîne)");
        }
    }

    public String extraireListeGauche(String cle) {
        int index = calculerIndexHachage(cle);
        NoeudHachage courant = tableau[index];

        while (courant != null) {
            if (courant.cle.equals(cle)) {
                if (!courant.valeur.estUneListe) {
                    return "(Erreur : Ce n'est pas une liste)";
                }
                String extrait = courant.valeur.valeurListe.extraireEnTete();
                return extrait != null ? extrait : "(nil)";
            }
            courant = courant.suivant;
        }
        return "(nil)";
    }

    public String extraireListeDroite(String cle) {
        int index = calculerIndexHachage(cle);
        NoeudHachage courant = tableau[index];

        while (courant != null) {
            if (courant.cle.equals(cle)) {
                if (!courant.valeur.estUneListe) {
                    return "(Erreur : Ce n'est pas une liste)";
                }
                String extrait = courant.valeur.valeurListe.extraireEnQueue();
                return extrait != null ? extrait : "(nil)";
            }
            courant = courant.suivant;
        }
        return "(nil)";
    }
}
