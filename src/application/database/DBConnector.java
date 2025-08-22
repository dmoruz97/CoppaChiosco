package application.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnector {

	private final static String jdbcURL =  "jdbc:mysql://localhost/coppachiosco?useUnicode=true&characterEncoding=utf8&useSSL=false&useLegacyDatetimeCode=false&serverTimezone=UTC";
	private final static String userDB = "root";
	private final static String passDB = "root";	// root
	
	public DBConnector() {
		
	}

	public static Connection getConnection() throws SQLException {
		try {
			Class.forName("com.mysql.jdbc.Driver");
		} catch (ClassNotFoundException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		Connection connection = DriverManager.getConnection(jdbcURL, userDB, passDB);
		
		return connection;
	}
	
}
