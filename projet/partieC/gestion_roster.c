#include "gestion_roster.h"
#include <string.h>

#define TAILLE_MAX 50 
#define NOM_MAX 30



/**
 * Fonction C pure pour lire les joueurs et les stocker dans un tableau alloué.
 * Cette fonction était celle qui devait être appelée par JNI.
 */
int lire_joueurs_c(const char *filename, Joueur **roster_ptr) {
    // Les fonctions FILE, fopen, fprintf, etc., sont maintenant reconnues
    FILE *fichier = fopen(filename, "r");
    if (fichier == NULL) {
        fprintf(stderr, "Erreur C: Impossible d'ouvrir le fichier de donnees: %s\n", filename);
        *roster_ptr = NULL;
        return 0;
    }

    // calloc est maintenant reconnu
    Joueur *roster = (Joueur*) calloc(TAILLE_MAX, sizeof(Joueur));
    if (roster == NULL) {
        fclose(fichier);
        *roster_ptr = NULL;
        return 0;
    }

    int joueurs_lus = 0;
    while (joueurs_lus < TAILLE_MAX && 
           fscanf(fichier, "%s %d %d %d", 
                  roster[joueurs_lus].nom, 
                  &roster[joueurs_lus].vitesse, 
                  &roster[joueurs_lus].technique,
                  &roster[joueurs_lus].puissance) == 4) {
        joueurs_lus++;
    }
    
    fclose(fichier);
    *roster_ptr = roster;
    return joueurs_lus;
}