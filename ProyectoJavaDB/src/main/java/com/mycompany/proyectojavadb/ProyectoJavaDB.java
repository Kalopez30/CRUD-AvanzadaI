/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.proyectojavadb;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;


/**
 *
 * @author Cheese
 */
public class ProyectoJavaDB {

    public static void main(String[] args) {
        System.out.println("=== Probando conexion a la base de datos Sql Server ===");
        Connection cn = ConexionDB.getConexion();

        if (cn != null) {
            System.out.println("Estado: Conectado y listo para trabajar");
        } else {
            return;
        }

        Scanner sc = new Scanner(System.in);
        int opcion = 0;

        try {
            while (opcion != 4) {
                System.out.println("\n=== MENU CRUD ALUMNOS ===");
                System.out.println("1. Insertar un alumno");
                System.out.println("2. Actualizar un alumno");
                System.out.println("3. Eliminar un alumno");
                System.out.println("4. Salir");
                System.out.print("Seleccione una opcion: ");
                opcion = sc.nextInt();
                sc.nextLine();

                switch (opcion) {
                    case 1:
                        System.out.println("\n1. Insertando un nuevo alumno");
                        System.out.print("Ingrese nombre: ");
                        String nombre = sc.nextLine();
                        System.out.print("Ingrese correo: ");
                        String correo = sc.nextLine();

                        String sqlInsert = "INSERT INTO Alumnos(nombre, correo) VALUES(?, ?)";
                        try (PreparedStatement psInsertar = cn.prepareStatement(sqlInsert)) {
                            psInsertar.setString(1, nombre);
                            psInsertar.setString(2, correo);

                            int filasAfectadas = psInsertar.executeUpdate();
                            if (filasAfectadas > 0) {
                                System.out.println("Alumno Ingresado Exitosamente");
                            }
                        }
                        mostrarAlumnos(cn); 
                        break;

                    case 2:
                        mostrarAlumnos(cn);
                        System.out.println("\n2. Actualizando un alumno");
                        System.out.print("Ingrese el ID del alumno a actualizar: ");
                        int idActualizar = sc.nextInt();
                        sc.nextLine();

                        System.out.print("Ingrese el nuevo nombre: ");
                        String nuevoNombre = sc.nextLine();
                        System.out.print("Ingrese el nuevo correo: ");
                        String nuevoCorreo = sc.nextLine();

                        String sqlUpdate = "UPDATE Alumnos SET nombre = ?, correo = ? WHERE id = ?";
                        try (PreparedStatement psActualizar = cn.prepareStatement(sqlUpdate)) {
                            psActualizar.setString(1, nuevoNombre);
                            psActualizar.setString(2, nuevoCorreo);
                            psActualizar.setInt(3, idActualizar);

                            int filasAfectadas = psActualizar.executeUpdate();
                            if (filasAfectadas > 0) {
                                System.out.println("Alumno Actualizado Exitosamente");
                            } else {
                                System.out.println("No se encontro un alumno con el ID: " + idActualizar);
                            }
                        }
                        mostrarAlumnos(cn);
                        break;

                    case 3:
                        mostrarAlumnos(cn);
                        System.out.println("\n3. Eliminando un alumno");
                        System.out.print("Ingrese el ID del alumno a eliminar: ");
                        int idEliminar = sc.nextInt();
                        sc.nextLine(); 

                        String sqlDelete = "DELETE FROM Alumnos WHERE id = ?";
                        try (PreparedStatement psEliminar = cn.prepareStatement(sqlDelete)) {
                            psEliminar.setInt(1, idEliminar);

                            int filasAfectadas = psEliminar.executeUpdate();
                            if (filasAfectadas > 0) {
                                System.out.println("Alumno Eliminado Exitosamente");
                            } else {
                                System.out.println("No se encontro un alumno con el ID: " + idEliminar);
                            }
                        }
                        mostrarAlumnos(cn);
                        break;

                    case 4:
                        System.out.println("Saliendo del sistema...");
                        break;

                    default:
                        System.out.println("Opcion no valida, intente de nuevo.");
                        break;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error en la verificacion: " + e.getMessage());
        } finally {
            sc.close();
            ConexionDB.cerrarConexion();
        }
    }
    public static void mostrarAlumnos(Connection cn) throws SQLException {
        System.out.println("\nConsultando en la Tabla Alumnos");
        String sqlSelect = "SELECT id, nombre, correo FROM Alumnos ORDER BY id ASC";

        try (PreparedStatement psSeleccionar = cn.prepareStatement(sqlSelect);
             ResultSet rs = psSeleccionar.executeQuery()) {

            System.out.println("====================================================");
            System.out.println("ID     |      Nombre      | Correo");
            System.out.println("====================================================");

            while (rs.next()) {
                int id = rs.getInt("id");
                String nombre = rs.getString("nombre");
                String correo = rs.getString("correo");

                System.out.printf("%-3d | %-20s | %s\n", id, nombre, correo);
                System.out.println("----------------------------------------------------");
            }
        }
    }
}
