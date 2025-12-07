package streetFoot;

// Importez le type Player
import streetFoot.Player;

public class RosterManager {

    /**
     * Méthode native qui sera implémentée en C pour lire le fichier et
     * créer les objets Player.
     */
    public native Player[] loadPlayersFromC(String filename);

    // Bloc statique qui tente de charger la librairie C lors du démarrage
    static {
        try {
            // Le nom de la librairie (sans lib et sans .so)
            System.loadLibrary("rostermanager");
            System.out.println("Librairie C/JNI chargée avec succès.");
        } catch (UnsatisfiedLinkError e) {
            System.err.println("ERREUR JNI : Impossible de lier la librairie 'rostermanager'.");
            System.err.println("Vérifiez la compilation C/JNI (librostermanager.so) et le Classpath.");
            // e.printStackTrace(); // Laissez ceci désactivé pour une sortie plus propre
        }
    }
}