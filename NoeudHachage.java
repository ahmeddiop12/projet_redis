public class NoeudHachage {
    public String cle;
    public ValeurDonnee valeur;
    public NoeudHachage suivant;

    public NoeudHachage(String cle, ValeurDonnee valeur) {
        this.cle = cle;
        this.valeur = valeur;
        this.suivant = null;
    }
}
