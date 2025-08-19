
import agenda.Conexion;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.TestMethodOrder;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.MethodOrderer;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import org.junit.jupiter.api.Test;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class Pruebas {

    private static Connection conn;
    private static int personaId;
    private static int telefonoId;

    @Test
    @BeforeAll
    static void setup() throws SQLException {
        conn = Conexion.getConnection();
        assertNotNull(conn, "La conexión a la BD no debe ser nula");
    }

    @Test
    @Order(1)
    void testAgregarPersonaConTelefono() throws SQLException {
        String insertPersona = "INSERT INTO Persona (nombre, direccion) VALUES (?, ?)";
        PreparedStatement ps = conn.prepareStatement(insertPersona, Statement.RETURN_GENERATED_KEYS);
        ps.setString(1, "TestUser");
        ps.setString(2, "DireccionPrueba");
        int rows = ps.executeUpdate();
        assertEquals(1, rows, "Debe insertar una persona");

        ResultSet rs = ps.getGeneratedKeys();
        assertTrue(rs.next(), "Debe devolver un ID de persona");
        personaId = rs.getInt(1);

        String insertTel = "INSERT INTO Telefonos (personaId, telefono) VALUES (?, ?)";
        PreparedStatement psTel = conn.prepareStatement(insertTel, Statement.RETURN_GENERATED_KEYS);
        psTel.setInt(1, personaId);
        psTel.setString(2, "5551234567");
        int rowsTel = psTel.executeUpdate();
        assertEquals(1, rowsTel, "Debe insertar un teléfono");

        ResultSet rsTel = psTel.getGeneratedKeys();
        assertTrue(rsTel.next(), "Debe devolver un ID de teléfono");
        telefonoId = rsTel.getInt(1);
    }

    @Test
    @Order(2)
    void testMostrarPersonas() throws SQLException {
        String sql = "SELECT * FROM Persona WHERE id = ?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, personaId);
        ResultSet rs = ps.executeQuery();
        assertTrue(rs.next(), "Debe existir la persona insertada");
        assertEquals("TestUser", rs.getString("nombre"));
        assertEquals("DireccionPrueba", rs.getString("direccion"));
    }

    @Test
    @Order(3)
    void testActualizarNombrePersona() throws SQLException {
        String sql = "UPDATE Persona SET nombre = ? WHERE id = ?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setString(1, "TestUserUpdated");
        ps.setInt(2, personaId);
        int rows = ps.executeUpdate();
        assertEquals(1, rows, "Debe actualizar el nombre de la persona");

        String check = "SELECT nombre FROM Persona WHERE id = ?";
        PreparedStatement psCheck = conn.prepareStatement(check);
        psCheck.setInt(1, personaId);
        ResultSet rs = psCheck.executeQuery();
        assertTrue(rs.next(), "Debe existir la persona");
        assertEquals("TestUserUpdated", rs.getString("nombre"));
    }

    @Test
    @Order(4)
    void testActualizarTelefono() throws SQLException {
        String sql = "UPDATE Telefonos SET telefono = ? WHERE id = ? AND personaId = ?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setString(1, "5559998888");
        ps.setInt(2, telefonoId);
        ps.setInt(3, personaId);
        int rows = ps.executeUpdate();
        assertEquals(1, rows, "Debe actualizar el teléfono");

        String check = "SELECT telefono FROM Telefonos WHERE id = ?";
        PreparedStatement psCheck = conn.prepareStatement(check);
        psCheck.setInt(1, telefonoId);
        ResultSet rs = psCheck.executeQuery();
        assertTrue(rs.next(), "Debe existir el teléfono");
        assertEquals("5559998888", rs.getString("telefono"));
    }

    @Test
    @Order(5)
    void testActualizarDireccion() throws SQLException {
        String sql = "UPDATE Persona SET direccion = ? WHERE id = ?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setString(1, "NuevaDireccion123");
        ps.setInt(2, personaId);
        int rows = ps.executeUpdate();
        assertEquals(1, rows, "Debe actualizar la dirección");

        String check = "SELECT direccion FROM Persona WHERE id = ?";
        PreparedStatement psCheck = conn.prepareStatement(check);
        psCheck.setInt(1, personaId);
        ResultSet rs = psCheck.executeQuery();
        assertTrue(rs.next(), "Debe existir la persona");
        assertEquals("NuevaDireccion123", rs.getString("direccion"));
    }

    @Test
    @Order(6)
    void testEliminarTelefono() throws SQLException {
        String sql = "DELETE FROM Telefonos WHERE id = ? AND personaId = ?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, telefonoId);
        ps.setInt(2, personaId);
        int rows = ps.executeUpdate();
        assertEquals(1, rows, "Debe eliminar el teléfono");

        String check = "SELECT * FROM Telefonos WHERE id = ?";
        PreparedStatement psCheck = conn.prepareStatement(check);
        psCheck.setInt(1, telefonoId);
        ResultSet rs = psCheck.executeQuery();
        assertFalse(rs.next(), "El teléfono ya no debe existir");
    }

    @Test
    @Order(7)
    void testEliminarPersona() throws SQLException {
        String sql = "DELETE FROM Persona WHERE id = ?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, personaId);
         int rows = ps.executeUpdate();
        assertEquals(1, rows, "Debe eliminar la persona");

        String check = "SELECT * FROM Persona WHERE id = ?";
        PreparedStatement psCheck = conn.prepareStatement(check);
        psCheck.setInt(1, personaId);
        ResultSet rs = psCheck.executeQuery();
        assertFalse(rs.next(), "La persona ya no debe existir");
    }

    @Test
    @AfterAll
    static void cleanup() throws SQLException {
        if (conn != null && !conn.isClosed()) {
            conn.close();
        }
    }
}
