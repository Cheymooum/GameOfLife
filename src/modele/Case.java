package modele;

import java.io.*;
import java.util.Random;

public class Case implements Serializable {
    private static final Random rnd = new Random();
    private boolean state;       // État actuel de la cellule (vivant ou mort)
    private boolean stateAfter;   // État suivant de la cellule
    private final Environnement environnement;  // Une référence à l'environnement dans lequel se trouve la cellule et son voisin
    private final int x, y;      // Coordonnées de la cellule dans l'environnement

    // Constructeur de la cellule
    public Case(Environnement env, int x, int y) {
        this.environnement = env;
        this.x = x; // coordonnes de la cellule dans env
        this.y = y;
        this.state = false;  // Cellule morte par défaut
        this.stateAfter = false;  // Le suivant état est aussi mort
    }

    // Récupère l'état actuel de la cellule,Retourne true si la cellule est vivante, sinon false.
    public boolean getState() {
        return state;
    }

    // Récupère la position x de la cellule
    public int getX() {
        return this.x;
    }

    // Récupère la position y de la cellule
    public int getY() {
        return this.y;
    }

    // Un générateur de nombres aléatoires utilisé pour initialiser les cellules avec des états aléatoires.
    public void rndState() {
        state = rnd.nextBoolean();
        stateAfter = state;
    }

    // Inverse l'état de la cellule,Utilisée pour permettre à l'utilisateur de modifier manuellement la grille. ext A
    public void toggleState() {
        this.state = !this.state; // Inverse l'état
    }
   // Change directement l'état actuel de la cellule.
    public void setState(boolean state) {
        this.state = state;
    }
   // Définie l'état futur calculé de la cellule.
    public void setStateNext(boolean _stateAfter) {
        this.stateAfter = _stateAfter;
    }

    // calculer le nb de voisins et appliquer les regles
    public void nextState() {
        int liveNeighbors = 0;

        // Parcours des 8 directions autour de la cellule
        for (Direction dir : Direction.values()) {
            Case neighbor = this.environnement.getCase(this, dir);  // Utilise la méthode getCase pour récupérer la cellule voisine
            if (neighbor != null && neighbor.getState()) {
                liveNeighbors++;  // Compte le nombre de voisins vivants
            }
        }

        // Application des règles du jeu de la vie
        // Une cellule vivante survit si elle a 2 ou 3 voisins vivants
        // Une cellule morte devient vivante si elle a exactement 3 voisins vivants
        // Sinon, la cellule meurt ou reste morte
        if (!state && (liveNeighbors == 3)) stateAfter = true;
        if (state && !(liveNeighbors == 2 || liveNeighbors == 3)){
            stateAfter = false;
        }
    }

    // Méthode pour mettre à jour l'état de la cellule
    public void updateState() {
        state = stateAfter;
        // Le nouvel état a déjà été calculé dans la méthode nextState
    }
}
