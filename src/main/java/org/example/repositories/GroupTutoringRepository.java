package org.example.repositories;

import org.example.config.DatabaseConnection;
import org.example.models.GroupTutoring;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GroupTutoringRepository {

    public static boolean cancelGroupal(int tutoringId, int idStudent){
        String deleteSql = "DELETE FROM INSCRIPCIONES_TUTORIAS_GRUPALES WHERE Estudiante_ID = ? AND TutoriaGrupal_ID = ?";
        String updateSql = "UPDATE TUTORIAS_GRUPALES SET Cupos = Cupos + 1 WHERE TutoriaGrupal_ID = ?";
        System.out.println("Processing cancellation");
        try (Connection conn = DatabaseConnection.connect()) {
            conn.setAutoCommit(false);
            try (PreparedStatement delete = conn.prepareStatement(deleteSql);
                 PreparedStatement update = conn.prepareStatement(updateSql)) {
                delete.setInt(1, idStudent);
                delete.setInt(2, tutoringId);
                if (delete.executeUpdate() == 0) {
                    conn.rollback();
                    System.out.println("The student is not enrolled in tutoring " + tutoringId + ".");
                    return false;
                }
                update.setInt(1, tutoringId);
                update.executeUpdate();
                conn.commit();
                System.out.println("Tutoring " + tutoringId + " successfully canceled and releasing space.");
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            System.out.println("Error in:: " + e.getMessage());
            return false;
        }
    }

    public static List<GroupTutoring> getGroupalTutoring(int studentID){
        List<GroupTutoring> tutorings = new ArrayList<>();
        String sql = "SELECT t.TutoriaGrupal_ID, t.NombreTutor, t.Materia_ID, t.Fecha, t.cupos, t.Tipo " +
                "FROM TUTORIAS_GRUPALES t " +
                "INNER JOIN INSCRIPCIONES_TUTORIAS_GRUPALES g " +
                "ON t.TutoriaGrupal_ID = g.TutoriaGrupal_ID " +
                "WHERE g.Estudiante_ID = ?";
        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, studentID);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("TutoriaGrupal_ID");
                    String tutor = rs.getString("NombreTutor");
                    String date = rs.getString("Fecha");
                    int subject = rs.getInt("Materia_ID");
                    int spots = rs.getInt("Cupos");

                    String type = rs.getString("Tipo");

                    GroupTutoring tutoring = new GroupTutoring(id, tutor, date, subject, spots, type);

                    tutorings.add(tutoring);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error when obtaining student tutorings: " + e.getMessage());
        }
        return tutorings;
    }

    public static List<GroupTutoring> getAvalibleTutoring(int studentId){
        List<GroupTutoring> tutorings = new ArrayList<>();
        String sql = "SELECT * FROM TUTORIAS_GRUPALES WHERE Cupos > 0 AND TutoriaGrupal_ID NOT IN (SELECT TutoriaGrupal_ID FROM INSCRIPCIONES_TUTORIAS_GRUPALES WHERE Estudiante_ID = ? ) AND Fecha >= NOW() ORDER BY Fecha";
        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)){
            pstmt.setInt(1,studentId);
            try (ResultSet rs = pstmt.executeQuery()){
                while(rs.next()){
                    int id = rs.getInt("TutoriaGrupal_ID");
                    String tutor = rs.getString("NombreTutor");
                    String date = rs.getString("Fecha");
                    int subject = rs.getInt("Materia_ID");
                    String type = rs.getString("Tipo");
                    int spots = rs.getInt("Cupos");
                    GroupTutoring tutoring = new GroupTutoring(id, tutor, date, subject, spots, type);
                    tutorings.add(tutoring);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error when obtaining student tutorings: " + e.getMessage());
        }

        return tutorings;
    }

    public static boolean enrrollTutoring (int idTutoring, int idStudent){
        String updateSql = "UPDATE TUTORIAS_GRUPALES SET Cupos = Cupos - 1 WHERE TutoriaGrupal_ID = ? AND Cupos > 0";
        String insertSql = "INSERT INTO INSCRIPCIONES_TUTORIAS_GRUPALES (TutoriaGrupal_ID, Estudiante_ID) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.connect()) {
            conn.setAutoCommit(false);
            try (PreparedStatement update = conn.prepareStatement(updateSql);
                 PreparedStatement insert = conn.prepareStatement(insertSql)) {
                update.setInt(1, idTutoring);
                if (update.executeUpdate() == 0) {
                    conn.rollback();
                    System.out.println("Tutoring " + idTutoring + " does not exist or has no spots left.");
                    return false;
                }
                insert.setInt(1, idTutoring);
                insert.setInt(2, idStudent);
                insert.executeUpdate();
                conn.commit();
                System.out.println("The student successfully enrolled in the tutoring program.");
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            System.out.println("Error in:: " + e.getMessage());
            return false;
        }
    }

    public static List<GroupTutoring> searchGroupalTutorings(int subjectId) {
        if (!subjectExists(subjectId)) {
            throw new IllegalArgumentException("Subject with ID " + subjectId + " does not exist");
        }

        String sql = """
            SELECT
                tg.TutoriaGrupal_ID,
                tg.NombreTutor,
                tg.Materia_ID,
                tg.Fecha,
                tg.Cupos,
                tg.Tipo
            FROM TUTORIAS_GRUPALES tg
            WHERE tg.Materia_ID = ? AND tg.Cupos > 0
            """;

        List<GroupTutoring> tutorings = new ArrayList<>();

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, subjectId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                int id = rs.getInt("TutoriaGrupal_ID");
                String tutorName = rs.getString("NombreTutor");
                int matId = rs.getInt("Materia_ID");
                String date = rs.getString("Fecha");
                int availableSpots = rs.getInt("Cupos");
                String type = rs.getString("Tipo");

                tutorings.add(new GroupTutoring(id, tutorName, date, matId, availableSpots, type));
            }
        } catch (SQLException e) {
            System.err.println("Error querying group tutorings: " + e.getMessage());
            throw new RuntimeException("Error retrieving group tutorings", e);
        }

        return tutorings;
    }

    private static boolean subjectExists(int subjectId) {
        String sql = "SELECT COUNT(*) FROM MATERIAS WHERE Materia_ID = ?";
        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, subjectId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error checking subject existence: " + e.getMessage());
        }
        return false;
    }

    public static List<GroupTutoring> searchGroupTutoringsByDate(String inputDate) {
        List<GroupTutoring> tutorings = new ArrayList<>();

        String sql = """
            SELECT 
                tg.TutoriaGrupal_ID, 
                tg.NombreTutor, 
                tg.Materia_ID, 
                tg.Fecha, 
                tg.Cupos, 
                tg.Tipo 
            FROM TUTORIAS_GRUPALES tg
            LEFT JOIN INSCRIPCIONES_TUTORIAS_GRUPALES i 
                ON tg.TutoriaGrupal_ID = i.TutoriaGrupal_ID
            WHERE DATE(tg.Fecha) = ?
            GROUP BY tg.TutoriaGrupal_ID, tg.NombreTutor, tg.Materia_ID, tg.Fecha, tg.Cupos, tg.Tipo
            HAVING COUNT(i.Estudiante_ID) < tg.Cupos
            """;

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            // Format: YYYY-MM-DD
            ps.setString(1, inputDate);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getShort("TutoriaGrupal_ID");
                    String tutorName = rs.getString("NombreTutor");
                    String date = rs.getString("Fecha");
                    int matId = rs.getInt("Materia_ID");
                    int maximumSpots = rs.getInt("Cupos");
                    String type = rs.getString("Tipo");

                    tutorings.add(new GroupTutoring(id, tutorName, date, matId, maximumSpots, type));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error searching for group tutoring sessions by date: " + e.getMessage());
        }

        if (tutorings.isEmpty()) {
            System.out.println("No group tutoring sessions are available for the entered date: " + inputDate);
        }

        return tutorings;
    }
}

