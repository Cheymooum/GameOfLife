package modele;

import java.io.*;
import java.util.Observable;

public class Environnement extends Observable implements Runnable, Serializable {
   // private static final long serialVersionUID = 1L;  // Numéro de version pour la sérialisation
    private final Case[][] tab; // La grille contenant toutes les cellules (instances de la classe Case)
    private final int sizeX, sizeY; // Dimensions de la grille (nombre de colonnes et lignes).

    // Constructeur pour initialiser la grille de cellules
    public Environnement(int sizeX, int sizeY) {
        this.sizeX = sizeX;
        this.sizeY = sizeY;
        tab = new Case[sizeX][sizeY]; //instance de case

        // Initialisation des cellules
        for (int i = 0; i < sizeX; i++) {
            for (int j = 0; j < sizeY; j++) {
                tab[i][j] = new Case(this, i, j);  // Chaque case connaît son environnement
            }
        }
    }

    public int getSizeX() {
        return sizeX;
    }

    public int getSizeY() {
        return sizeY;
    }

    // Méthode pour obtenir la cellule à une position donnée (par ses coordonnées)
    public Case getCase(int x, int y) {
        if (x >= 0 && x < sizeX && y >= 0 && y < sizeY) {
            return tab[x][y];
        }
        return null;
    }
    //Vérifie si la cellule à (x, y) est vivante,Retourne false si les coordonnées sont hors limites.
    public boolean getState(int x, int y) {
        Case c = getCase(x, y);
        return c != null && c.getState();
    }

    //Récupère la cellule voisine d'une cellule donnée (source) dans une direction (direction)
    public Case getCase(Case source, Direction direction) {
        int x = source.getX(); //Extraire les coordonnées de la cellule source
        int y = source.getY();
        int newX = x + direction.getDeltaX(); // les nouvelles coordonnées de la cell voisine
        int newY = y + direction.getDeltaY();

        // Vérifier les limites
        if (newX >= 0 && newX < sizeX && newY >= 0 && newY < sizeY) {
            return tab[newX][newY];
        }
        return null;
    }

    // Méthode pour initialiser un état aléatoire au début
    public void rndState() {
        for (int i = 0; i < sizeX; i++) {
            for (int j = 0; j < sizeY; j++) {
                tab[i][j].rndState();  // Appliquer un état aléatoire
            }
        }
        notifyObserversStateChange();  // Notifier les observateurs de ce changement
    }

    // Méthode pour réinitialiser l'environnement (mettre toutes les cellules mortes)
    public void reset() {
        // Réinitialiser toutes les cellules à l'état mort
        for (int i = 0; i < sizeX; i++) {
            for (int j = 0; j < sizeY; j++) {
                tab[i][j].setState(false);  // Met chaque cellule à l'état mort
                tab[i][j].setStateNext(false);
            }
        }
        // Notifier les observateurs de l'état réinitialisé
        notifyObserversStateChange();
    }

    // Calcul des états suivants pour toutes les cellules
    public void nextStateEnvironnement() {
        // Calcul des nouveaux états pour chaque cellule
        for (int i = 0; i < sizeX; i++) {
            for (int j = 0; j < sizeY; j++) {
                tab[i][j].nextState();//parcourir toutes les cellules et appelle la méthode nextState() sur
                // chaque cellule pour calculer son état suivant, basé sur des règles
            }
        }

        // Appliquer les nouveaux états calculés
        for (int i = 0; i < sizeX; i++) {
            for (int j = 0; j < sizeY; j++) {
                tab[i][j].updateState();
            } //Cela met à jour l'état actuel de chaque cellule
        }

        // Notifier les observateurs après les changements d'état
        notifyObserversStateChange();  // Assurez-vous de cette notification
    }

    // Mise à jour des états actuels des cellules
    public void updateState() {
        for (int i = 0; i < sizeX; i++) {
            for (int j = 0; j < sizeY; j++) {
                tab[i][j].updateState();  // Mise à jour de l'état réel des cellules
            }
        }
        notifyObserversStateChange();  // Notifier les observateurs après mise à jour
    }

    // Méthode pour notifier les observateurs
    public void notifyObserversStateChange() {
        setChanged();  // Marque l'objet comme ayant changé
        notifyObservers();  // Notifie tous les observateurs
    }

    // Méthode utilitaire pour marquer une cellule comme vivante
    private void setCellAlive(int x, int y) {
        if (x >= 0 && x < sizeX && y >= 0 && y < sizeY) {
            tab[x][y].setState(true); //  la cellule devient vivante
        }
    }

    private void setCellNextAlive(int x, int y) {
        if (x >= 0 && x < sizeX && y >= 0 && y < sizeY) {
            tab[x][y].setStateNext(true);
        }
    }



    // Réinitialiser l'environnement (mettre toutes les cellules mortes)
    public void clearEnvironment() {
        for (int i = 0; i < sizeX; i++) {
            for (int j = 0; j < sizeY; j++) {
                tab[i][j].setState(false); // Définit chaque cellule comme morte
                tab[i][j].setStateNext(false); // Définit chaque cellule comme morte
            }
        }
    }

