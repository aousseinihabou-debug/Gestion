package monpackage;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnexionBD {
    private static final String URL = "jdbc:mysql://localhost:3306/gestion_hopital"
        + "?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASS = "";

    private static Connection connexion;

    private ConnexionBD() {}

    public static Connection getConnexion() throws SQLException {
        if (connexion == null || connexion.isClosed()) {
            connexion = DriverManager.getConnection(URL, USER, PASS);
        }
        return connexion;
    }

    public static void fermer() {
        try {
            if (connexion != null && !connexion.isClosed()) connexion.close();
        } catch (SQLException e) {
            System.err.println("Erreur fermeture BD : " + e.getMessage());
        }
    }
}
