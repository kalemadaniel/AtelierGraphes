package tp;

import java.awt.*;
import java.sql.*;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Arrays;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;

/** Saisie des relations, visualisation et sauvegarde.
 * @author Cybor Kalema Daniel Jonathan
 */
public class Atelier extends JFrame {
    private final JTable table = new JTable();
    private final JSpinner nombre = new JSpinner(new SpinnerNumberModel(5, 1, 30, 1));
    private final JButton voir = new JButton("Visualiser le graphe");
    private final JButton sauver = new JButton("Sauvegarder dans MySQL");

    private final JCheckBox verrou = new JCheckBox("Graphe orienté", true);
    private final JComboBox<String> depart = new JComboBox<>(), arrivee = new JComboBox<>();
    private final JButton calculer = new JButton("Calculer");
    private final JTextArea details = new JTextArea();
    private final JScrollPane vue = new JScrollPane();
    private final DefaultTableModel poids = new DefaultTableModel(new String[]{"Arc", "Poids"}, 0) {
        @Override public boolean isCellEditable(int ligne, int colonne) { return colonne == 1; }
    };
    private final JTable arcs = new JTable(poids);

    // Après une modification, le dessin et le trajet précédents deviennent obsolètes.
    private void invalider() {
        details.setText("");
        vue.setViewportView(new JLabel("Clique sur Visualiser le graphe", SwingConstants.CENTER));
    }

