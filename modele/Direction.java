package modele;

public enum Direction {
    h(-1, 0),    // Haut
    hd(-1, 1),   // Haut-Droite
    d(0, 1),     // Droite
    db(1, 1),    // Bas-Droite
    b(1, 0),     // Bas
    bg(1, -1),   // Bas-Gauche
    g(0, -1),    // Gauche
    gh(-1, -1);  // Haut-Gauche

    private final int deltaX;
    private final int deltaY;

    Direction(int deltaX, int deltaY) {
        this.deltaX = deltaX;
        this.deltaY = deltaY;
    }

    public int getDeltaX() {
        return deltaX;
    }

    public int getDeltaY() {
        return deltaY;
    }
}
