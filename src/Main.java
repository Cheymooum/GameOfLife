import modele.Environnement;
import modele.Ordonnanceur;
import vue_controleur.FenetrePrincipale;

import javax.swing.SwingUtilities;

public class Main {

	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> {
			// Création de l'environnement avec une grille de 10x10
			Environnement e = new Environnement(50, 50);

			// Initialisation des cellules avec un état aléatoire
			  // Appel de la méthode pour générer des cellules vivantes aléatoirement
			e.rndState();
			// Création de la fenêtre principale et affichage
			FenetrePrincipale fenetre = new FenetrePrincipale(e);
			fenetre.setVisible(true);

			Ordonnanceur o = new Ordonnanceur(500, e);
			fenetre.setOrdonnanceur(o);  // Connecte l'ordonnanceur à la fenêtre pour les boutons
			// Ajouter la fenêtre comme observateur
			e.addObserver(fenetre);

			// Création et démarrage de l'ordonnanceur

			o.start();

			// Appliquer les règles du jeu de la vie pour la première itération

			fenetre.repaint();  // Redessiner la fenêtre avec l'état mis à jour
		});
	}
}
