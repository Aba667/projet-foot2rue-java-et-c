#include <jni.h>
#include <stdio.h> 
#include <stdlib.h>
#include "streetFoot_RosterManager.h" 
#include "gestion_roster.h"

// La signature de cette fonction est déterminée par le fichier streetFoot_RosterManager.h
JNIEXPORT jobjectArray JNICALL Java_streetFoot_RosterManager_loadPlayersFromC
  (JNIEnv *env, jobject obj, jstring filename) 
{
    const char *c_filename = (*env)->GetStringUTFChars(env, filename, NULL);
    Joueur *roster_c = NULL;
    int joueurs_lus = 0;

    // 1. Appel de la logique C
    joueurs_lus = lire_joueurs_c(c_filename, &roster_c);

    // Relâche le chemin du fichier
    (*env)->ReleaseStringUTFChars(env, filename, c_filename);

    if (roster_c == NULL || joueurs_lus == 0) {
        return NULL; // Retourne null si échec
    }

    // 2. Préparation des références Java
    // Cherche la classe Player
    jclass playerClass = (*env)->FindClass(env, "streetFoot/Player");
    if (playerClass == NULL) {
        return NULL; // Erreur
    }

    // Cherche le constructeur Player(String nom, String poste, int v, int t, int p)
    // NOTE: Le constructeur DOIT exister dans Player.java
    jmethodID constructorID = (*env)->GetMethodID(env, playerClass, "<init>", "(Ljava/lang/String;Ljava/lang/String;III)V");
    if (constructorID == NULL) {
        fprintf(stderr, "Erreur JNI: Constructeur Player introuvable. Vérifiez la signature.\n");
        free(roster_c);
        return NULL;
    }

    // 3. Création du tableau d'objets Java (Player[])
    jobjectArray rosterJava = (*env)->NewObjectArray(env, joueurs_lus, playerClass, NULL);

    // 4. Boucle pour convertir les structs C en objets Java
    for (int i = 0; i < joueurs_lus; i++) {
        // Crée les arguments
        jstring nomJava = (*env)->NewStringUTF(env, roster_c[i].nom);
        jstring posteJava = (*env)->NewStringUTF(env, "Attaquant"); // Poste par défaut pour simplification JNI

        // Crée le nouvel objet Player en appelant le constructeur
        jobject playerObject = (*env)->NewObject(env, playerClass, constructorID, 
                                                nomJava, 
                                                posteJava, 
                                                roster_c[i].vitesse, 
                                                roster_c[i].technique, 
                                                roster_c[i].puissance);
        
        // Ajoute l'objet au tableau
        (*env)->SetObjectArrayElement(env, rosterJava, i, playerObject);
        
        // Libère les références locales
        (*env)->DeleteLocalRef(env, nomJava);
        (*env)->DeleteLocalRef(env, posteJava);
        (*env)->DeleteLocalRef(env, playerObject);
    }

    // 5. Nettoyage C
    free(roster_c);

    return rosterJava;
}