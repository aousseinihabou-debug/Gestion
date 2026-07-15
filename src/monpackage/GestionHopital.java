package monpackage;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class GestionHopital {
    private static GestionHopital instance;
    public static GestionHopital getInstance() {
        if (instance == null) instance = new GestionHopital();
        return instance;
    }

    private ArrayList<Patient> patients;
    private ArrayList<Medecin> medecins;

    private final PatientDAO patientDAO = new PatientDAO();
    private final MedecinDAO medecinDAO = new MedecinDAO();

    public GestionHopital() {
        patients = new ArrayList<>();
        medecins = new ArrayList<>();
    }

    public List<Patient> getPatients() { return patients; }
    public List<Medecin> getMedecins() { return medecins; }

    public boolean chargerDepuisBD() {
        try {
            patients = new ArrayList<>(patientDAO.tousLesPatients());
            medecins = new ArrayList<>(medecinDAO.tousLesMedecins());
            return true;
        } catch (SQLException e) {
            System.err.println("[BD] echec chargement : " + e.getMessage());
            return false;
        }
    }

    public Patient rechercherPatient(String id) {
        for (Patient p : patients) if (p.getId().equals(id)) return p;
        return null;
    }

    public Medecin rechercherMedecin(String id) {
        for (Medecin m : medecins) if (m.getId().equals(id)) return m;
        return null;
    }

public boolean ajouterPatient(Patient p) {
    if (rechercherPatient(p.getId()) != null) return false;
    patients.add(p);
    try { patientDAO.inserer(p); }
    catch (SQLException e) { System.err.println("[BD] echec insertion patient : " + e.getMessage()); }
    return true;
}


    public boolean ajouterMedecin(Medecin m) {
        if (rechercherMedecin(m.getId()) != null) return false;
        medecins.add(m);
        try { medecinDAO.inserer(m); }
        catch (SQLException e) { System.err.println("[BD] echec insertion medecin : " + e.getMessage()); }
        return true;
    }

    public boolean supprimerPatient(String id) {
        Patient p = rechercherPatient(id);
        if (p == null) return false;
        patients.remove(p);
        try { patientDAO.supprimer(id); }
        catch (SQLException e) { System.err.println("[BD] echec suppression patient : " + e.getMessage()); }
        return true;
    }

    public boolean supprimerMedecin(String id) {
        Medecin m = rechercherMedecin(id);
        if (m == null) return false;
        medecins.remove(m);
        try { medecinDAO.supprimer(id); }
        catch (SQLException e) { System.err.println("[BD] echec suppression medecin : " + e.getMessage()); }
        return true;
    }

    public boolean modifierPatient(String id, String nom, int age, String maladie, String medecinId) {
        Patient p = rechercherPatient(id);
        if (p == null) return false;
        p.setNom(nom); p.setAge(age); p.setMaladie(maladie); p.setMedecinId(medecinId);
        try { patientDAO.mettreAJour(p); }
        catch (SQLException e) { System.err.println("[BD] echec maj patient : " + e.getMessage()); }
        return true;
    }
    public boolean modifierMedecin(String id, String nom, int age, String specialite) {
        Medecin m = rechercherMedecin(id);
        if (m == null) return false;
        m.setNom(nom); m.setAge(age); m.setSpecialite(specialite);
        try { medecinDAO.mettreAJour(m); }
        catch (SQLException e) { System.err.println("[BD] echec maj medecin : " + e.getMessage()); }
        return true;
    }
 // Retourne tous les patients suivis par un medecin donne
    public List<Patient> getPatientsDuMedecin(String medecinId) {
        List<Patient> resultat = new ArrayList<>();
        for (Patient p : patients) {
            if (medecinId.equals(p.getMedecinId())) resultat.add(p);
        }
        return resultat;
        
        	
        }
    
    	
    }