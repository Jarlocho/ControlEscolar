/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package appcontrolescolarfx.modelo.dao;

import appcontrolescolarfx.modelo.dao.pojo.Alumno;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 *
 * @author HP
 */
public class AlumnoDAO {

    public static ResultSet obtenerAlumnos(Connection conexionBD) throws SQLException {
        if (conexionBD != null) {
            String consulta
                    = "SELECT "
                    + "  alumno.idAlumno, "
                    + "  alumno.nombre, "
                    + "  alumno.apellidoPaterno, "
                    + "  alumno.apellidoMaterno, "
                    + "  alumno.matricula, "
                    + "  alumno.correo, "
                    + "  alumno.fechaNacimiento, "
                    + "  alumno.idCarrera, "
                    + "  carrera.carrera AS carrera, "
                    + "  facultad.idFacultad, "
                    + "  facultad.facultad AS facultad "
                    + "FROM alumno "
                    + "LEFT JOIN carrera  ON carrera.idCarrera = alumno.idCarrera "
                    + "LEFT JOIN facultad ON facultad.idFacultad = carrera.idFacultad";

            PreparedStatement sentencia = conexionBD.prepareStatement(consulta);
            return sentencia.executeQuery();
        }
        throw new SQLException("No hay conexión");
    }

    public static int registrar(Alumno alumno, Connection conexionBD) throws SQLException {
        if (conexionBD != null) {
            String insercion = "Insert into alumno (nombre, apellidoPaterno, apellidoMaterno, matricula, correo, fechaNacimiento, foto, idCarrera) Value(?,?,?,?,?,?,?,?)";
            PreparedStatement sentencia = conexionBD.prepareStatement(insercion);
            sentencia.setString(1, alumno.getNombre());
            sentencia.setString(2, alumno.getApellidoPaterno());
            sentencia.setString(3, alumno.getApellidoMaterno());
            sentencia.setString(4, alumno.getMatricula());
            sentencia.setString(5, alumno.getCorreo());
            sentencia.setString(6, alumno.getFechaNacimiento());
            sentencia.setBytes(7, alumno.getFoto());
            sentencia.setInt(8, alumno.getIdCarrera());
            return sentencia.executeUpdate();
        }
        throw new SQLException("No hay conexion en la base de datos");
    }
    /*
    public static int editarAlumno(Alumno alumno, Connection conexionBD){
        if(conexionBD != null){
            
        }
    }
    */
    public static ResultSet obtenerFotoPorId(int idAlumno, Connection conexionBD) throws SQLException {
        if (conexionBD != null) {
            String consulta = "SELECT foto FROM alumno WHERE idAlumno = ?";
            PreparedStatement sentencia = conexionBD.prepareStatement(consulta);
            sentencia.setInt(1, idAlumno);
            return sentencia.executeQuery();
        }
        throw new SQLException("No hay conexión");
    }

}
