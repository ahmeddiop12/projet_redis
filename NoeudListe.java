public class NoeudListe {
    public String valeur;
    public NoeudListe precedent;
    public NoeudListe suivant;

    public NoeudListe(String valeur) {
        this.valeur = valeur;
        this.precedent = null;
        this.suivant = null;
    }
}
