/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package appcontrolescolarfx.controlador;

import appcontrolescolarfx.dominio.AlumnoImp;
import appcontrolescolarfx.dominio.CatalogoImp;
import appcontrolescolarfx.interfaces.IObservador;
import appcontrolescolarfx.modelo.dao.pojo.Alumno;
import appcontrolescolarfx.modelo.dao.pojo.Carrera;
import appcontrolescolarfx.modelo.dao.pojo.Facultad;
import appcontrolescolarfx.modelo.dao.pojo.Respuesta;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.ResourceBundle;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.embed.swing.SwingFXUtils;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javax.imageio.ImageIO;
import utilidad.Utilidades;

/**
 * FXML Controller class
 *
 * @author HP
 */
public class FXMLFormularioAlumnoController implements Initializable {

    @FXML
    private TextField tfMatricula;
    @FXML
    private TextField tfNombre;
    @FXML
    private TextField tfApellidoPaterno;
    @FXML
    private TextField tfApellidoMaterno;
    @FXML
    private TextField tfCorreo;
    @FXML
    private ComboBox<Facultad> cbFacultad;
    @FXML
    private ComboBox<Carrera> cbCarrera;
    @FXML
    private ImageView ivFoto;
    @FXML
    private DatePicker dpFechaNacimiento;

    private File fotoSeleccionada;
    private IObservador observador;
    private Alumno alumnoEdicion;

