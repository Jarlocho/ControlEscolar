/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package appcontrolescolarfx.controlador;

import appcontrolescolarfx.dominio.ProfesorImp;
import appcontrolescolarfx.interfaces.IObservador;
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
public class FXMLAdminProfesorController implements Initializable, IObservador {

    @FXML
    private Button btnVolver;
    @FXML
    private TableView<Profesor> tvProfesores;
    @FXML
    private TableColumn colNoPersonal;
    @FXML
    private TableColumn colApPaterno;
    @FXML
    private TableColumn colApMaterno;
    @FXML
    private TableColumn colNombre;
    @FXML
    private TableColumn colFechaContratacion;
    @FXML
    private TableColumn colRol;

    private ObservableList<Profesor> profesores;
    @FXML
    private TextField tfBuscar;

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
        colNoPersonal.setCellValueFactory(new PropertyValueFactory("noPersonal"));
        colNombre.setCellValueFactory(new PropertyValueFactory("nombre"));
        colApPaterno.setCellValueFactory(new PropertyValueFactory("apellidoPaterno"));
        colApMaterno.setCellValueFactory(new PropertyValueFactory("apellidoMaterno"));
        colFechaContratacion.setCellValueFactory(new PropertyValueFactory("fechaContratacion"));
        colRol.setCellValueFactory(new PropertyValueFactory("rol"));
    }

    private void cargarInformación() {
        HashMap<String, Object> respuesta = ProfesorImp.obtenerProfesores();
        boolean error = (boolean) respuesta.get("error");
        if (!error) {
            ArrayList<Profesor> profesoresBD = (ArrayList<Profesor>) respuesta.get("profesores");
            profesores = FXCollections.observableArrayList();
            profesores.addAll(profesoresBD);
            tvProfesores.setItems(profesores);
        } else {
            Utilidades.mostrarAlertaSimple("Error", respuesta.get("mensaje").toString(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void clicVolver(ActionEvent event) {
        Stage stAdmin = (Stage) btnVolver.getScene().getWindow();
        stAdmin.close();
    }

    @FXML
    private void clicIrRegistrarProfesores(ActionEvent event) {
        irFormulario(null);
    }

    @FXML
    private void clicIrModificarProfesores(ActionEvent event) {
        Profesor profesorSeleccionado = tvProfesores.getSelectionModel().getSelectedItem();
        if (profesorSeleccionado != null) {
            irFormulario(profesorSeleccionado);
        } else {
            Utilidades.mostrarAlertaSimple("Selecciona un profesor", "Primero debes seleccionar un profesor de la lista.", Alert.AlertType.WARNING);
        }

    }

    @FXML
    private void clicIrEliminarProfesores(ActionEvent event) {
        Profesor profesor = tvProfesores.getSelectionModel().getSelectedItem();
        if (profesor != null) {
            boolean confirmarEliminacion = Utilidades.mostrarAlertaConfirmacion("Eliminar profesor?", "¿Esta seguro de eliminarlo?");
            if (confirmarEliminacion) {
                eliminarProfesor(profesor.getIdProfesor());
            }
        } else {
            Utilidades.mostrarAlertaSimple("Selecciona un profesor", "Para eliminar un profesor, debes seleccionar uno", Alert.AlertType.WARNING);
        }
    }

    private void irFormulario(Profesor profesor) {
        try {
            FXMLLoader cargador = Utilidades.obtenerVista("vista/FXMLFormularioProfesor.fxml");
            Parent vista = cargador.load();
            FXMLFormularioProfesorController controlador = cargador.getController();
            controlador.inicializarDatos(this, profesor);
            Scene scene = new Scene(vista);
            Stage stage = new Stage();
            stage.setTitle("Formulario Profesors");
            stage.setScene(scene);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();
        } catch (IOException ex) {
            ex.printStackTrace();
        }

    }

    private void eliminarProfesor(int idProfesor) {
        HashMap<String, Object> respuesta = ProfesorImp.eliminarProfesor(idProfesor);
        if (!(boolean) respuesta.get("error")) {
            tfBuscar.setText("");
            Utilidades.mostrarAlertaSimple("Profesor eliminado", "La información del profesor ha sido eliminado correctamente", Alert.AlertType.INFORMATION);
            cargarInformación();
            configurarBusqueda();
        } else {
            Utilidades.mostrarAlertaSimple("Error al eliminar", respuesta.get("mensaje").toString(), Alert.AlertType.ERROR);
        }
    }

    @Override
    public void notificarOperacionExitosa(String tipoOperacion, String nombre) {
        System.out.println("Operación: " + tipoOperacion);
        System.out.println("Nombre profesor: " + nombre);
        tfBuscar.setText("");
        cargarInformación();
        configurarBusqueda();
    }

    private void configurarBusqueda() {
        if (profesores != null && profesores.size() > 0) {
            FilteredList<Profesor> filtradoProfesores = new FilteredList<>(profesores, p -> true);
            tfBuscar.textProperty().addListener(new ChangeListener<String>() {
                @Override
                public void changed(ObservableValue<? extends String> observable, String oldValue, String newValue) {
                    filtradoProfesores.setPredicate(profesor -> {
                        if (newValue == null || newValue.isEmpty()) {
                            return true;
                        }
                        String lowerNewValue = newValue.toLowerCase();
                        // Cirterio 1 de busqueda por nombre  
                        if (profesor.getNombre().toLowerCase().contains(lowerNewValue)) {
                            return true;
                        }
                        // Cirterio 2 de busqueda por No. de personal  
                        if (profesor.getNoPersonal().toLowerCase().contains(lowerNewValue)) {
                            return true;
                        }
                        return false;
                    });
                }

            });
            SortedList<Profesor> sortedProfesor = new SortedList<>(filtradoProfesores);
            sortedProfesor.comparatorProperty().bind(tvProfesores.comparatorProperty());
            tvProfesores.setItems(sortedProfesor);
        }
    }
}
