package com.example.tecnoescapebike

import java.sql.Connection
import java.sql.DriverManager

class ConexionMySQL {
    private val url = "jdbc:mysql://10.0.2.2:3306/tecnoescapebike?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"

    private val usuario = "george"
    private val clave = "george"

    fun conexion(): Connection {
        Class.forName("com.mysql.jdbc.Driver")
        return DriverManager.getConnection(url, usuario, clave)
    }
}