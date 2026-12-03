import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class TestJDBC {

    public static void main(String[] args) {

        String url = "jdbc:mysql://localhost:3306/isimm_lab2";
        String user = "root";
        String password = "root1234";

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            try (Connection con =
                     DriverManager.getConnection(url, user, password)) {

                System.out.println("Connexion JDBC reussie !");

                // 1. Afficher tous les étudiants
                System.out.println("\nTous les étudiants :");

                String sql = "SELECT * FROM students";

                try (Statement st = con.createStatement();
                     ResultSet rs = st.executeQuery(sql)) {

                    while (rs.next()) {
                        System.out.println(
                            rs.getInt("id") + " | " +
                            rs.getString("name") + " | " +
                            rs.getString("section") + " | " +
                            rs.getDouble("grade")
                        );
                    }
                }

                // 2. Afficher seulement les étudiants GL
                System.out.println("\nÉtudiants de GL :");

                String sqlGL =
                    "SELECT * FROM students WHERE section = ?";

                try (PreparedStatement ps =
                         con.prepareStatement(sqlGL)) {

                    ps.setString(1, "GL");

                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            System.out.println(
                                rs.getString("name") + " : " +
                                rs.getDouble("grade")
                            );
                        }
                    }
                }

                // 3. INSERT : ajouter un étudiant
                String insert =
                    "INSERT INTO students(name, section, grade) " +
                    "VALUES (?, ?, ?)";

                try (PreparedStatement ps =
                         con.prepareStatement(insert)) {

                    ps.setString(1, "Amine");
                    ps.setString(2, "GL");
                    ps.setDouble(3, 13.5);

                    int rows = ps.executeUpdate();
                    System.out.println("\nINSERT : " + rows +
                                       " ligne(s) ajoutée(s)");
                }

                // 4. UPDATE : modifier la note
                String update =
                    "UPDATE students SET grade = ? WHERE name = ?";

                try (PreparedStatement ps =
                         con.prepareStatement(update)) {

                    ps.setDouble(1, 16.0);
                    ps.setString(2, "Amine");

                    int rows = ps.executeUpdate();
                    System.out.println("UPDATE : " + rows +
                                       " ligne(s) modifiée(s)");
                }

                // 5. DELETE : supprimer l'étudiant ajouté
                String delete =
                    "DELETE FROM students WHERE name = ?";

                try (PreparedStatement ps =
                         con.prepareStatement(delete)) {

                    ps.setString(1, "Amine");

                    int rows = ps.executeUpdate();
                    System.out.println("DELETE : " + rows +
                                       " ligne(s) supprimée(s)");
                }

                // 6. Vérifier le contenu final
                System.out.println("\nContenu final :");

                try (Statement st = con.createStatement();
                     ResultSet rs =
                         st.executeQuery("SELECT * FROM students")) {

                    while (rs.next()) {
                        System.out.println(
                            rs.getInt("id") + " | " +
                            rs.getString("name") + " | " +
                            rs.getString("section") + " | " +
                            rs.getDouble("grade")
                        );
                    }
                }

            }

        } catch (ClassNotFoundException e) {
            System.out.println("Driver JDBC introuvable !");
            e.printStackTrace();

        } catch (SQLException e) {
            System.out.println("Erreur SQL !");
            e.printStackTrace();
        }
    }
}
