package application.database;

import java.io.FileNotFoundException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import application.Bevanda;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class BevandeDAO {
	
	Connection connection = null;
	
	public BevandeDAO() {
		try {
			connection = DBConnector.getConnection();
		}
		catch (SQLException e) {
			e.printStackTrace();
		}
	}
	
	
	/*** SELECT ***/
	public ObservableList<Bevanda> getAllBevandeOrderByNome() throws SQLException {
		
		PreparedStatement preparedStatement = connection.prepareStatement("SELECT * FROM bevande ORDER BY nome");
		ResultSet rs = preparedStatement.executeQuery();
		
		ObservableList<Bevanda> list_bevande = FXCollections.observableArrayList();
		
		while (rs.next()) {
			list_bevande.add(new Bevanda(rs.getInt("id"), rs.getString("nome"), rs.getInt("punti")));
		}
		
		return list_bevande;
	}
	
	public Bevanda getBevandaById(int id) throws SQLException, FileNotFoundException {
		
		PreparedStatement preparedStatement = connection.prepareStatement("SELECT * FROM bevande WHERE id=?");
		preparedStatement.setInt(1, id);
		ResultSet rs = preparedStatement.executeQuery();
		
		if (rs.getRow() == 1) {
			return new Bevanda(rs.getInt("id"), rs.getString("nome"), rs.getInt("punti"));
		}
		else {
			return null;
		}
	}
	
	public ObservableList<String> getAllBevandeOnlyNome() throws SQLException {
		
		PreparedStatement preparedStatement = connection.prepareStatement("SELECT nome FROM bevande ORDER BY nome");
		ResultSet rs = preparedStatement.executeQuery();
		
		ObservableList<String> list_nomi = FXCollections.observableArrayList();
		
		while (rs.next()) {
			list_nomi.add(rs.getString("nome"));
		}
		
		return list_nomi;
	}
	
	public Map<String, Integer> getAllBevandeMap() throws SQLException {
		
		Map<String, Integer> map = new HashMap<String, Integer>();
		
		PreparedStatement preparedStatement = connection.prepareStatement("SELECT nome,punti FROM bevande");
		ResultSet rs = preparedStatement.executeQuery();
		
		while (rs.next()) {
			map.put(rs.getString("nome"), rs.getInt("punti"));
		}
		
		return map;
	}
	
	public int getIdByNome(String nome) throws SQLException {
		PreparedStatement preparedStatement = connection.prepareStatement("SELECT id FROM bevande WHERE nome=?");
		preparedStatement.setString(1, nome);
		
		ResultSet rs = preparedStatement.executeQuery();
		
		if (rs != null) {
			rs.next();
			return rs.getInt("id");
		}
		else {
			return -1;
		}
	}
	
	public int getPuntiByNome(String nome) throws SQLException {
		PreparedStatement preparedStatement = connection.prepareStatement("SELECT punti FROM bevande WHERE nome=?");
		preparedStatement.setString(1, nome);
		
		ResultSet rs = preparedStatement.executeQuery();
		
		if (rs != null) {
			rs.next();
			return rs.getInt("punti");
		}
		else {
			return -1;
		}
	}
	
	/*** DELETE ***/
	public int removeBevandaById(int id) throws SQLException {
		
		PreparedStatement preparedStatement = connection.prepareStatement("DELETE FROM bevande WHERE id=?");
		preparedStatement.setInt(1, id);
		
		return preparedStatement.executeUpdate();
	}
	
	
	/*** UPDATE ***/
	public void updateBevandaById(Bevanda b) throws SQLException {
		
		PreparedStatement preparedStatement = connection.prepareStatement("UPDATE bevande SET nome=?, punti=? WHERE id=?");
		preparedStatement.setString(1, b.getNome());
		preparedStatement.setInt(2, b.getPunti());
		preparedStatement.setInt(3, b.getId());
		
		preparedStatement.executeUpdate();
	}
	

	/*** INSERT ***/
	public void addBevanda(String nome, int punti) throws SQLException {
		
		PreparedStatement preparedStatement = connection.prepareStatement("INSERT INTO bevande (nome,punti) VALUES (?,?)");
		preparedStatement.setString(1, nome);
		preparedStatement.setInt(2, punti);
		
		preparedStatement.executeUpdate();
	}
}
