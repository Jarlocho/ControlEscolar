/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package appcontrolescolarfx.dominio;

import appcontrolescolarfx.modelo.ConexionBD;
import appcontrolescolarfx.modelo.dao.ProfesorDAO;
import appcontrolescolarfx.modelo.dao.pojo.Profesor;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;

/**
 *
 * @author HP
 */
public class ProfesorImp {

    public static HashMap<String, Object> obtenerProfesores() {
        HashMap<String, Object> respuesta = new LinkedHashMap<>();
        try {
            ResultSet resultado = ProfesorDAO.obtenerProfesores(ConexionBD.abrirConexionBD());
            ArrayList<Profesor> profesores = new ArrayList<>();
            while (resultado.next()) {
                Profesor profesor = new Profesor();
                profesor.setIdProfesor(resultado.getInt("idProfesor"));
                profesor.setNombre(resultado.getString("nombre"));
                profesor.setApellidoPaterno(resultado.getString("apellidoPaterno"));
                profesor.setApellidoMaterno(resultado.getString("apellidoMaterno"));
                profesor.setNoPersonal(resultado.getString("noPersonal"));
                profesor.setFechaNacimiento(resultado.getString("fechaNacimiento"));
                profesor.setFechaContratacion(resultado.getString("fechaContratacion"));
                profesor.setIdRol(resultado.getInt("idRol"));
                profesor.setRol(resultado.getString("rol"));
                profesores.add(profesor);
            }
            respuesta.put("error", false);
            respuesta.put("profesores", profesores);
            ConexionBD.cerrarConexionBD();
        } catch (SQLException e) {
            respuesta.put("error", true);
            respuesta.put("mensaje", e.getMessage());
        }
        return respuesta;
    }

    public static HashMap<String, Object> registrarProfesores(Profesor profesor) {
        HashMap<String, Object> respuesta = new LinkedHashMap<>();
        try {
            int filasAfectadas = ProfesorDAO.registrarProfesores(profesor, ConexionBD.abrirConexionBD());
            if (filasAfectadas > 0) {
                respuesta.put("error", false);
                respuesta.put("mensaje", "Registro del profesor " + profesor.getNombre() + " realizado con éxito");
            } else {
                respuesta.put("error", true);
                respuesta.put("mensaje", "Hubo un error al realizar el registro");
            }
            ConexionBD.cerrarConexionBD();
        } catch (SQLException e) {
            respuesta.put("error", true);
            respuesta.put("mensaje", e.getMessage());
        }
        return respuesta;
    }

    public static HashMap<String, Object> existeNoPersonal(String noPersonal) {
        HashMap<String, Object> respuesta = new LinkedHashMap<>();
        try {
            boolean existe = ProfesorDAO.existeNoPersonal(noPersonal, ConexionBD.abrirConexionBD());
            respuesta.put("error", false);
            respuesta.put("existe", existe);
            ConexionBD.cerrarConexionBD();
        } catch (SQLException e) {
            respuesta.put("error", true);
            respuesta.put("mensaje", e.getMessage());
        }
        return respuesta;
    }

    public static HashMap<String, Object> editarProfesor(Profesor profesor) {
        HashMap<String, Object> respuesta = new LinkedHashMap<>();

        try {
            int filasAfectadas = ProfesorDAO.editarProfesor(profesor, ConexionBD.abrirConexionBD());

            if (filasAfectadas > 0) {
                respuesta.put("error", false);
                respuesta.put("mensaje", "El registro del profesor(a) " + profesor.getNombre() + " fue editada correctamente.");
            } else {
                respuesta.put("error", true);
                respuesta.put("mensaje", "Lo sentimos no se pudo editar la información del profesfor, por favor intente más tarde.");
            }

            ConexionBD.cerrarConexionBD();
        } catch (SQLException ex) {
            respuesta.put("error", true);
            respuesta.put("mensaje", ex.getMessage());
        }

        return respuesta;
    }

    public static HashMap<String, Object> eliminarProfesor(int idProfesor){
        HashMap<String, Object> respuesta = new LinkedHashMap<>();
        try {
            int filasAfectadas = ProfesorDAO.eliminarProfesor(idProfesor, ConexionBD.abrirConexionBD());
            if (filasAfectadas > 0) {
                respuesta.put("error", false);
                respuesta.put("mensaje", "El registro del profesor fue eliminado correctamente");
            } else {
                respuesta.put("error", true);
                respuesta.put("mensaje", "Lo sentimos no se pudo eliminar la información del profesfor, por favor intente más tarde.");
            }
            ConexionBD.cerrarConexionBD();
        } catch (SQLException e) {
            respuesta.put("error", true);
            respuesta.put("mensaje", e.getMessage());
        }
        return respuesta;
    }
    
    
}
