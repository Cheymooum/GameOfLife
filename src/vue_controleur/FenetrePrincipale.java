package vue_controleur;

import modele.Environnement;
import modele.Ordonnanceur;
import modele.XMLHandler;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Hashtable;
import java.util.Observable;
import java.util.Observer;
import java.util.logging.Level;
import java.util.logging.Logger;

public class FenetrePrincipale extends JFrame implements Observer { //  La classe hérite de JFrame,
    // ce qui signifie que la fenêtre principale de l'application
    // sera une instance d'un cadre (JFrame).
    private static final Logger LOGGER = Logger.getLogger(FenetrePrincipale.class.getName());// Permet de loguer les erreurs et événements.
    private JPanel[][] tab;//Un tableau 2D de JPanel qui représente la grille de cellules dans l'environnement du jeu.
    private final Environnement env;
    private Ordonnanceur ordonnanceur;
    private boolean isGameRunning = false; // Un indicateur qui indique si la simulation est en cours

    public FenetrePrincipale(Environnement _env) {
        super();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.env = _env;// Initialise l'environnement avec celui qui est passé en paramètre.
        build(); //Appelle la méthode build qui construit l'interface graphique
    }

    public void build() {
        setTitle("Jeu de la Vie _ JC");
        setSize(900, 600);
        setLocationRelativeTo(null);//Centre la fenêtre sur l'écran.

        JPanel pan = new JPanel(new BorderLayout());//Un panneau principal avec un BorderLayout pour organiser les éléments (panneaux, boutons..).
        JPanel pan1 = new JPanel(new GridLayout(env.getSizeX(), env.getSizeY()));//Un panneau qui contiendra la grille, avec un GridLayout qui crée un tableau de JPanel (cellules)
        tab = new JPanel[env.getSizeX()][env.getSizeY()];//Un tableau de JPanel représentant chaque cellule de la grille. Chaque cellule est un JPanel distinct dans la grille.

        Border blackline = BorderFactory.createLineBorder(Color.WHITE, 1);
        pan1.setBackground(Color.white); // Définit la couleur de fond du panneau de la grille en blanc.

        for (int i = 0; i < env.getSizeX(); i++) {//Crée chaque cellule sous forme de JPanel dans la grille.
            // Chaque cellule a une bordure et un fond blanc
            for (int j = 0; j < env.getSizeY(); j++) {
                tab[i][j] = new JPanel();
                tab[i][j].setBorder(blackline);
                tab[i][j].setBackground(Color.WHITE);
                final int x = i;
                final int y = j;
                tab[i][j].addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) { //: Ajoute un écouteur pour détecter un clic sur chaque cellule.
                        // Lorsqu'une cellule est cliquée, l'état de la cellule est inversé en appelant toggleState(),
                        // et un événement est envoyé pour notifier les observateurs du changement d'état.
                        env.getCase(x, y).toggleState();
                        env.notifyObserversStateChange();
                    }
                });
                pan1.add(tab[i][j]);//Ajoute chaque cellule au panneau de la grille.
            }
        }
