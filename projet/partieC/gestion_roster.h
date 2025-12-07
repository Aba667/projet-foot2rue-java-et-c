#ifndef GESTION_ROSTER_H
#define GESTION_ROSTER_H
#include <stdio.h> 
#include <stdlib.h>
#include <string.h>
// Déclaration de la structure Joueur
typedef struct {
    char nom[30];
    int vitesse;
    int technique;
    int puissance;
} Joueur;

// Déclaration de la fonction (signature uniquement)
int lire_joueurs_c(const char *filename, Joueur **roster_ptr);

#endif // GESTION_ROSTER_H