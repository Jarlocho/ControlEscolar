/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package appcontrolescolarfx.modelo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 *
 * @author HP
 */
public class CatalogoDAO {

    public static ResultSet obtenerRoles(Connection conexionBD) throws SQLException {
        if (conexionBD != null) {
            String consulta = "select * from rol;";
            PreparedStatement sentencia = conexionBD.prepareStatement(consulta);
            sentencia.executeQuery();
            ResultSet resultado = sentencia.executeQuery();
            return resultado;
        }
        throw new SQLException("No hay conexión a la base de datos");
    }

    public static ResultSet obtenerFacultades(Connection conexionBD) throws SQLException {
        if (conexionBD != null) {
            String consulta = "SELECT * FROM facultad";
            PreparedStatement sentencia = conexionBD.prepareStatement(consulta);
            return sentencia.executeQuery();
        }
        throw new SQLException("Lo sentimos no hay conexión a la base de datos.");
    }

    public static ResultSet obtenerCarrerasFacultad(Connection conexionBD, int idFacultad) throws SQLException {
        if (conexionBD != null) {
            String consulta = "SELECT idCarrera, carrera FROM carrera WHERE idFacultad = ?";
            PreparedStatement sentencia = conexionBD.prepareStatement(consulta);
            sentencia.setInt(1, idFacultad);
            return sentencia.executeQuery();
        }
        throw new SQLException("Lo sentimos no hay conexión a la base de datos.");
    }

}
