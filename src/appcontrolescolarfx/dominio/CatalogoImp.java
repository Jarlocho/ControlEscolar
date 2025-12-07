/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package appcontrolescolarfx.dominio;

import appcontrolescolarfx.modelo.ConexionBD;
import appcontrolescolarfx.modelo.dao.CatalogoDAO;
import appcontrolescolarfx.modelo.dao.pojo.Carrera;
import appcontrolescolarfx.modelo.dao.pojo.Facultad;
import appcontrolescolarfx.modelo.dao.pojo.Rol;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;

/**
 *
 * @author HP
 */
public class CatalogoImp {

    public static HashMap<String, Object> obtenerRolesProfesores() {
        HashMap<String, Object> respuesta = new LinkedHashMap<>();
        try {
            ResultSet resultado = CatalogoDAO.obtenerRoles(ConexionBD.abrirConexionBD());
            ArrayList<Rol> roles = new ArrayList<>();
            while (resultado.next()) {
                Rol rol = new Rol();
                rol.setIdRol(resultado.getInt("idRol"));
                rol.setRol(resultado.getString("rol"));
                roles.add(rol);
            }
            ConexionBD.cerrarConexionBD();
            respuesta.put("error", false);
            respuesta.put("roles", roles);
        } catch (SQLException e) {
            respuesta.put("error", true);
            respuesta.put("mensaje", e.getMessage());
        }
        return respuesta;

    }

    public static HashMap<String, Object> obtenerFacultades() {
        HashMap<String, Object> respuesta = new LinkedHashMap<>();
        try {
            ResultSet resultado
                    = CatalogoDAO.obtenerFacultades(ConexionBD.abrirConexionBD());
            List<Facultad> facultades = new ArrayList<>();
            while (resultado.next()) {
                Facultad facultad = new Facultad();
                facultad.setIdFacultad(resultado.getInt("idFacultad"));
                facultad.setFacultad(resultado.getString("facultad"));
                facultades.add(facultad);
            }
            ConexionBD.cerrarConexionBD();
            respuesta.put("error", false);
            respuesta.put("facultades", facultades);
        } catch (SQLException e) {
            respuesta.put("error", true);
            respuesta.put("mensaje", e.getMessage());
        }
        return respuesta;
    }

    public static HashMap<String, Object> obtenerCarrerasFacultad(int idFacultad) {
        HashMap<String, Object> respuesta = new LinkedHashMap<>();
        try {
            ResultSet resultado
                    = CatalogoDAO.obtenerCarrerasFacultad(ConexionBD.abrirConexionBD(), idFacultad);
            List<Carrera> carreras = new ArrayList<>();
            while (resultado.next()) {
                Carrera carrera = new Carrera();
                carrera.setIdCarrera(resultado.getInt("idCarrera"));
                carrera.setCarrera(resultado.getString("carrera"));
                carreras.add(carrera);
            }
            ConexionBD.cerrarConexionBD();
            respuesta.put("error", false);
            respuesta.put("carreras", carreras);
        } catch (SQLException e) {
            respuesta.put("error", true);
            respuesta.put("mensaje", e.getMessage());
        }
        return respuesta;
    }

}
