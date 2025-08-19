package agenda;

import javafx.event.ActionEvent;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import java.sql.*;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;

/**
 * FXML Controller class
 *
 * @author alexm
 */
public class MenuController implements Initializable {

    @FXML
    private TextField fieldNombreA;

    @FXML
    private TextField fieldTelefonoA;

    @FXML
    private TextField fieldDireccionA;

    @FXML
    private TextField fieldNombreD;

    @FXML
    private TextField fieldTelefonoD;

    @FXML
    private TextField fieldIdPersona;

    @FXML
    private TextField fieldNombreUp;

    @FXML
    private TextField fieldTelefonoUp;

    @FXML
    private TextField fieldIdTelefono;

    @FXML
    private TextField fieldDireccionUp;

    @FXML
    private Button botonAgregar;

    @FXML
    private Button botonEliminar;

    @FXML
    private Button botonActualizar;

    @FXML
    private Button botonRegistro;

    @FXML
    private Button botonSqlAdd;

    @FXML
    private Button botonSqlDel;

    @FXML
    private Button botonSqlRP;

    @FXML
    private Button botonSqlRT;

    @FXML
    private Button botonSqlUp;

    @FXML
    private void evenButtonRP(ActionEvent event) {
        try (Connection conn = Conexion.getConnection()) {
            String query = "SELECT * FROM Persona";
            PreparedStatement ps = conn.prepareStatement(query);
            ResultSet rs = ps.executeQuery();

            TableView tableView = new TableView();

            ResultSetMetaData rsmd = rs.getMetaData();
            int colCount = rsmd.getColumnCount();
            for (int i = 1; i <= colCount; i++) {
                final int j = i;
                TableColumn<ObservableList, String> col = new TableColumn<>(rsmd.getColumnName(i));
                col.setCellValueFactory(param -> new SimpleStringProperty(param.getValue().get(j - 1).toString()));
                tableView.getColumns().add(col);
            }

            ObservableList<ObservableList> data = FXCollections.observableArrayList();
            while (rs.next()) {
                ObservableList<String> row = FXCollections.observableArrayList();
                for (int i = 1; i <= colCount; i++) {
                    row.add(rs.getString(i));
                }
                data.add(row);
            }
            tableView.setItems(data);

            Stage stage = new Stage();
            stage.setTitle("Tabla Persona");
            Scene scene = new Scene(new VBox(tableView), 600, 400);
            stage.setScene(scene);
            stage.show();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void evenButtonRT(ActionEvent event) {
        try (Connection conn = Conexion.getConnection()) {
            String query = "SELECT * FROM Telefonos";
            PreparedStatement ps = conn.prepareStatement(query);
            ResultSet rs = ps.executeQuery();

            TableView tableView = new TableView();
            ResultSetMetaData rsmd = rs.getMetaData();
            int colCount = rsmd.getColumnCount();
            for (int i = 1; i <= colCount; i++) {
                final int j = i;
                TableColumn<ObservableList, String> col = new TableColumn<>(rsmd.getColumnName(i));
                col.setCellValueFactory(param -> new SimpleStringProperty(param.getValue().get(j - 1).toString()));
                tableView.getColumns().add(col);
            }

            ObservableList<ObservableList> data = FXCollections.observableArrayList();
            while (rs.next()) {
                ObservableList<String> row = FXCollections.observableArrayList();
                for (int i = 1; i <= colCount; i++) {
                    row.add(rs.getString(i));
                }
                data.add(row);
            }
            tableView.setItems(data);

            Stage stage = new Stage();
            stage.setTitle("Tabla Telefonos");
            Scene scene = new Scene(new VBox(tableView), 400, 300);
            stage.setScene(scene);
            stage.show();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void evenButtonUp(ActionEvent event) {
        try (Connection conn = Conexion.getConnection()) {

            String idPersona = fieldIdPersona.getText().trim();
            String nombre = fieldNombreUp.getText().trim();
            String telefono = fieldTelefonoUp.getText().trim();
            String idTelefono = fieldIdTelefono.getText().trim();
            String direccion = fieldDireccionUp.getText().trim();

            PreparedStatement stmt = null;

            // Actualizar nombre con idPersona
            if (!idPersona.isEmpty() && !nombre.isEmpty()
                    && telefono.isEmpty() && idTelefono.isEmpty() && direccion.isEmpty()) {
                String sql = "UPDATE Persona SET nombre = ? WHERE id = ?";
                stmt = conn.prepareStatement(sql);
                stmt.setString(1, nombre);
                stmt.setInt(2, Integer.parseInt(idPersona));
            } // Actualizar el teléfono con nombre y idTelefono
            else if (!nombre.isEmpty() && !idTelefono.isEmpty() && !telefono.isEmpty()
                    && idPersona.isEmpty() && direccion.isEmpty()) {
                String sql = "UPDATE Telefonos SET telefono = ? WHERE id = ? "
                        + "AND personaId = (SELECT id FROM Persona WHERE nombre = ?)";
                stmt = conn.prepareStatement(sql);
                stmt.setString(1, telefono);
                stmt.setInt(2, Integer.parseInt(idTelefono));
                stmt.setString(3, nombre);
            } // Actualizar dirección con el nombre
            else if (!nombre.isEmpty() && !direccion.isEmpty()
                    && idPersona.isEmpty() && telefono.isEmpty() && idTelefono.isEmpty()) {
                String sql = "UPDATE Persona SET direccion = ? WHERE nombre = ?";
                stmt = conn.prepareStatement(sql);
                stmt.setString(1, direccion);
                stmt.setString(2, nombre);
            } else {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("Datos insuficientes");
                alert.setHeaderText(null);
                alert.setContentText("Debes llenar los campos correctamente");
                alert.showAndWait();
                return;
            }

            int rows = stmt.executeUpdate();
            stmt.close();

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Resultado");
            alert.setHeaderText(null);
            if (rows > 0) {
                alert.setContentText("Registro actualizado correctamente");
            } else {
                alert.setContentText("No se encontro el registro");
            }
            alert.showAndWait();

        } catch (Exception e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText(null);
            alert.setContentText("Error al actualizar: " + e.getMessage());
            alert.showAndWait();
        }

        fieldIdPersona.clear();
        fieldNombreUp.clear();
        fieldTelefonoUp.clear();
        fieldIdTelefono.clear();
        fieldDireccionUp.clear();
    }

    @FXML
    private void evenButtonAgregar(ActionEvent event) {
        cambiarVentana(event, "Altas.fxml");
    }

    @FXML
    private void evenButtonEliminar(ActionEvent event) {
        cambiarVentana(event, "Bajas.fxml");
    }

    @FXML
    private void evenButtonActualizar(ActionEvent event) {
        cambiarVentana(event, "Actualizar.fxml");
    }

    @FXML
    private void evenButtonRegistro(ActionEvent event) {
        cambiarVentana(event, "Registros.fxml");
    }

    @FXML
    private void evenButtonAdd(ActionEvent event) {
        String nombre = fieldNombreA.getText().trim();
        String direccion = fieldDireccionA.getText().trim();
        String telefono = fieldTelefonoA.getText().trim();

        if (nombre.isEmpty() || telefono.isEmpty()) {
            System.out.println("Nombre y teléfono son obligatorios.");
            return;
        }

        try (Connection conn = Conexion.getConnection()) {
            if (!direccion.isEmpty()) {
                // Agregar nueva persona con dirección y teléfono
                String insertPersona = "INSERT INTO Persona (nombre, direccion) VALUES (?, ?)";
                PreparedStatement ps = conn.prepareStatement(insertPersona, Statement.RETURN_GENERATED_KEYS);
                ps.setString(1, nombre);
                ps.setString(2, direccion);
                ps.executeUpdate();

                ResultSet rs = ps.getGeneratedKeys();
                int personaId = -1;
                if (rs.next()) {
                    personaId = rs.getInt(1);
                }

                if (personaId != -1) {
                    String insertTelefono = "INSERT INTO Telefonos (personaId, telefono) VALUES (?, ?)";
                    PreparedStatement psTel = conn.prepareStatement(insertTelefono);
                    psTel.setInt(1, personaId);
                    psTel.setString(2, telefono);
                    psTel.executeUpdate();
                }

                System.out.println("Persona creada con éxito con su teléfono.");
            } else {
                // Agregar telefono a persona existente por nombre
                String query = "SELECT id FROM Persona WHERE nombre = ?";
                PreparedStatement psBuscar = conn.prepareStatement(query);
                psBuscar.setString(1, nombre);
                ResultSet rs = psBuscar.executeQuery();

                if (rs.next()) {
                    int personaId = rs.getInt("id");
                    String insertTelefono = "INSERT INTO Telefonos (personaId, telefono) VALUES (?, ?)";
                    PreparedStatement psTel = conn.prepareStatement(insertTelefono);
                    psTel.setInt(1, personaId);
                    psTel.setString(2, telefono);
                    psTel.executeUpdate();

                    System.out.println("Telefono agregado a la persona con nombre " + nombre);
                } else {
                    System.out.println("No se encontró persona con ese nombre.");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        fieldNombreA.clear();
        fieldDireccionA.clear();
        fieldTelefonoA.clear();
    }

    @FXML
    private void evenButtonDel(ActionEvent event) {
        String nombre = fieldNombreD.getText().trim();
        String telefono = fieldTelefonoD.getText().trim();

        if (nombre.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Error");
            alert.setHeaderText(null);
            alert.setContentText("Debes escribir al menos el nombre.");
            alert.showAndWait();
            return;
        }

        try (Connection conn = Conexion.getConnection()) {

            if (telefono.isEmpty()) {
                // eliminar Persona
                String sql = "DELETE FROM Persona WHERE nombre = ?";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setString(1, nombre);
                int rows = ps.executeUpdate();

                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Resultado");
                alert.setHeaderText(null);

                if (rows > 0) {
                    alert.setContentText("Persona y sus datos eliminados.");
                } else {
                    alert.setContentText("No se encontró persona con ese nombre.");
                }
                alert.showAndWait();

            } else {
                // eliminar Telefono
                String sql = "DELETE FROM Telefonos WHERE personaId = "
                        + "(SELECT id FROM Persona WHERE nombre = ?) AND telefono = ?";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setString(1, nombre);
                ps.setString(2, telefono);
                int rows = ps.executeUpdate();

                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Resultado");
                alert.setHeaderText(null);

                if (rows > 0) {
                    alert.setContentText("Telefono eliminado.");
                } else {
                    alert.setContentText("No se encontro el numero a eliminar");
                }
                alert.showAndWait();
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText(null);
            alert.setContentText("Error al eliminar: " + ex.getMessage());
            alert.showAndWait();
        }

        fieldNombreD.clear();
        fieldTelefonoD.clear();
    }

    @FXML
    private void cambiarVentana(ActionEvent event, String fxmlFile) {
        Stage stage = (Stage) ((Button) event.getSource()).getScene().getWindow();
        stage.close();

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlFile));
            Parent root = loader.load();

            Scene scene = new Scene(root);

            Stage newStage = new Stage();
            newStage.setScene(scene);
            newStage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {

    }
}
