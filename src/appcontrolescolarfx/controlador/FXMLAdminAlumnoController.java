/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package appcontrolescolarfx.controlador;

import appcontrolescolarfx.dominio.AlumnoImp;
import appcontrolescolarfx.interfaces.IObservador;
import appcontrolescolarfx.modelo.dao.pojo.Alumno;
import appcontrolescolarfx.modelo.dao.pojo.Profesor;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.ResourceBundle;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import utilidad.Utilidades;

/**
 * FXML Controller class
 *
 * @author HP
 */
public class FXMLAdminAlumnoController implements Initializable, IObservador {

    @FXML
    private TextField tfBuscarAlumno;
    @FXML
    private TableView<Alumno> tvAlumnos;
    @FXML
    private TableColumn colMatricula;
    @FXML
    private TableColumn colApellidoPaterno;
    @FXML
    private TableColumn colApellidoMaterno;
    @FXML
    private TableColumn colNombre;
    @FXML
    private TableColumn colFacultad;
    @FXML
    private TableColumn colCarrera;
    @FXML
    private TableColumn colFechaNacimiento;
    @FXML
    private Button btnVolver;

    private ObservableList<Alumno> alumnos;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configurarTabla();
        cargarInformación();
        configurarBusqueda();
    }

    private void configurarTabla() {
        colMatricula.setCellValueFactory(new PropertyValueFactory("matricula"));
        colNombre.setCellValueFactory(new PropertyValueFactory("nombre"));
        colApellidoPaterno.setCellValueFactory(new PropertyValueFactory("apellidoPaterno"));
        colApellidoMaterno.setCellValueFactory(new PropertyValueFactory("apellidoMaterno"));
        colFacultad.setCellValueFactory(new PropertyValueFactory("facultad"));
        colCarrera.setCellValueFactory(new PropertyValueFactory("carrera"));
        colFechaNacimiento.setCellValueFactory(new PropertyValueFactory("fechaNacimiento"));
    }

    private void cargarInformación() {
        HashMap<String, Object> respuesta = AlumnoImp.obtenerAlumnos();
        boolean error = (boolean) respuesta.get("error");
        if (!error) {
            ArrayList<Alumno> alumnosBD = (ArrayList<Alumno>) respuesta.get("alumnos");
            alumnos = FXCollections.observableArrayList();
            alumnos.addAll(alumnosBD);
            tvAlumnos.setItems(alumnos);
        } else {
            Utilidades.mostrarAlertaSimple("Error", respuesta.get("mensaje").toString(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void clicIrRegistrar(ActionEvent event) {
        irFormulario(null);
    }

    @FXML
    private void clicIrModificar(ActionEvent event) {
        Alumno alumnoSeleccionado = tvAlumnos.getSelectionModel().getSelectedItem();
        if (alumnoSeleccionado != null) {
            irFormulario(alumnoSeleccionado);
        } else {
            Utilidades.mostrarAlertaSimple("Selecciona un alumno", "Primero debes seleccionar un alumno de la lista.", Alert.AlertType.WARNING);
        }
    }

    @FXML
    private void clicIrEliminar(ActionEvent event) {
    }

    @FXML
    private void clicIrExportar(ActionEvent event) {
    }

    private void irFormulario(Alumno alumno) {
        try {
            FXMLLoader cargador = Utilidades.obtenerVista("vista/FXMLFormularioAlumno.fxml");
            Parent vista = cargador.load();
            FXMLFormularioAlumnoController controlador = cargador.getController();
            controlador.inicializarDatos(this, alumno);
            Scene scene = new Scene(vista);
            Stage stage = new Stage();
            stage.setTitle("Formulario Alumno");
            stage.setScene(scene);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();
        } catch (IOException ex) {
            ex.printStackTrace();
        }

    }

    @FXML
    private void clicVolver(ActionEvent event) {
        Stage stAdmin = (Stage) btnVolver.getScene().getWindow();
        stAdmin.close();
    }

    @Override
    public void notificarOperacionExitosa(String tipoOperacion, String nombre) {
        System.out.println("Operación: " + tipoOperacion);
        System.out.println("Nombre profesor: " + nombre);
        tfBuscarAlumno.setText("");
        cargarInformación();
        configurarBusqueda();
    }

    private void configurarBusqueda() {
        if (alumnos != null && alumnos.size() > 0) {
            FilteredList<Alumno> filtradoAlumnos = new FilteredList<>(alumnos, a -> true);
            tfBuscarAlumno.textProperty().addListener(new ChangeListener<String>() {
                @Override
                public void changed(ObservableValue<? extends String> observable, String oldValue, String newValue) {
                    filtradoAlumnos.setPredicate(alumno -> {
                        if (newValue == null || newValue.isEmpty()) {
                            return true;
                        }
                        String lowerNewValue = newValue.toLowerCase();
                        // Cirterio 1 de busqueda por nombre  
                        if (alumno.getNombre().toLowerCase().contains(lowerNewValue)) {
                            return true;
                        }
                        // Cirterio 2 de busqueda por matricula
                        if (alumno.getMatricula().toLowerCase().contains(lowerNewValue)) {
                            return true;
                        }
                        return false;
                    });
                }
            });
            SortedList<Alumno> sortedAlumno = new SortedList<>(filtradoAlumnos);
            sortedAlumno.comparatorProperty().bind(tvAlumnos.comparatorProperty());
            tvAlumnos.setItems(sortedAlumno);
        }
    }
}