//: Un panneau pour les boutons de contrôle (pause, reprise, quitter, etc.),
// avec un FlowLayout pour les disposer en ligne.
        JPanel pan2 = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        JButton btnPause = createButton("Pause", "icons/pause.png");
        JButton btnResume = createButton("Reprendre", "icons/play.png");
        JButton btnQuit = createButton("Quitter", "icons/exit.png");
        JButton btnReset = createButton("Env. Vide", "icons/reset.png");
        JButton btnSave = createButton("Sauvegarder", "icons/save.png");
        JButton btnLoad = createButton("Charger", "icons/load.png");
        JButton btnStart = createButton("Démarrer", "icons/start.png");
  //Les boutons ont des actions associées via des addActionListener
        btnPause.addActionListener(_ -> {
            if (ordonnanceur != null) ordonnanceur.pauseSimulation();
        }); //Met la simulation en pause

        btnResume.addActionListener(_ -> {
            if (ordonnanceur != null) ordonnanceur.resumeSimulation();
        });// on reprend la simulation

        btnQuit.addActionListener(_ -> System.exit(0));
     // quitter le jeu
        btnReset.addActionListener(_ -> {
            env.clearEnvironment();// mettre tt les cellule a false
            env.notifyObserversStateChange();
        });

        btnSave.addActionListener(_ -> {//Lorsqu'un utilisateur clique sur le bouton "Sauvegarder", cette action est déclenchée.
          // L'underscore (_) est un paramètre par défaut pour l'action (dans ce cas, le paramètre est ignoré, car on n'en a pas besoin).
            try {
                String timestamp = String.valueOf(System.currentTimeMillis());//Cela génère un nombre unique qui peut
                // être utilisé pour créer un nom de fichier unique. (stringValueof)Convertit le timestamp en une chaîne de caractères.
                String filePath = "environment_" + timestamp + ".xml"; //Crée un chemin de fichier où l'environnement sera sauvegardé
                XMLHandler.saveToXML(env, filePath);
                JOptionPane.showMessageDialog(this, "Environnement sauvegardé avec succès!! sous : " + filePath);
                //Affiche une boîte de dialogue contenant un message pour informer l'utilisateur que l'environnement a été sauvegardé avec succès.
            } catch (Exception e) {
                LOGGER.log(Level.SEVERE, "Erreur lors de la sauvegarde", e);
                JOptionPane.showMessageDialog(this, "Erreur lors de la sauvegarde.");
            }
        });

        btnLoad.addActionListener(_ -> {
            try {
                JFileChooser fileChooser = new JFileChooser();
                fileChooser.setDialogTitle("Choisir un fichier XML");
                fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Fichiers XML", "xml"));

                int result = fileChooser.showOpenDialog(this);
                if (result == JFileChooser.APPROVE_OPTION) {
                    String filePath = fileChooser.getSelectedFile().getAbsolutePath();
                    XMLHandler.loadFromXML(env, filePath);
                    env.notifyObserversStateChange();
                    JOptionPane.showMessageDialog(this, "Environnement chargé avec succès !");
                } else {
                    JOptionPane.showMessageDialog(this, "Aucun fichier sélectionné.");
                }
            } catch (Exception e) {
                LOGGER.log(Level.SEVERE, "Erreur lors du chargement", e);
                JOptionPane.showMessageDialog(this, "Erreur lors du chargement.");
            }
        });

        // JSlider nous Permet de définir la vitesse de la simulation. Le curseur va de 10 à 1000
        //en deplaçant le bouton au long de la ligne
        JSlider speedSlider = new JSlider(JSlider.HORIZONTAL, 10, 1000, 500);
        //setMajorTickSpacing() et setMinorTickSpacing() , Définissent l'espacement des repères majeurs et mineurs.
        speedSlider.setMajorTickSpacing(250);
        speedSlider.setMinorTickSpacing(50);
        speedSlider.setPaintTicks(true);
        speedSlider.setPaintLabels(true);
        speedSlider.setBorder(BorderFactory.createTitledBorder("Vitesse (en ms)"));

        // Ajout de labels personnalisés pour le slider
        Hashtable<Integer, JLabel> labels = new Hashtable<>();
        labels.put(10, new JLabel("10"));
        labels.put(250, new JLabel("250"));
        labels.put(500, new JLabel("500"));
        labels.put(750, new JLabel("750"));
        labels.put(1000, new JLabel("1000"));
        speedSlider.setLabelTable(labels);

        // Ajout d'une étiquette dynamique
        JLabel speedLabel = new JLabel("Vitesse actuelle : 500");
        speedLabel.setHorizontalAlignment(SwingConstants.CENTER);
        speedLabel.setFont(new Font("Ariel", Font.BOLD, 13));

        // Mise à jour l'étiquette lorsque la vitesse change
        speedSlider.addChangeListener(_ -> {
            int newSpeed = speedSlider.getValue();
            speedLabel.setText("Vitesse actuelle : " + newSpeed);
            if (ordonnanceur != null) {
                ordonnanceur.setSleepTime(newSpeed);
            }
        });

        pan2.add(btnPause);
        pan2.add(btnResume);
        pan2.add(btnQuit);
        pan2.add(btnReset);
        pan2.add(btnSave);
        pan2.add(btnLoad);
        pan2.add(speedSlider);
        pan2.add(speedLabel);
        pan2.add(btnStart);  // Ajout du bouton Start

        btnStart.addActionListener(_ -> {  // Action du bouton Start
            if (!isGameRunning) {
                if (ordonnanceur != null) {
                    ordonnanceur.startSimulation();  // Démarre la simulation
                }
                isGameRunning = true;
                btnStart.setEnabled(false);  // Désactive le bouton Start une fois la simulation commencée
            }
        });

        JPanel panLeft = new JPanel(new GridLayout(0, 2, 5, 10));
        JButton btnGlider = createButton("Glider", "icons/glider.png");
        JButton btnOscillator = createButton("Oscillateur", "icons/oscillator.png");
        JButton btnBlock = createButton("Block", "icons/block.png");
        JButton btnLine5 = createButton("Ligne5Cell", "icons/line5.png");  // Nouveau bouton pour le motif
        JButton btnHive = createButton("Ruche", "icons/hive.png");  // Nouveau bouton pour la ruche

        btnGlider.addActionListener(_ -> loadConfiguration("Glider"));
        btnOscillator.addActionListener(_ -> loadConfiguration("Oscillator"));
        btnBlock.addActionListener(_ -> loadConfiguration("Block"));
        btnLine5.addActionListener(_ -> loadConfiguration("Line5"));  // Action du bouton pour le motif "Ligne de 5"
        btnHive.addActionListener(_ -> loadConfiguration("Hive"));  // Action du bouton pour le motif "Ruche"

        panLeft.add(btnGlider);
        panLeft.add(btnOscillator);
        panLeft.add(btnBlock);
        panLeft.add(btnLine5);  // Ajout du bouton "Ligne de 5"
        panLeft.add(btnHive);  // Ajout du bouton "Ruche"

        pan.add(pan1, BorderLayout.CENTER);
        pan.add(pan2, BorderLayout.SOUTH);
        pan.add(panLeft, BorderLayout.WEST);

        setContentPane(pan);
        setJMenuBar(createMenuBar());
    }

    private JButton createButton(String text, String iconPath) {
        JButton button = new JButton(text);
        button.setIcon(new ImageIcon(iconPath));
        button.setVerticalTextPosition(SwingConstants.BOTTOM);
        button.setHorizontalTextPosition(SwingConstants.CENTER);
        return button;
    }

    private JMenuBar createMenuBar() {
        JMenuBar jm = new JMenuBar();
        JMenu menu = new JMenu("Fichier");
        JMenuItem menuItemQuit = new JMenuItem("Quitter", new ImageIcon("icons/exit.png"));
        menuItemQuit.addActionListener(_ -> System.exit(0));
        menu.add(menuItemQuit);

        JMenuItem menuItemReset = new JMenuItem("Environnement vide", new ImageIcon("icons/reset.png"));
        menuItemReset.addActionListener(_ -> {
            env.clearEnvironment();
            env.notifyObserversStateChange();
        });
        menu.add(menuItemReset);

        JMenu configMenu = new JMenu("Configurations");
        JMenuItem menuItemGlider = new JMenuItem("Glider", new ImageIcon("icons/glider.png"));
        menuItemGlider.addActionListener(_ -> loadConfiguration("Glider"));
        configMenu.add(menuItemGlider);

        JMenuItem menuItemOscillator = new JMenuItem("Oscillateur", new ImageIcon("icons/oscillator.png"));
        menuItemOscillator.addActionListener(_ -> loadConfiguration("Oscillator"));
        configMenu.add(menuItemOscillator);

        JMenuItem menuItemBlock = new JMenuItem("Block", new ImageIcon("icons/block.png"));
        menuItemBlock.addActionListener(_ -> loadConfiguration("Block"));
        configMenu.add(menuItemBlock);

        JMenuItem menuItemLine5 = new JMenuItem("Ligne de 5", new ImageIcon("icons/line5.png"));
        menuItemLine5.addActionListener(_ -> loadConfiguration("Line5"));
        configMenu.add(menuItemLine5);

        JMenuItem menuItemHive = new JMenuItem("Ruche", new ImageIcon("icons/hive.png"));
        menuItemHive.addActionListener(_ -> loadConfiguration("Hive"));  // Action pour le motif "Ruche"
        configMenu.add(menuItemHive);  // Ajout de l'élément de menu pour "Ruche"

        menu.add(configMenu);
        jm.add(menu);
        return jm;
    }

    public void setOrdonnanceur(Ordonnanceur ordonnanceur) {
        this.ordonnanceur = ordonnanceur;
    }

    private void loadConfiguration(String config) {
        switch (config) {
            case "Glider":
                env.initializeGlider();
                break;
            case "Oscillator":
                env.initializeOscillator();
                break;
            case "Block":
                env.initializeBlock();
                break;
            case "Line5":
                env.initializeLine5();
                break;
            case "Hive":  // Ajout du cas pour le motif "Ruche"
                env.initializeHive();
                break;
        }
        env.notifyObserversStateChange();
    }

    @Override
    public void update(Observable o, Object arg) {
        for (int i = 0; i < env.getSizeX(); i++) {
            for (int j = 0; j < env.getSizeY(); j++) {
                if (env.getState(i, j)) {
                    tab[i][j].setBackground(Color.RED);
                } else {
                    tab[i][j].setBackground(Color.LIGHT_GRAY);
                }
            }
        }
        repaint();
    }
}
