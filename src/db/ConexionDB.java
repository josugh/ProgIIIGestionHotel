package db;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class ConexionDB {

	private static final String CARPETA = "resources/db";
	private static final String URL = "jdbc:sqlite:" + CARPETA + "/hotel.db";

	public static Connection conectar() throws SQLException {
		new File(CARPETA).mkdirs();
		Connection con = DriverManager.getConnection(URL);
		try (Statement st = con.createStatement()) {
			st.execute("PRAGMA foreign_keys = ON");
		}
		return con;
	}
}