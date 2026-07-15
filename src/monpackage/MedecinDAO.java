package monpackage;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MedecinDAO {
	public void inserer(Medecin m) throws SQLException {
        String sql = "INSERT INTO medecins (id, nom, age, specialite) VALUES (?, ?, ?, ?)";
        try (Connection c = ConnexionBD.getConnexion();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, m.getId());
            ps.setString(2, m.getNom());
            ps.setInt(3, m.getAge());
            ps.setString(4, m.getSpecialite());
            ps.executeUpdate();
        }
    }

    public List<Medecin> tousLesMedecins() throws SQLException {
        List<Medecin> liste = new ArrayList<>();
        String sql = "SELECT * FROM medecins ORDER BY nom";
        try (Connection c = ConnexionBD.getConnexion();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                liste.add(new Medecin(rs.getString("id"), rs.getString("nom"),
                    rs.getInt("age"), rs.getString("specialite")));
            }
        }
        return liste;
    }

    public void mettreAJour(Medecin m) throws SQLException {
        String sql = "UPDATE medecins SET nom=?, age=?, specialite=? WHERE id=?";
        try (Connection c = ConnexionBD.getConnexion();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, m.getNom());
            ps.setInt(2, m.getAge());
            ps.setString(3, m.getSpecialite());
            ps.setString(4, m.getId());
            ps.executeUpdate();
        }
    }

    public boolean supprimer(String id) throws SQLException {
        String sql = "DELETE FROM medecins WHERE id=?";
        try (Connection c = ConnexionBD.getConnexion();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}
