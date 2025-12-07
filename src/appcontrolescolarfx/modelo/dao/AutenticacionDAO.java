/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package appcontrolescolarfx.modelo.dao;

import appcontrolescolarfx.modelo.ConexionBD;
import appcontrolescolarfx.modelo.dao.pojo.Profesor;
import java.sql.*;

public class AutenticacionDAO {

    public static ResultSet autenticarUsuario(String noPersonal, String password, Connection conexionBD) throws SQLException {
        Profesor profesorSesion = null;
        if (conexionBD != null) {
            //Hay conexion con la BD
            String consulta = "SELECT idProfesor, nombre, apellidoPaterno, apellidoMaterno, noPersonal, p.idRol, rol From profesor p INNER JOIN rol r ON r.idRol = p.idRol WHERE noPersonal = ? AND password = ?";
            PreparedStatement sentencia = conexionBD.prepareStatement(consulta);
            sentencia.setString(1, noPersonal);
            sentencia.setString(2, password);
            sentencia.executeQuery();
            ResultSet resultado = sentencia.executeQuery();
            return resultado;
        }
        throw new SQLException("No hay conexión a la base de datos.");

    }
}
