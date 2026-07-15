package monpackage;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import java.sql.SQLException;

public class PatientDAO {

    public void inserer(Patient p) throws SQLException {
        String sql = "INSERT INTO patients (id, nom, age, maladie, medecin_id) VALUES (?, ?, ?, ?, ?)";
        try (Connection c = ConnexionBD.getConnexion();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getId());
            ps.setString(2, p.getNom());
            ps.setInt(3, p.getAge());
            ps.setString(4, p.getMaladie());
            ps.setString(5, p.getMedecinId());
            ps.executeUpdate();
        }
    }

    public List<Patient> tousLesPatients() throws SQLException {
        List<Patient> liste = new ArrayList<>();
        String sql = "SELECT * FROM patients ORDER BY nom";
        try (Connection c = ConnexionBD.getConnexion();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                liste.add(new Patient(rs.getString("id"), rs.getString("nom"),
                    rs.getInt("age"), rs.getString("maladie"), rs.getString("medecin_id")));
            }
        }
        return liste;
    }

    public void mettreAJour(Patient p) throws SQLException {
        String sql = "UPDATE patients SET nom=?, age=?, maladie=?, medecin_id=? WHERE id=?";
        try (Connection c = ConnexionBD.getConnexion();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getNom());
            ps.setInt(2, p.getAge());
            ps.setString(3, p.getMaladie());
            ps.setString(4, p.getMedecinId());
            ps.setString(5, p.getId());
            ps.executeUpdate();
        }
    }

    public boolean supprimer(String id) throws SQLException {
        String sql = "DELETE FROM patients WHERE id=?";
        try (Connection c = ConnexionBD.getConnexion();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, id);
            return ps.executeUpdate() > 0;
        }
    }
    
    
    	
    }