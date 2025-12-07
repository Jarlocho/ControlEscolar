/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package appcontrolescolarfx.dominio;

import appcontrolescolarfx.modelo.ConexionBD;
import appcontrolescolarfx.modelo.dao.AutenticacionDAO;
import appcontrolescolarfx.modelo.dao.pojo.Profesor;
import java.sql.*;
import java.util.*;

/**
 *
 * @author HP
 */
public class AutenticacionImp {

    public static HashMap<String, Object> verificarSesionProfesor(String noPersonal, String password) {
        HashMap<String, Object> respuesta = new LinkedHashMap<>();
        try {
            ResultSet resultado = AutenticacionDAO.autenticarUsuario(noPersonal, password, ConexionBD.abrirConexionBD());
            if (resultado.next()) {
                //Credenciales correctas
                Profesor profesorSesion = new Profesor();
                profesorSesion.setIdProfesor(resultado.getInt("idProfesor"));
                profesorSesion.setNombre(resultado.getString("nombre"));
                profesorSesion.setApellidoPaterno(resultado.getString("apellidoPaterno"));
                profesorSesion.setApellidoMaterno(resultado.getString("apellidoMaterno"));
                profesorSesion.setNoPersonal(resultado.getString("noPersonal"));
                profesorSesion.setIdRol(resultado.getInt("idRol"));
                profesorSesion.setRol(resultado.getString("rol"));
                respuesta.put("error", false);
                respuesta.put("mensaje", "Credenciales correctas");
                respuesta.put("profesor", profesorSesion);

            } else {
                respuesta.put("error", true);
                respuesta.put("mensaje", "Las credenciales proporcionadas son incorrectas, por favor verifica la información.");
            }
            ConexionBD.cerrarConexionBD();
        } catch (SQLException ex) {
            respuesta.put("error", true);
            respuesta.put("mensaje", ex.getMessage());
        }
        return respuesta;
    }

}
