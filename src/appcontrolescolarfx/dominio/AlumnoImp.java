/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package appcontrolescolarfx.dominio;

import appcontrolescolarfx.modelo.ConexionBD;
import appcontrolescolarfx.modelo.dao.AlumnoDAO;
import appcontrolescolarfx.modelo.dao.pojo.Alumno;
import appcontrolescolarfx.modelo.dao.pojo.Respuesta;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;

/**
 *
 * @author HP
 */
public class AlumnoImp {

    public static HashMap<String, Object> obtenerAlumnos() {
        HashMap<String, Object> respuesta = new LinkedHashMap<>();
        try {
            ResultSet resultado = AlumnoDAO.obtenerAlumnos(ConexionBD.abrirConexionBD());
            ArrayList<Alumno> alumnos = new ArrayList<>();
            while (resultado.next()) {
                Alumno alumno = new Alumno();
                alumno.setIdAlumno(resultado.getInt("idAlumno"));
                alumno.setNombre(resultado.getString("nombre"));
                alumno.setApellidoPaterno(resultado.getString("apellidoPaterno"));
                alumno.setApellidoMaterno(resultado.getString("apellidoMaterno"));
                alumno.setMatricula(resultado.getString("matricula"));
                alumno.setCorreo(resultado.getString("correo"));
                alumno.setFechaNacimiento(resultado.getString("fechaNacimiento"));
                alumno.setIdCarrera(resultado.getInt("idCarrera"));
                alumno.setCarrera(resultado.getString("carrera"));
                alumno.setIdFacultad(resultado.getInt("idFacultad"));
                alumno.setFacultad(resultado.getString("facultad"));
                alumnos.add(alumno);
            }
            respuesta.put("error", false);
            respuesta.put("alumnos", alumnos);
            ConexionBD.cerrarConexionBD();
        } catch (SQLException e) {
            respuesta.put("error", true);
            respuesta.put("mensaje", e.getMessage());
        }
        return respuesta;
    }

    public static Respuesta registrarAlumno(Alumno alumno) {
        Respuesta respuesta = new Respuesta();
        respuesta.setError(true);
        try {
            int filasAfectadas = AlumnoDAO.registrar(alumno, ConexionBD.abrirConexionBD());
            if (filasAfectadas > 0) {
                respuesta.setError(false);
                respuesta.setMensaje("Informacion del alumno guardada correctamente");
            } else {
                respuesta.setMensaje("Lo sentimos, hubo un error al guardar la informacion del alumno");
            }
            ConexionBD.cerrarConexionBD();
        } catch (SQLException e) {
            respuesta.setMensaje(e.getMessage());
        }
        return respuesta;
    }

    public static HashMap<String, Object> obtenerFotoAlumno(int idAlumno) {
        HashMap<String, Object> respuesta = new LinkedHashMap<>();
        try {
            ResultSet resultado = AlumnoDAO.obtenerFotoPorId(idAlumno, ConexionBD.abrirConexionBD());
            byte[] foto = null;
            if (resultado.next()) {
                foto = resultado.getBytes("foto");
            }

            if (foto != null && foto.length > 0) {
                respuesta.put("error", false);
                respuesta.put("foto", foto);
                respuesta.put("idAlumno", idAlumno);
            } else {
                respuesta.put("error", true);
                respuesta.put("mensaje", "No se encontró foto para el alumno indicado.");
            }

            ConexionBD.cerrarConexionBD();
        } catch (SQLException e) {
            respuesta.put("error", true);
            respuesta.put("mensaje", e.getMessage());
        }
        return respuesta;
    }

}