    private ObservableList<Facultad> facultades;
    private ObservableList<Carrera> carreras;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configurarListenerFacultad();
        cargarInformacionFacultad();
    }

    public void inicializarDatos(IObservador observador, Alumno alumno) {
        this.observador = observador;
        alumnoEdicion = alumno;
        if (alumno != null) {
            tfMatricula.setText(alumno.getMatricula());
            tfNombre.setText(alumno.getNombre());
            tfApellidoPaterno.setText(alumno.getApellidoPaterno());
            tfApellidoMaterno.setText(alumno.getApellidoMaterno());
            tfCorreo.setText(alumno.getCorreo());
            dpFechaNacimiento.setValue(LocalDate.parse(alumno.getFechaNacimiento()));
            cargarFotoAlumno(alumno.getIdAlumno());
        }
    }
    
    private void cargarFotoAlumno(int idAlumno) {
    HashMap<String, Object> respuesta = AlumnoImp.obtenerFotoAlumno(idAlumno);
    try{
    boolean error = (boolean) respuesta.get("error");
    if (!error) {
        byte[] foto = (byte[]) respuesta.get("foto");
        if (foto != null && foto.length > 0) {
            ByteArrayInputStream inputFoto = new ByteArrayInputStream(foto);
            Image imgFoto = new Image(inputFoto);
            ivFoto.setImage(imgFoto);
        }
    } else {
        String mensaje = (String) respuesta.get("mensaje");
        if (mensaje != null) {
            Utilidades.mostrarAlertaSimple(
                "Foto de alumno",
                mensaje,
                Alert.AlertType.WARNING
            );
        }
    }
    }catch(NullPointerException e){
        e.printStackTrace();
    }
}


    @FXML
    private void clicSeleccionarFoto(ActionEvent event) {
        mostrarDialogo();
    }

    @FXML
    private void clicCancelar(ActionEvent event) {
        cerrarVentana();
    }

    @FXML
    private void clicGuardar(ActionEvent event) {
        if (sonCamposValidos()) {
            registrarAlumno();
        }
    }
    
    
    private void mostrarDialogo() {
        FileChooser dialogoSeleccion = new FileChooser();
        dialogoSeleccion.setTitle("Selecciona una foto");
        FileChooser.ExtensionFilter filtroImg = new FileChooser.ExtensionFilter("Imágenes (*.png, *.jpg)", "*.png", "*.PNG", "*.jpg", "*.JPG");
        dialogoSeleccion.getExtensionFilters().add(filtroImg);
        fotoSeleccionada = dialogoSeleccion.showOpenDialog(tfNombre.getScene().getWindow());
        if (fotoSeleccionada != null) {
            mostrarFoto(fotoSeleccionada);
        }

    }

    private void mostrarFoto(File foto) {
        try {
            BufferedImage bufferImg = ImageIO.read(foto);
            Image imagen = SwingFXUtils.toFXImage(bufferImg, null);
            ivFoto.setImage(imagen);
        } catch (IOException e) {
            Utilidades.mostrarAlertaSimple("Error en el archivo", "Lo sentimos la imagen no puede cargarse, por favor seleccione otro archivo", Alert.AlertType.ERROR);
        }
    }

    private void cargarInformacionFacultad() {
        HashMap<String, Object> respuesta = CatalogoImp.obtenerFacultades();
        if (!(boolean) respuesta.get("error")) {
            List<Facultad> facultadesBD = (List<Facultad>) respuesta.get("facultades");
            ObservableList<Facultad> facultades = FXCollections.observableArrayList();
            facultades.addAll(facultadesBD);
            cbFacultad.setItems(facultades);
        } else {
            Utilidades.mostrarAlertaSimple("Error al cargar las facultades",
                    respuesta.get("mensaje").toString(), Alert.AlertType.ERROR);
        }
    }

    private void configurarListenerFacultad() {
        cbFacultad.valueProperty().addListener(new ChangeListener<Facultad>() {
            @Override
            public void changed(ObservableValue<? extends Facultad> observable, Facultad oldValue,
                    Facultad newValue) {
                if (newValue != null) {
                    cargarInformacionCarrera(newValue.getIdFacultad());
                }
            }
        });
    }

    private void cargarInformacionCarrera(int idFacultad) {
        HashMap<String, Object> respuesta = CatalogoImp.obtenerCarrerasFacultad(idFacultad);
        if (!(boolean) respuesta.get("error")) {
            List<Carrera> carrerasBD = (List<Carrera>) respuesta.get("carreras");
            ObservableList<Carrera> carreras = FXCollections.observableArrayList();
            carreras.addAll(carrerasBD);
            cbCarrera.setItems(carreras);
        } else {
            Utilidades.mostrarAlertaSimple("Error al cargar las carreras",
                    respuesta.get("mensaje").toString(), Alert.AlertType.ERROR);
        }
    }

    private boolean sonCamposValidos() {
        boolean valido = true;
        String mensajeError = "Se encontraron los siguientes campos faltantes:\n ";

        if (tfNombre.getText() == null || tfNombre.getText().trim().isEmpty()) {
            valido = false;
            mensajeError += "Nombre del alumno requerido.\n";
        }
        if (tfApellidoPaterno.getText() == null || tfApellidoPaterno.getText().trim().isEmpty()) {
            valido = false;
            mensajeError += "Apellido Paterno del alumno requerido.\n";
        }
        if (tfApellidoMaterno.getText() == null || tfApellidoMaterno.getText().trim().isEmpty()) {
            valido = false;
            mensajeError += "Apellido Materno del alumno requerido.\n";
        }
        if (tfMatricula.getText() == null || tfMatricula.getText().trim().isEmpty()) {
            valido = false;
            mensajeError += "Matrícula del alumno requerida.\n";
        }
        if (tfCorreo.getText() == null || tfCorreo.getText().trim().isEmpty()) {
            valido = false;
            mensajeError += "Correo del alumno requerido.\n";
        }
        if (dpFechaNacimiento.getValue() == null) {
            valido = false;
            mensajeError += "Fecha de nacimiento requerida.\n";
        }
        if (cbFacultad.getSelectionModel().isEmpty()) {
            valido = false;
            mensajeError += "Facultad requerida.\n";
        }
        if (cbCarrera.getSelectionModel().isEmpty()) {
            valido = false;
            mensajeError += "Carrera requerida.\n";
        }

        if (alumnoEdicion == null) {
            boolean sinFotoArchivo = (fotoSeleccionada == null);
            boolean sinFotoVista = (ivFoto.getImage() == null);
            if (sinFotoArchivo && sinFotoVista) {
                valido = false;
                mensajeError += "Fotografía del alumno requerida.\n";
            }
        }

        if (!valido) {
            Utilidades.mostrarAlertaSimple("Campos vacíos", mensajeError, Alert.AlertType.WARNING);
        }
        return valido;
    }

    private Alumno obtenerAlumno() throws IOException {
        Alumno alumno = new Alumno();
        alumno.setNombre(tfNombre.getText());
        alumno.setApellidoPaterno(tfApellidoPaterno.getText());
        alumno.setApellidoMaterno(tfApellidoMaterno.getText());
        alumno.setMatricula(tfMatricula.getText());
        alumno.setFechaNacimiento(dpFechaNacimiento.getValue().toString());
        Carrera carrera = cbCarrera.getSelectionModel().getSelectedItem();
        alumno.setIdCarrera(carrera.getIdCarrera());
        byte[] fotoBytes = Files.readAllBytes(fotoSeleccionada.toPath());
        alumno.setFoto(fotoBytes); 
        return alumno;
    }

    private void registrarAlumno() {
        try {
            Alumno alumno = obtenerAlumno();
            Respuesta respuesta = AlumnoImp.registrarAlumno(alumno);
            if (!respuesta.isError()) {
                Utilidades.mostrarAlertaSimple("Alumno registrado", respuesta.getMensaje(), Alert.AlertType.INFORMATION);
                observador.notificarOperacionExitosa("registrar", alumno.getNombre());
                cerrarVentana();
            } else {
                Utilidades.mostrarAlertaSimple("Error al guardar", respuesta.getMensaje(), Alert.AlertType.ERROR);
            }
        } catch (IOException e) {
            Utilidades.mostrarAlertaSimple("Error con la foto", "La foto seleccionada no puede ser gaurdada por favor intenta con otra fotogtafia", Alert.AlertType.ERROR);
        }
    }

    private void cerrarVentana() {
        ((Stage) tfNombre.getScene().getWindow()).close();
    }
}
