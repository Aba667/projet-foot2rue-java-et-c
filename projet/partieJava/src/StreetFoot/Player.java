package streetFoot;

public class Player {
    private String nom;
    private String poste;
    private int vitesse;
    private int technique;
    private int puissance;

    // Constructeur à 5 arguments (Nom, Poste, V, T, P)
    public Player(String nom, String poste, int vitesse, int technique, int puissance) {
        this.nom = nom;
        this.poste = poste; // L'assignation est critique ici
        this.vitesse = vitesse;
        this.technique = technique;
        this.puissance = puissance;
    }

    // Getters
    public String getNom() { return nom; }
    public String getPoste() { return poste; }
    public int getVitesse() { return vitesse; }
    public int getTechnique() { return technique; }
    public int getPuissance() { return puissance; }

    @Override
    public String toString() {
        return nom + " [" + poste + "] (V:" + vitesse + ", T:" + technique + ", P:" + puissance + ")";
    }
}