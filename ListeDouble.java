public class ListeDouble {
    public NoeudListe tete;
    public NoeudListe queue;

    public ListeDouble() {
        this.tete = null;
        this.queue = null;
    }

    public void insererEnTete(String valeur) {
        NoeudListe nouveauNoeud = new NoeudListe(valeur);
        if (tete == null) {
            tete = nouveauNoeud;
            queue = nouveauNoeud;
        } else {
            nouveauNoeud.suivant = tete;
            tete.precedent = nouveauNoeud;
            tete = nouveauNoeud;
        }
    }

    public void insererEnQueue(String valeur) {
        NoeudListe nouveauNoeud = new NoeudListe(valeur);
        if (queue == null) {
            tete = nouveauNoeud;
            queue = nouveauNoeud;
        } else {
            nouveauNoeud.precedent = queue;
            queue.suivant = nouveauNoeud;
            queue = nouveauNoeud;
        }
    }

    public String extraireEnTete() {
        if (tete == null) {
            return null; // Liste vide
        }
        String valeur = tete.valeur;
        tete = tete.suivant;
        if (tete != null) {
            tete.precedent = null;
        } else {
            queue = null; // La liste devient vide
        }
        return valeur;
    }

    public String extraireEnQueue() {
        if (queue == null) {
            return null; // Liste vide
        }
        String valeur = queue.valeur;
        queue = queue.precedent;
        if (queue != null) {
            queue.suivant = null;
        } else {
            tete = null; // La liste devient vide
        }
        return valeur;
    }
}