    Atelier() {
        super("Atelier des graphes");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        JPanel haut = new JPanel(new FlowLayout(FlowLayout.LEFT));
        haut.add(new JLabel("Nombre de nœuds"));
        haut.add(nombre);
        JButton creer = new JButton("Créer la matrice");
        haut.add(creer);
        haut.add(verrou);
        haut.add(new JLabel("Coché = boucles interdites"));
        verrou.addActionListener(e -> changerVerrou());
        creer.addActionListener(e -> creerMatrice());
        JPanel centre = new JPanel(new BorderLayout(0,8));
        centre.setBorder(BorderFactory.createEmptyBorder(8,12,8,12));
        centre.add(new JLabel("Ligne = départ    Colonne = arrivée    Orange = boucle"), BorderLayout.NORTH);
        table.putClientProperty("terminateEditOnFocusLost", true);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        table.getTableHeader().setReorderingAllowed(false);
        table.setRowHeight(36);
        table.setShowGrid(true);
        table.setGridColor(new Color(107, 123, 138));
        table.setIntercellSpacing(new Dimension(1, 1));
        table.getTableHeader().setPreferredSize(new Dimension(0, 36));
        table.getTableHeader().setDefaultRenderer(axe(new Color(34, 69, 112)));
        DefaultTableCellRenderer valeurs = new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable grille, Object valeur,
                    boolean selection, boolean focus, int ligne, int colonne) {
                boolean boucle = grille.convertColumnIndexToModel(colonne) == grille.convertRowIndexToModel(ligne) + 1
                        && Integer.valueOf(1).equals(valeur);
                setBackground(null);
                setForeground(null);
                super.getTableCellRendererComponent(grille, valeur, selection, focus, ligne, colonne);
                if (verrou.isSelected() && colonne == ligne + 1) {
                    setBackground(new Color(218, 225, 233));
                } else if (boucle) {
                    setBackground(new Color(255, 165, 0));
                    setForeground(Color.BLACK);
                }
                return this;
            }
        };
        valeurs.setHorizontalAlignment(SwingConstants.CENTER);
        table.setDefaultRenderer(Object.class, valeurs);
        // La matrice et le dessin partagent la partie gauche, les poids et le calcul la droite.
        JSplitPane gauche = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(table), vue);
        gauche.setDividerLocation(226);
        centre.add(gauche);
        arcs.setRowHeight(28);
        arcs.setShowGrid(true);
        arcs.setGridColor(table.getGridColor());
        arcs.getTableHeader().setReorderingAllowed(false);
        arcs.putClientProperty("terminateEditOnFocusLost", true);
        poids.addTableModelListener(e -> invalider());
        JPanel choix = new JPanel();
        choix.add(depart);
        choix.add(new JLabel("vers"));
        choix.add(arrivee);
        choix.add(calculer);
        details.setEditable(false);
        details.setLineWrap(true);
        details.setWrapStyleWord(true);
        details.setMargin(new Insets(8,8,8,8));
        JPanel trajet = new JPanel(new BorderLayout());
        trajet.setBorder(BorderFactory.createTitledBorder("Plus court chemin"));
        trajet.add(choix, BorderLayout.NORTH);
        trajet.add(new JScrollPane(details));
        JSplitPane droite = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(arcs), trajet);
        droite.setDividerLocation(260);
        droite.setPreferredSize(new Dimension(340, 500));
        add(droite, BorderLayout.EAST);
        JPanel bas = new JPanel();
        bas.add(voir);
        bas.add(sauver);
        bas.add(new JLabel("TP de Jonathan, Marlène et "));
        voir.setEnabled(false);
        sauver.setEnabled(false);
        calculer.setEnabled(false);
        depart.addActionListener(e -> details.setText(""));
        arrivee.addActionListener(e -> details.setText(""));
        voir.addActionListener(e -> afficher(false));
        calculer.addActionListener(e -> afficher(true));
        sauver.addActionListener(e -> sauvegarder());
        add(haut,BorderLayout.NORTH);
        add(centre);
        add(bas,BorderLayout.SOUTH);
        invalider();
        setSize(1080, 800);
        Rectangle ecran = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setSize(Math.min(getWidth(), ecran.width), Math.min(getHeight(), ecran.height));
        setLocationRelativeTo(null);
    }
    private static javax.swing.table.TableCellRenderer axe(Color fond) {
        JLabel etiquette = new JLabel("", SwingConstants.CENTER);
        etiquette.setOpaque(true);
        etiquette.setForeground(Color.WHITE);
        etiquette.setBackground(fond);
        etiquette.setFont(etiquette.getFont().deriveFont(Font.BOLD));
        etiquette.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, Color.WHITE));
        return (grille, valeur, selection, focus, ligne, colonne) -> {
            etiquette.setText(String.valueOf(valeur));
            return etiquette;
        };
    }

    // La première colonne contient les noms des sommets, d'où le décalage de 1.
    private void creerMatrice() {
        try { nombre.commitEdit(); }
        catch (java.text.ParseException ex) {
            JOptionPane.showMessageDialog(this,"Saisissez un entier entre 1 et 30.");
            return;
        }
        if (table.getRowCount()>0 && JOptionPane.showConfirmDialog(this,
                "Remplacer la matrice actuelle par une matrice de zéros ?",
                "Nouvelle matrice",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION) return;
        int n = (Integer) nombre.getValue();
        terminerSaisie();
        poids.setRowCount(0);
        invalider();
        depart.removeAllItems();
        arrivee.removeAllItems();
        Object[][] cellules = new Object[n][n+1];
        String[] titres = new String[n+1];
        titres[0] = "De / Vers";
        for (int i=0;i<n;i++) {
            titres[i+1] = Parcours.nom(i);
            depart.addItem(titres[i+1]);
            arrivee.addItem(titres[i+1]);
            Arrays.fill(cellules[i],0);
            cellules[i][0] = titres[i+1];
        }
        table.setModel(new DefaultTableModel(cellules,titres) {
            @Override public boolean isCellEditable(int r,int c) { return c>0 && (!verrou.isSelected() || c!=r+1); }
        });
        arrivee.setSelectedIndex(n-1);
        calculer.setEnabled(true);
        table.getModel().addTableModelListener(e -> synchroniser());
        table.setDefaultEditor(Object.class,new DefaultCellEditor(new JComboBox<Integer>(new Integer[]{0,1})));
        table.getColumnModel().getColumn(0).setCellRenderer(axe(new Color(15, 105, 96)));
        for (int i=1;i<=n;i++) table.getColumnModel().getColumn(i).setPreferredWidth(36);
        voir.setEnabled(true);
        sauver.setEnabled(true);
    }
    private void terminerSaisie() {
        if (arcs.isEditing()) arcs.getCellEditor().stopCellEditing();
        if (table.isEditing()) table.getCellEditor().stopCellEditing();
    }

    // Le verrou agit sur les boucles uniquement. Les deux sens d'un arc restent indépendants.
    private void changerVerrou() {
        terminerSaisie();
        if (verrou.isSelected()) {
            boolean confirme = false;
            for (int i=0; i<table.getRowCount(); i++) {
                if (Integer.valueOf(1).equals(table.getValueAt(i,i+1))) {
                    if (!confirme && JOptionPane.showConfirmDialog(this,
                            "Supprimer toutes les boucles et leurs poids ?", "Verrouiller la diagonale",
                            JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
                        verrou.setSelected(false);
                        return;
                    }
                    confirme = true;
                    table.setValueAt(0,i,i+1);
                }
            }
        }
        table.repaint();
    }

    private String libelle(int i, int j) {
        return Parcours.nom(i) + " → " + Parcours.nom(j);
    }

    // Conserver chaque poids par nom d'arc même si une ligne disparaît ou change de position.
    private void synchroniser() {
        if (arcs.isEditing()) arcs.getCellEditor().stopCellEditing();
        Map<String,Object> anciens = new LinkedHashMap<>();
        for (int r=0; r<poids.getRowCount(); r++)
            anciens.put((String)poids.getValueAt(r,0), poids.getValueAt(r,1));
        poids.setRowCount(0);
        for (int i=0; i<table.getRowCount(); i++) {
            for (int j=0; j<table.getRowCount(); j++) {
                if (Integer.valueOf(1).equals(table.getValueAt(i,j+1))) {
                    String arc = libelle(i,j);
                    poids.addRow(new Object[]{arc, anciens.getOrDefault(arc,"")});
                }
            }
        }
        invalider();
    }

    // null représente l'absence d'arc. Un poids nul reste une valeur valide.
    private BigDecimal[][] lirePoids() {
        terminerSaisie();
        int n = table.getRowCount();
        BigDecimal[][] couts = new BigDecimal[n][n];
        int r = 0;
        for (int i=0; i<n; i++) {
            for (int j=0; j<n; j++) {
                if (!Integer.valueOf(1).equals(table.getValueAt(i,j+1))) continue;
                String saisie = String.valueOf(poids.getValueAt(r,1)).trim().replace(',', '.');
                if (!saisie.matches("[+-]?([0-9]{1,15}([.][0-9]{0,8})?|[.][0-9]{1,8})")) {
                    arcs.changeSelection(r,1,false,false);
                    arcs.scrollRectToVisible(arcs.getCellRect(r,1,true));
                    details.setText("Saisis un poids pour " + libelle(i,j)
                            + " (15 chiffres entiers et 8 décimales maximum).");
                    return null;
                }
                couts[i][j] = new BigDecimal(saisie);
                r++;
            }
        }
        return couts;
    }

    private void afficher(boolean avecChemin) {
        BigDecimal[][] couts = lirePoids();
        if (couts == null) return;
        vue.setViewportView(new Dessin(couts));
        if (avecChemin) {
            details.setText(Parcours.calculer(couts, depart.getSelectedIndex(), arrivee.getSelectedIndex()));
            details.setCaretPosition(0);
        }
    }

    private int[][] lireMatrice() {
        if (table.isEditing()) table.getCellEditor().stopCellEditing();
        int n = table.getRowCount();
        int[][] valeurs = new int[n][n];
        for (int i=0;i<n;i++)
            for (int j=0;j<n;j++) valeurs[i][j] = (Integer)table.getValueAt(i,j+1);
        return valeurs;
    }
    private void sauvegarder() {
        BigDecimal[][] couts = lirePoids();
        if (couts == null) return;
        boolean sansBoucles = verrou.isSelected();
        JTextField nom = new JTextField("Mon graphe");
        JTextField url = new JTextField("jdbc:mysql://127.0.0.1:3306/tp_graphe");
        JTextField utilisateur = new JTextField("root");
        JPasswordField mot = new JPasswordField();
        Object[] champs = {"Nom du graphe",nom,"Adresse JDBC",url,"Utilisateur MySQL",utilisateur,"Mot de passe",mot};
        if (JOptionPane.showConfirmDialog(this,champs,"Sauvegarde MySQL",
                JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION) return;
        String titre = nom.getText().trim();
        if (titre.isEmpty() || titre.length()>100) {
            JOptionPane.showMessageDialog(this,"Le nom doit contenir entre 1 et 100 caractères.");
            return;
        }
        int[][] valeurs = lireMatrice();
        String adresse = url.getText().trim(), compte = utilisateur.getText().trim();
        char[] secret = mot.getPassword();
        sauver.setEnabled(false);
        // Le traitement JDBC s'exécute hors du fil graphique sur une copie des données.
        new SwingWorker<Void,Void>() {
            @Override protected Void doInBackground() throws SQLException {
                StringBuilder texte = new StringBuilder();
                for (int[] ligne : valeurs) {
                    if (texte.length()>0) texte.append('\n');
                    for (int bit : ligne) texte.append(bit);
                }
                StringBuilder liste = new StringBuilder();
                for (int i=0; i<couts.length; i++)
                    for (int j=0; j<couts.length; j++)
                        if (couts[i][j]!=null)
                            liste.append(libelle(i,j)).append(" = ").append(couts[i][j].toPlainString()).append('\n');
                try (Connection c = DriverManager.getConnection(adresse,compte,new String(secret));
                     PreparedStatement p = c.prepareStatement("INSERT INTO graphes(nom,nb_noeuds,matrice,poids,verrou_boucles) VALUES (?,?,?,?,?)")) {
                    p.setString(1,titre);
                    p.setInt(2,valeurs.length);
                    p.setString(3,texte.toString());
                    p.setString(4,liste.toString());
                    p.setBoolean(5,sansBoucles);
                    p.executeUpdate();
                } finally { Arrays.fill(secret,'\0'); }
                return null;
            }
            @Override protected void done() {
                sauver.setEnabled(true);
                try {
                    get();
                    JOptionPane.showMessageDialog(Atelier.this,"Graphe enregistré : "+titre);
                } catch (Exception ex) {
                    Throwable cause = ex.getCause()==null ? ex : ex.getCause();
                    JOptionPane.showMessageDialog(Atelier.this,cause.getMessage(),"Échec de la sauvegarde",JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }
    public static void main(String[] args) throws Exception {
        for (UIManager.LookAndFeelInfo style : UIManager.getInstalledLookAndFeels())
            if ("Nimbus".equals(style.getName())) { UIManager.setLookAndFeel(style.getClassName()); break; }
        SwingUtilities.invokeLater(() -> new Atelier().setVisible(true));
    }
}

