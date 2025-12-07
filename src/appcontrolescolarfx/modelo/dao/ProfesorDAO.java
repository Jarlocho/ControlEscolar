/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package appcontrolescolarfx.modelo.dao;

import appcontrolescolarfx.modelo.dao.pojo.Profesor;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLClientInfoException;
import java.sql.SQLException;

/**
 *
 * @author HP
 */
public class ProfesorDAO {

    public static ResultSet obtenerProfesores(Connection conexionBD) throws SQLException {
        if (conexionBD != null) {
            String consulta = "Select idProfesor, nombre, apellidoPaterno, apellidoMaterno, noPersonal, fechaNacimiento, fechaContratacion, profesor.idRol, rol FROM profesor INNER JOIN rol ON rol.idRol = profesor.idRol";
            PreparedStatement sentencia = conexionBD.prepareStatement(consulta);
            return sentencia.executeQuery();
        }
        throw new SQLException("No hay conexión");
    }

    public static int registrarProfesores(Profesor profesor, Connection conexionBD) throws SQLException {
        if (conexionBD != null) {
            String insercion = " INSERT INTO profesor  (nombre, apellidoPaterno, apellidoMaterno, noPersonal, password, fechaNacimiento, fechaContratacion, idRol) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement sentencia = conexionBD.prepareStatement(insercion);
            sentencia.setString(1, profesor.getNombre());
            sentencia.setString(2, profesor.getApellidoPaterno());
            sentencia.setString(3, profesor.getApellidoMaterno());
            sentencia.setString(4, profesor.getNoPersonal());
            sentencia.setString(5, profesor.getPassword());
            sentencia.setString(6, profesor.getFechaNacimiento());
            sentencia.setString(7, profesor.getFechaContratacion());
            sentencia.setInt(8, profesor.getIdRol());
            return sentencia.executeUpdate();
        }
        throw new SQLException("No hay conexion a la abse de datos.");
    }

    public static boolean existeNoPersonal(String noPersonal, Connection conexionBD) throws SQLException {
        if (conexionBD != null) {
            String consulta = "SELECT 1 FROM profesor WHERE noPersonal = ? LIMIT 1";
            PreparedStatement sentencia = conexionBD.prepareStatement(consulta);
            sentencia.setString(1, noPersonal);
            ResultSet resultado = sentencia.executeQuery();
            return resultado.next();
        }
        throw new SQLException("No hay conexión");
    }

    public static int editarProfesor(Profesor profesor, Connection conexionBD) throws SQLException {
        if (conexionBD != null) {
            String edicion = "UPDATE profesor SET nombre = ?, apellidoPaterno = ?, apellidoMaterno = ?, password = COALESCE(?, password), fechaNacimiento = ?, fechaContratacion = ?, idRol = ? WHERE idProfesor = ?";
            PreparedStatement sentencia = conexionBD.prepareStatement(edicion);
            sentencia.setString(1, profesor.getNombre());
            sentencia.setString(2, profesor.getApellidoPaterno());
            sentencia.setString(3, profesor.getApellidoMaterno());
            sentencia.setString(4, profesor.getPassword()); 
            sentencia.setString(5, profesor.getFechaNacimiento());
            sentencia.setString(6, profesor.getFechaContratacion());
            sentencia.setInt(7, profesor.getIdRol());
            sentencia.setInt(8, profesor.getIdProfesor());
            return sentencia.executeUpdate();
        }
        throw new SQLException("No hay conexión a la base de datos");
    }

    public static int eliminarProfesor(int idProfesor, Connection conexionBD) throws SQLException{
        if(conexionBD != null){
            String eliminacion = "Delete from profesor where idProfesor = ?";
            PreparedStatement sentencia = conexionBD.prepareStatement(eliminacion);
            sentencia.setInt(1, idProfesor);
            return sentencia.executeUpdate();
        }
        throw  new SQLException("No hay conexion a la base de datos");
    }
}
