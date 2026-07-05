public class ValeurDonnee {
    public String valeurChaine;
    public ListeDouble valeurListe;
    public boolean estUneListe;

    // Constructeur pour une chaîne de caractères
    public ValeurDonnee(String valeurChaine) {
        this.valeurChaine = valeurChaine;
        this.valeurListe = null;
        this.estUneListe = false;
    }

    // Constructeur pour une liste
    public ValeurDonnee(ListeDouble valeurListe) {
        this.valeurChaine = null;
        this.valeurListe = valeurListe;
        this.estUneListe = true;
    }
}
