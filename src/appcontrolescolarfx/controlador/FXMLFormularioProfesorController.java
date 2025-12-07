/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package appcontrolescolarfx.controlador;

import appcontrolescolarfx.dominio.CatalogoImp;
import appcontrolescolarfx.dominio.ProfesorImp;
import appcontrolescolarfx.interfaces.IObservador;
import appcontrolescolarfx.modelo.dao.pojo.Profesor;
import appcontrolescolarfx.modelo.dao.pojo.Rol;
import java.net.URL;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import utilidad.Utilidades;

/**
 * FXML Controller class
 *
 * @author HP
 */
public class FXMLFormularioProfesorController implements Initializable {

    @FXML
    private TextField tfNumPersonal;
    @FXML
    private ComboBox<Rol> cbRol;
    @FXML
    private PasswordField pfContrasena;
    @FXML
    private TextField tfNombre;
    @FXML
    private TextField tfApellidoPaterno;
    @FXML
    private TextField tfApellidoMaterno;
    @FXML
    private DatePicker dpFechaNac;
    @FXML
    private DatePicker dpFechaContratacion;

    private ObservableList<Rol> roles;

    private IObservador observador;

    private Profesor profesorEdicion;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        cargarRolesProfesor();
    }

    public void inicializarDatos(IObservador observador, Profesor profesor) {
        this.observador = observador;
        profesorEdicion = profesor;
        if (profesor != null) {
            tfNombre.setText(profesor.getNombre());
            tfApellidoPaterno.setText(profesor.getApellidoPaterno());
            tfApellidoMaterno.setText(profesor.getApellidoMaterno());
            pfContrasena.setText(profesor.getPassword());
            tfNumPersonal.setText(profesor.getNoPersonal());
            tfNumPersonal.setEditable(false);
            tfNumPersonal.setDisable(true);
            dpFechaNac.setValue(LocalDate.parse(profesor.getFechaNacimiento()));
            dpFechaContratacion.setValue(LocalDate.parse(profesor.getFechaContratacion()));
            int posicion = obtenerRolSeleccionado(profesor.getIdRol());
            cbRol.getSelectionModel().select(posicion);
        }
    }

    @FXML
    private void clicbtnCancelar(ActionEvent event) {
        cerrarVentana();
    }

    @FXML
    private void clicbtnGuardar(ActionEvent event) {
        if (sonCamposValidos()) {
            if (profesorEdicion == null) {
                if (!esNoPersonalDuplicado()) {
                    registrarProfesor();
                }
            } else {
                editarProfesor();
            }
        }

    }

    private void cargarRolesProfesor() {
        HashMap<String, Object> respuesta = CatalogoImp.obtenerRolesProfesores();
        if (!(boolean) respuesta.get("error")) {
            List<Rol> rolesBD = (List<Rol>) respuesta.get("roles");
            roles = FXCollections.observableArrayList();
            roles.addAll(rolesBD);
            cbRol.setItems(roles);
        } else {
            Utilidades.mostrarAlertaSimple("Error al caragr coles del sistema", respuesta.get("mensaje").toString(), Alert.AlertType.ERROR);
        }
    }

    private boolean sonCamposValidos() {
        boolean valido = true;
        String mensajeError = "Se encontraron los siguientes campos faltantes:\n ";
        if (tfNombre.getText().isEmpty()) {
            valido = false;
            mensajeError += "Nombre del profesor requerido.\n";
        }
        if (tfApellidoPaterno.getText().isEmpty()) {
            valido = false;
            mensajeError += "Apellido Paterno del profesor requerido.\n";
        }
        if (tfApellidoMaterno.getText().isEmpty()) {
            valido = false;
            mensajeError += "Apellido Materno del profesor requerido.\n";
        }
        if (tfNumPersonal.getText().isEmpty()) {
            valido = false;
            mensajeError += "Numero Personal del profesor requerido.\n";
        }
        if (profesorEdicion == null) {
            if (pfContrasena.getText() == null || pfContrasena.getText().trim().isEmpty()) {
                valido = false;
                mensajeError += "Contraseña del profesor requerida.\n";
            }
        }
        if (dpFechaContratacion.getValue() == null) {
            valido = false;
            mensajeError += "Fecha de Contratacion del profesor requerido.\n";
        }
        if (dpFechaNac.getValue() == null) {
            valido = false;
            mensajeError += "Fecha de Nacimiento del profesor requerido.\n";
        }
        if (cbRol.getSelectionModel().isEmpty()) {
            valido = false;
            mensajeError += "Rol del profesor requerido.\n";
        }
        if (!valido) {
            Utilidades.mostrarAlertaSimple("Campos vacíos", mensajeError, Alert.AlertType.WARNING);
        }
        return valido;
    }

    private void registrarProfesor() {
        Profesor profesorNuevo = obtenerProfesor();
        HashMap<String, Object> resultado = ProfesorImp.registrarProfesores(profesorNuevo);
        if (!(boolean) resultado.get("error")) {
            Utilidades.mostrarAlertaSimple("Profesor resgistrado correctamente", resultado.get("mensaje").toString(), Alert.AlertType.INFORMATION);
            observador.notificarOperacionExitosa("registrar", profesorNuevo.getNombre());
            cerrarVentana();
        } else {
            Utilidades.mostrarAlertaSimple("Error al resgistrar", resultado.get("mensaje").toString(), Alert.AlertType.ERROR);
        }

    }

    private Profesor obtenerProfesor() {
        Profesor profesor = new Profesor();
        profesor.setNoPersonal(tfNumPersonal.getText());
        profesor.setNombre(tfNombre.getText());
        profesor.setApellidoPaterno(tfApellidoPaterno.getText());
        profesor.setApellidoMaterno(tfApellidoMaterno.getText());
        profesor.setPassword(pfContrasena.getText());
        profesor.setFechaNacimiento(dpFechaNac.getValue().toString());
        profesor.setFechaContratacion(dpFechaContratacion.getValue().toString());
        Rol rolSeleccionado = cbRol.getSelectionModel().getSelectedItem();
        profesor.setIdRol(rolSeleccionado.getIdRol());
        return profesor;
    }

    private boolean esNoPersonalDuplicado() {
        String noPersonal = tfNumPersonal.getText().trim();
        if (profesorEdicion != null && noPersonal.equals(profesorEdicion.getNoPersonal())) {
            return false;
        }
        HashMap<String, Object> resultado = ProfesorImp.existeNoPersonal(noPersonal);
        if ((boolean) resultado.get("existe")) {
            Utilidades.mostrarAlertaSimple("Número de personal duplicado", "El número \"" + noPersonal + "\" ya está en uso. Ingresa uno diferente.", Alert.AlertType.WARNING);
            return true;
        }
        return false;
    }

    private void cerrarVentana() {
        ((Stage) tfNombre.getScene().getWindow()).close();

    }

    private int obtenerRolSeleccionado(int idRol) {
        for (int i = 0; i < roles.size(); i++) {
            if (roles.get(i).getIdRol() == idRol) {
                return i;
            }
        }

        return -1;
    }

    private void editarProfesor() {
        Profesor profesorEdicion = obtenerProfesor();
        profesorEdicion.setIdProfesor(this.profesorEdicion.getIdProfesor());
        HashMap<String, Object> resultado = ProfesorImp.editarProfesor(profesorEdicion);

        if (!(boolean) resultado.get("error")) {
            Utilidades.mostrarAlertaSimple("Profesor editado correctamente", resultado.get("mensaje").toString(), Alert.AlertType.INFORMATION);
            observador.notificarOperacionExitosa("editar", profesorEdicion.getNombre());
            cerrarVentana();
        } else {
            Utilidades.mostrarAlertaSimple("Error al editar", resultado.get("mensaje").toString(), Alert.AlertType.ERROR);
        }
    }

}
