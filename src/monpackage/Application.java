package monpackage;
import java.awt.*;
import java.awt.event.*;

public class Application  extends Frame implements ActionListener {

    private static final Color BLEU       = new Color(27, 63, 148);
    private static final Color BLEU_CLAIR = new Color(225, 233, 250);
    private static final Color VERT       = new Color(20, 130, 90);
    private static final Color VERT_CLAIR = new Color(220, 245, 235);
    private static final Color ROUGE      = new Color(180, 50, 50);

    private final GestionHopital gestion;
    private MenuItem miNouveauPatient, miModifierPatient, miSupprimerPatient, miRechercherPatient;
    private MenuItem miNouveauMedecin, miModifierMedecin, miSupprimerMedecin, miRechercherMedecin;
    private MenuItem miQuitter, miAPropos;

    private java.awt.List listePatients, listeMedecins;
    private TextArea zoneInfo;
    private Label labelStatut;
    private Object selectionne;
    private boolean estPatientSelectionne;

    public Application() {
        super("Gestion Hopital");
        gestion = GestionHopital.getInstance();

        construireMenus();
        construireInterface();

        if (!gestion.chargerDepuisBD()) {
            afficherPopup("Attention : chargement MySQL impossible, mode memoire.");
        }
        rafraichirListes();

        setSize(950, 620);
        Dimension d = Toolkit.getDefaultToolkit().getScreenSize();
        setLocation((d.width - getWidth()) / 2, (d.height - getHeight()) / 2);

        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                ConnexionBD.fermer();
                System.exit(0);
            }
        });
        setVisible(true);
    }

    // ─── Menus ────────────────────────────────────────────────
    private void construireMenus() {
        MenuBar barre = new MenuBar();

        Menu mPatient = new Menu("Patient");
        miNouveauPatient     = new MenuItem("Nouveau patient", new MenuShortcut(KeyEvent.VK_N));
        miModifierPatient    = new MenuItem("Modifier le patient");
        miSupprimerPatient   = new MenuItem("Supprimer le patient");
        miRechercherPatient  = new MenuItem("Rechercher un patient", new MenuShortcut(KeyEvent.VK_F));
        miNouveauPatient.addActionListener(this);
        miModifierPatient.addActionListener(this);
        miSupprimerPatient.addActionListener(this);
        miRechercherPatient.addActionListener(this);
        mPatient.add(miNouveauPatient);
        mPatient.add(miModifierPatient);
        mPatient.add(miSupprimerPatient);
        mPatient.addSeparator();
        mPatient.add(miRechercherPatient);

        Menu mMedecin = new Menu("Medecin");
        miNouveauMedecin    = new MenuItem("Nouveau medecin", new MenuShortcut(KeyEvent.VK_M));
        miModifierMedecin   = new MenuItem("Modifier le medecin");
        miSupprimerMedecin  = new MenuItem("Supprimer le medecin");
        miRechercherMedecin = new MenuItem("Rechercher un medecin");
        miNouveauMedecin.addActionListener(this);
        miModifierMedecin.addActionListener(this);
        miSupprimerMedecin.addActionListener(this);
        miRechercherMedecin.addActionListener(this);
        mMedecin.add(miNouveauMedecin);
        mMedecin.add(miModifierMedecin);
        mMedecin.add(miSupprimerMedecin);
        mMedecin.addSeparator();
        mMedecin.add(miRechercherMedecin);

        Menu mFichier = new Menu("Fichier");
        miQuitter = new MenuItem("Quitter");
        miQuitter.addActionListener(this);
        mFichier.add(miQuitter);

        Menu mAide = new Menu("Aide");
        miAPropos = new MenuItem("A propos...");
        miAPropos.addActionListener(this);
        mAide.add(miAPropos);

        barre.add(mPatient);
        barre.add(mMedecin);
        barre.add(mFichier);
        barre.add(mAide);
        setMenuBar(barre);
    }

    // ─── Interface generale ─────────────────────────────────────
    private void construireInterface() {
        setLayout(new BorderLayout(5, 5));

        Panel gauche = new Panel(new GridLayout(2, 1, 0, 5));

        Panel pPatients = new Panel(new BorderLayout());
        pPatients.setBackground(BLEU_CLAIR);
        Label titrePatients = new Label("  Patients", Label.LEFT);
        titrePatients.setFont(new Font("SansSerif", Font.BOLD, 14));
        titrePatients.setBackground(BLEU);
        titrePatients.setForeground(Color.WHITE);
        listePatients = new java.awt.List(10, false);
        listePatients.setFont(new Font("Monospaced", Font.PLAIN, 12));
        listePatients.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) selectionnerPatient();
        });
        pPatients.add(titrePatients, BorderLayout.NORTH);
        pPatients.add(listePatients, BorderLayout.CENTER);

        Panel pMedecins = new Panel(new BorderLayout());
        pMedecins.setBackground(VERT_CLAIR);
        Label titreMedecins = new Label("  Medecins", Label.LEFT);
        titreMedecins.setFont(new Font("SansSerif", Font.BOLD, 14));
        titreMedecins.setBackground(VERT);
        titreMedecins.setForeground(Color.WHITE);
        listeMedecins = new java.awt.List(10, false);
        listeMedecins.setFont(new Font("Monospaced", Font.PLAIN, 12));
        listeMedecins.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) selectionnerMedecin();
        });
        pMedecins.add(titreMedecins, BorderLayout.NORTH);
        pMedecins.add(listeMedecins, BorderLayout.CENTER);

        gauche.add(pPatients);
        gauche.add(pMedecins);

        zoneInfo = new TextArea("", 20, 55, TextArea.SCROLLBARS_VERTICAL_ONLY);
        zoneInfo.setFont(new Font("Monospaced", Font.PLAIN, 13));
        zoneInfo.setEditable(false);

        Panel bandeau = new Panel(new BorderLayout());
        bandeau.setBackground(BLEU);
        labelStatut = new Label("", Label.LEFT);
        labelStatut.setForeground(Color.WHITE);
        bandeau.add(labelStatut, BorderLayout.CENTER);

        add(gauche, BorderLayout.WEST);
        add(zoneInfo, BorderLayout.CENTER);
        add(bandeau, BorderLayout.SOUTH);
    }

    // ─── Rafraichissement ───────────────────────────────────────
    private void rafraichirListes() {
        listePatients.removeAll();
        for (Patient p : gestion.getPatients()) listePatients.add(p.getId() + "  " + p.getNom());
        listeMedecins.removeAll();
        for (Medecin m : gestion.getMedecins()) listeMedecins.add(m.getId() + "  " + m.getNom());
        mettreAJourStatut();
    }

    private void mettreAJourStatut() {
        labelStatut.setText("  " + gestion.getPatients().size() + " patient(s)  |  "
            + gestion.getMedecins().size() + " medecin(s)");
    }

    private void selectionnerPatient() {
        String sel = listePatients.getSelectedItem();
        if (sel == null) return;
        String id = sel.trim().split("\\s+")[0];
        Patient p = gestion.rechercherPatient(id);
        selectionne = p;
        estPatientSelectionne = true;
        afficherInfoPatient(p);
    }

    private void selectionnerMedecin() {
        String sel = listeMedecins.getSelectedItem();
        if (sel == null) return;
        String id = sel.trim().split("\\s+")[0];
        Medecin m = gestion.rechercherMedecin(id);
        selectionne = m;
        estPatientSelectionne = false;
        afficherInfoMedecin(m);
    }

    private void afficherInfoPatient(Patient p) {
        if (p == null) { zoneInfo.setText(""); return; }
        StringBuilder sb = new StringBuilder();
        sb.append("===== FICHE PATIENT =====\n\n");
        sb.append("Id       : ").append(p.getId()).append("\n");
        sb.append("Nom      : ").append(p.getNom()).append("\n");
        sb.append("Age      : ").append(p.getAge()).append(" ans\n");
        sb.append("Maladie  : ").append(p.getMaladie()).append("\n");
        Medecin med = (p.getMedecinId() == null || p.getMedecinId().isEmpty())
            ? null : gestion.rechercherMedecin(p.getMedecinId());
        sb.append("Medecin traitant : ").append(med != null ? med.getNom() + " (" + med.getSpecialite() + ")" : "aucun").append("\n");
        zoneInfo.setText(sb.toString());
    }

    private void afficherInfoMedecin(Medecin m) {
        if (m == null) { zoneInfo.setText(""); return; }
        StringBuilder sb = new StringBuilder();
        sb.append("===== FICHE MEDECIN =====\n\n");
        sb.append("Id          : ").append(m.getId()).append("\n");
        sb.append("Nom         : ").append(m.getNom()).append("\n");
        sb.append("Age         : ").append(m.getAge()).append(" ans\n");
        sb.append("Specialite  : ").append(m.getSpecialite()).append("\n\n");
        sb.append("Patients suivis :\n");
        java.util.List<Patient> patients = gestion.getPatientsDuMedecin(m.getId());
        if (patients.isEmpty()) {
            sb.append("  (aucun)\n");
        } else {
            for (Patient p : patients) {
                sb.append("  - ").append(p.getNom()).append(" (").append(p.getMaladie()).append(")\n");
            }
        }
        zoneInfo.setText(sb.toString());
    }


    // ─── Dialogue : nouveau patient ───────────────────────────────
    private void creerNouveauPatient() {
        Dialog dlg = new Dialog(this, "Nouveau patient", true);
        dlg.setLayout(new GridLayout(6, 2, 8, 8));
        dlg.add(new Label("Id :"));       TextField tfId  = new TextField(10); dlg.add(tfId);
        dlg.add(new Label("Nom :"));      TextField tfNom = new TextField(15); dlg.add(tfNom);
        dlg.add(new Label("Age :"));      TextField tfAge = new TextField("0"); dlg.add(tfAge);
        dlg.add(new Label("Maladie :"));  TextField tfMal = new TextField(15); dlg.add(tfMal);
        dlg.add(new Label("Medecin traitant :"));
        Choice choixMedecin = new Choice();
        choixMedecin.add("(aucun)");
        for (Medecin m : gestion.getMedecins()) choixMedecin.add(m.getId() + " - " + m.getNom());
        dlg.add(choixMedecin);
        Button btnV = creerBouton("Valider", VERT);
        Button btnA = creerBouton("Annuler", ROUGE);
        dlg.add(btnV); dlg.add(btnA);

        btnV.addActionListener(ev -> {
            try {
                String id = tfId.getText().trim();
                if (id.isEmpty() || tfNom.getText().trim().isEmpty()) {
                    afficherPopup("Id et nom obligatoires."); return;
                }
                String medSel = choixMedecin.getSelectedItem();
                String medecinId = medSel.equals("(aucun)") ? "" : medSel.split(" - ")[0];
                Patient p = new Patient(id, tfNom.getText().trim(),
                    Integer.parseInt(tfAge.getText().trim()), tfMal.getText().trim(), medecinId);
                if (gestion.ajouterPatient(p)) {
                    rafraichirListes(); dlg.dispose();
                    afficherPopup("Patient ajoute avec succes.");
                } else afficherPopup("Un patient avec cet id existe deja.");
            } catch (NumberFormatException ex) {
                afficherPopup("L'age doit etre un nombre entier.");
            } catch (IllegalArgumentException ex) {
                afficherPopup(ex.getMessage());
            }
        });
        btnA.addActionListener(ev -> dlg.dispose());
        dlg.pack(); dlg.setLocationRelativeTo(this); dlg.setVisible(true);
        
        	
        }
    // ─── Dialogue : nouveau medecin ───────────────────────────────
    private void creerNouveauMedecin() {
        Dialog dlg = new Dialog(this, "Nouveau medecin", true);
        dlg.setLayout(new GridLayout(5, 2, 8, 8));
        dlg.add(new Label("Id :"));          TextField tfId  = new TextField(10); dlg.add(tfId);
        dlg.add(new Label("Nom :"));         TextField tfNom = new TextField(15); dlg.add(tfNom);
        dlg.add(new Label("Age :"));         TextField tfAge = new TextField("0"); dlg.add(tfAge);
        dlg.add(new Label("Specialite :"));  TextField tfSpe = new TextField(15); dlg.add(tfSpe);
        Button btnV = creerBouton("Valider", VERT);
        Button btnA = creerBouton("Annuler", ROUGE);
        dlg.add(btnV); dlg.add(btnA);

        btnV.addActionListener(ev -> {
            try {
                String id = tfId.getText().trim();
                if (id.isEmpty() || tfNom.getText().trim().isEmpty()) {
                    afficherPopup("Id et nom obligatoires."); return;
                }
                Medecin m = new Medecin(id, tfNom.getText().trim(),
                    Integer.parseInt (tfAge.getText().trim()), tfSpe.getText().trim());
                if (gestion.ajouterMedecin(m)) {
                    rafraichirListes(); dlg.dispose();
                    afficherPopup("Medecin ajoute avec succes.");
                } else afficherPopup("Un medecin avec cet id existe deja.");
            } catch (NumberFormatException ex) { afficherPopup("Age invalide."); }
        });
        btnA.addActionListener(ev -> dlg.dispose());
        dlg.pack(); dlg.setLocationRelativeTo(this); dlg.setVisible(true);
    }

    // ─── Dialogue : modifier patient ──────────────────────────────
    private void modifierPatientDialog() {
        if (!(selectionne instanceof Patient) || !estPatientSelectionne) { afficherPopup("Selectionnez un patient."); return; }
        Patient p = (Patient) selectionne;
        Dialog dlg = new Dialog(this, "Modifier patient " + p.getId(), true);
        dlg.setLayout(new GridLayout(5, 2, 8, 8));
        dlg.add(new Label("Nom :"));     TextField tfNom = new TextField(p.getNom(), 15);            dlg.add(tfNom);
        dlg.add(new Label("Age :"));     TextField tfAge = new TextField(String.valueOf(p.getAge())); dlg.add(tfAge);
        dlg.add(new Label("Maladie :")); TextField tfMal = new TextField(p.getMaladie(), 15);          dlg.add(tfMal);
        dlg.add(new Label("Medecin traitant :"));
        Choice choixMedecin = new Choice();
        choixMedecin.add("(aucun)");
        int indexSelection = 0, i = 1;
        for (Medecin m : gestion.getMedecins()) {
            choixMedecin.add(m.getId() + " - " + m.getNom());
            if (m.getId().equals(p.getMedecinId())) indexSelection = i;
            i++;
        }
        choixMedecin.select(indexSelection);
        dlg.add(choixMedecin);
        Button btnV = creerBouton("Valider", VERT);
        Button btnA = creerBouton("Annuler", ROUGE);
        dlg.add(btnV); dlg.add(btnA);

        btnV.addActionListener(ev -> {
            try {
                String medSel = choixMedecin.getSelectedItem();
                String medecinId = medSel.equals("(aucun)") ? "" : medSel.split(" - ")[0];
                gestion.modifierPatient(p.getId(), tfNom.getText().trim(),
                    Integer.parseInt(tfAge.getText().trim()), tfMal.getText().trim(), medecinId);
                rafraichirListes(); selectionnerPatient(); dlg.dispose();
                afficherPopup("Patient modifie avec succes.");
            } catch (NumberFormatException ex) {
                afficherPopup("L'age doit etre un nombre entier.");
            } catch (IllegalArgumentException ex) {
                afficherPopup(ex.getMessage());
            }
        });
        btnA.addActionListener(ev -> dlg.dispose());
        dlg.pack(); dlg.setLocationRelativeTo(this); dlg.setVisible(true);
    }



    // ─── Dialogue : modifier medecin ──────────────────────────────
    private void modifierMedecinDialog() {
        if (!(selectionne instanceof Medecin) || estPatientSelectionne) { afficherPopup("Selectionnez un medecin."); return; }
        Medecin m = (Medecin) selectionne;
        Dialog dlg = new Dialog(this, "Modifier medecin " + m.getId(), true);
        dlg.setLayout(new GridLayout(4, 2, 8, 8));
        dlg.add(new Label("Nom :"));        TextField tfNom = new TextField(m.getNom(), 15);            dlg.add(tfNom);
        dlg.add(new Label("Age :"));        TextField tfAge = new TextField(String.valueOf(m.getAge())); dlg.add(tfAge);
        dlg.add(new Label("Specialite :")); TextField tfSpe = new TextField(m.getSpecialite(), 15);       dlg.add(tfSpe);
        Button btnV = creerBouton("Valider", VERT);
        Button btnA = creerBouton("Annuler", ROUGE);
        dlg.add(btnV); dlg.add(btnA);

        btnV.addActionListener(ev -> {
            try {
                gestion.modifierMedecin(m.getId(), tfNom.getText().trim(),
                    Integer.parseInt(tfAge.getText().trim()), tfSpe.getText().trim());
                rafraichirListes(); selectionnerMedecin(); dlg.dispose();
                afficherPopup("Medecin modifie avec succes.");
            } catch (NumberFormatException ex) { afficherPopup("Age invalide."); }
        });
        btnA.addActionListener(ev -> dlg.dispose());
        dlg.pack(); dlg.setLocationRelativeTo(this); dlg.setVisible(true);
    }

    // ─── Suppression ────────────────────────────────────────────
    private void supprimerPatientSelectionne() {
        if (!(selectionne instanceof Patient) || !estPatientSelectionne) { afficherPopup("Selectionnez un patient."); return; }
        gestion.supprimerPatient(((Patient) selectionne).getId());
        selectionne = null; zoneInfo.setText(""); rafraichirListes();
        afficherPopup("Patient supprime.");
    }

    private void supprimerMedecinSelectionne() {
        if (!(selectionne instanceof Medecin) || estPatientSelectionne) { afficherPopup("Selectionnez un medecin."); return; }
        gestion.supprimerMedecin(((Medecin) selectionne).getId());
        selectionne = null; zoneInfo.setText(""); rafraichirListes();
        afficherPopup("Medecin supprime.");
    }

    // ─── Recherche ──────────────────────────────────────────────
    private void rechercherPatientDialog() {
        String terme = demanderTexte("Rechercher un patient", "Id ou nom du patient :");
        if (terme == null || terme.trim().isEmpty()) return;
        terme = terme.trim();

        Patient parId = gestion.rechercherPatient(terme);
        StringBuilder sb = new StringBuilder();
        boolean trouve = false;

        if (parId != null) {
            sb.append(parId.getId()).append("  ").append(parId.getNom())
              .append("  (").append(parId.getMaladie()).append(")\n");
            trouve = true;
        } else {
            for (Patient p : gestion.getPatients()) {
                if (p.getNom().toLowerCase().contains(terme.toLowerCase())) {
                    sb.append(p.getId()).append("  ").append(p.getNom())
                      .append("  (").append(p.getMaladie()).append(")\n");
                    trouve = true;
                }
            }
        }
        afficherPopup(trouve ? "Resultats :\n\n" + sb : "Aucun patient trouve pour : " + terme);
    }

    private void rechercherMedecinDialog() {
        String terme = demanderTexte("Rechercher un medecin", "Id ou nom du medecin :");
        if (terme == null || terme.trim().isEmpty()) return;
        terme = terme.trim();

        Medecin parId = gestion.rechercherMedecin(terme);
        StringBuilder sb = new StringBuilder();
        boolean trouve = false;

        if (parId != null) {
            sb.append(parId.getId()).append("  ").append(parId.getNom())
              .append("  (").append(parId.getSpecialite()).append(")\n");
            trouve = true;
        } else {
            for (Medecin m : gestion.getMedecins()) {
                if (m.getNom().toLowerCase().contains(terme.toLowerCase())) {
                    sb.append(m.getId()).append("  ").append(m.getNom())
                      .append("  (").append(m.getSpecialite()).append(")\n");
                    trouve = true;
                }
            }
        }
        afficherPopup(trouve ? "Resultats :\n\n" + sb : "Aucun medecin trouve pour : " + terme);
    }

    // ─── Utilitaires d'interface ───────────────────────────────────
    private Button creerBouton(String texte, Color couleur) {
        Button btn = new Button(texte);
        btn.setBackground(couleur);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 11));
        return btn;
    }

    private String demanderTexte(String titre, String question) {
        final String[] resultat = {null};
        Dialog dlg = new Dialog(this, titre, true);
        dlg.setLayout(new GridLayout(2, 2, 8, 8));
        dlg.add(new Label(question));
        TextField tf = new TextField(15);
        dlg.add(tf);
        Button btnOk = creerBouton("OK", VERT);
        Button btnA  = creerBouton("Annuler", ROUGE);
        dlg.add(btnOk); dlg.add(btnA);
        btnOk.addActionListener(ev -> { resultat[0] = tf.getText(); dlg.dispose(); });
        btnA.addActionListener(ev -> dlg.dispose());
        dlg.pack(); dlg.setLocationRelativeTo(this); dlg.setVisible(true);
        return resultat[0];
    }

    private void afficherPopup(String message) {
        Dialog dlg = new Dialog(this, "Info", true);
        dlg.setLayout(new BorderLayout(10, 10));
        TextArea zone = new TextArea(message, 6, 45, TextArea.SCROLLBARS_VERTICAL_ONLY);
        zone.setEditable(false);
        dlg.add(zone, BorderLayout.CENTER);
        Button btn = creerBouton("OK", BLEU);
        btn.addActionListener(e -> dlg.dispose());
        Panel p = new Panel(); p.add(btn);
        dlg.add(p, BorderLayout.SOUTH);
        dlg.pack(); dlg.setLocationRelativeTo(this); dlg.setVisible(true);
    }

    // ─── Gestion des clics de menu ──────────────────────────────
    @Override
    public void actionPerformed(ActionEvent e) {
        Object src = e.getSource();
        if (src == miNouveauPatient) creerNouveauPatient();
        else if (src == miModifierPatient) modifierPatientDialog();
        else if (src == miSupprimerPatient) supprimerPatientSelectionne();
        else if (src == miRechercherPatient) rechercherPatientDialog();
        else if (src == miNouveauMedecin) creerNouveauMedecin();
        else if (src == miModifierMedecin) modifierMedecinDialog();
        else if (src == miSupprimerMedecin) supprimerMedecinSelectionne();
        else if (src == miRechercherMedecin) rechercherMedecinDialog();
        else if (src == miQuitter) { ConnexionBD.fermer(); System.exit(0); }
        else if (src == miAPropos) afficherPopup("Gestion Hopital — Application Java AWT + JDBC");
    }

    public static void main(String[] args) {
        new Application();
    }
}