    // Ajout des motifs spécifiques

    // Initialiser un motif de 5 cellules en ligne
    public void initializeLine5() {
        reset(); // Réinitialise l'environnement avant de placer le motif

        // Calcul de la position centrale
        int centerX = sizeX / 2;
        int centerY = sizeY / 2;

        // Placer les 5 cellules en ligne
        setCellAlive(centerX, centerY - 2); // Cellule gauche
        setCellAlive(centerX, centerY - 1); // Cellule à gauche du centre
        setCellAlive(centerX, centerY);     // Cellule au centre
        setCellAlive(centerX, centerY + 1); // Cellule à droite du centre
        setCellAlive(centerX, centerY + 2); // Cellule droite

        setCellNextAlive(centerX, centerY - 2); // Cellule gauche
        setCellNextAlive(centerX, centerY - 1); // Cellule à gauche du centre
        setCellNextAlive(centerX, centerY);     // Cellule au centre
        setCellNextAlive(centerX, centerY + 1); // Cellule à droite du centre
        setCellNextAlive(centerX, centerY + 2); // Cellule droite
    }
    // Dans la classe Environnement
    public void initializeHive() {
        reset();  // Vide l'environnement avant de définir la nouvelle configuration

        // Calculer les coordonnées du centre de l'environnement
        int centerX = sizeX / 2;
        int centerY = sizeY / 2;

        // Marquer les cellules nécessaires pour le motif de la ruche en les plaçant autour du centre
        setCellAlive(centerX - 1, centerY);  // Cellule centrale gauche
        setCellAlive(centerX + 1, centerY);  // Cellule centrale droite
        setCellAlive(centerX, centerY - 1);  // Cellule en haut
        setCellAlive(centerX - 1, centerY + 1);  // Cellule bas gauche
        setCellAlive(centerX + 1, centerY + 1);  // Cellule bas droite
        setCellAlive(centerX, centerY + 1);  // Cellule en bas

        // Marquer les états suivants des cellules pour la ruche
        setCellNextAlive(centerX - 1, centerY);  // Cellule centrale gauche
        setCellNextAlive(centerX + 1, centerY);  // Cellule centrale droite
        setCellNextAlive(centerX, centerY - 1);  // Cellule en haut
        setCellNextAlive(centerX - 1, centerY + 1);  // Cellule bas gauche
        setCellNextAlive(centerX + 1, centerY + 1);  // Cellule bas droite
        setCellNextAlive(centerX, centerY + 1);  // Cellule en bas
    }






    // Initialiser un Glider
    public void initializeGlider() {
        reset();
        // Calcul de la position centrale
        int centerX = sizeX / 2;
        int centerY = sizeY / 2;

        // Placement du Glider par rapport à cette position centrale
        setCellAlive(centerX, centerY - 1);     // Haut gauche
        setCellAlive(centerX + 1, centerY);     // Milieu
        setCellAlive(centerX - 1, centerY + 1); // Bas gauche
        setCellAlive(centerX, centerY + 1);     // Bas milieu
        setCellAlive(centerX + 1, centerY + 1); // Bas droite

        setCellNextAlive(centerX, centerY - 1);     // Haut gauche
        setCellNextAlive(centerX + 1, centerY);     // Milieu
        setCellNextAlive(centerX - 1, centerY + 1); // Bas gauche
        setCellNextAlive(centerX, centerY + 1);     // Bas milieu
        setCellNextAlive(centerX + 1, centerY + 1); // Bas droite
    }

    // Initialiser un Oscillateur (par exemple Blinker)
    // Initialisation d'un "Oscillator" (ex: motif oscillant)
    public void initializeOscillator() {
        reset();
        // Calcul des coordonnées pour centrer l'oscillateur
        int centerX = sizeX / 2;
        int centerY = sizeY / 2;

        // Placer l'oscillateur au centre de la grille
        setCellAlive(centerX, centerY - 1); // Haut
        setCellAlive(centerX, centerY);     // Milieu
        setCellAlive(centerX, centerY + 1); // Bas

        setCellNextAlive(centerX, centerY - 1); // Haut
        setCellNextAlive(centerX, centerY);     // Milieu
        setCellNextAlive(centerX, centerY + 1); // Bas

    }

    // Initialisation d'un "Block" (motif stable de 2x2)
    public void initializeBlock() {
        reset();
        setCellAlive(1, 1);
        setCellAlive(1, 2);
        setCellAlive(2, 1);
        setCellAlive(2, 2);

        setCellNextAlive(1, 1);
        setCellNextAlive(1, 2);
        setCellNextAlive(2, 1);
        setCellNextAlive(2, 2);
    }

    @Override
    public void run() {
        // Étape 1 : Calculer l'état suivant
        nextStateEnvironnement();
        // Étape 2 : Mettre à jour les états des cellules
        updateState();
        // Étape 3 : Notifier les observateurs (pour actualiser l'affichage)
        setChanged();  // Marque l'objet comme ayant changé
        notifyObservers();  // Notifie tous les observateurs
    }
}
