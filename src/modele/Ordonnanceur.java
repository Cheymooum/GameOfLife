package modele;

public class Ordonnanceur extends Thread {

    private volatile long sleepTime; // Temps entre les cycles
    private final Runnable runnable; // Simulation à exécuter
    private volatile boolean paused = false; // Indique si l'ordonnanceur est en pause
    private volatile boolean running = true; // Indique si l'ordonnanceur doit continuer à tourner

    public Ordonnanceur(long _sleepTime, Runnable _runnable) {
        sleepTime = _sleepTime;
        runnable = _runnable;
    }

    // Méthode pour mettre en pause la simulation
    public synchronized void pauseSimulation() {
        paused = true;
    }

    // Méthode pour reprendre la simulation
    public synchronized void resumeSimulation() {
        paused = false;
        notify(); // Notifie le thread en pause
    }

    // Méthode pour ajuster dynamiquement le temps entre les cycles
    public synchronized void setSleepTime(long newSleepTime) {
        sleepTime = newSleepTime;
    }

    // Méthode pour démarrer l'ordonnanceur
    public synchronized void startSimulation() {
        if (!this.isAlive()) {  // Vérifie si le thread n'est pas déjà en cours d'exécution
            this.start(); // Lance le thread
        }
    }

    @Override
    public void run() {
        try {
            while (running) { // Boucle principale, s'arrête si "running" est faux
                synchronized (this) {
                    while (paused) {
                        wait(); // Attente tant que l'ordonnanceur est en pause
                    }
                }

                // Exécute une étape de la simulation
                runnable.run();

                // Attendre entre deux cycles
                Thread.sleep(sleepTime);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // Réinitialiser l'état d'interruption du thread
            System.err.println("Ordonnanceur interrompu : " + e.getMessage());
        }
    }
}
