package application.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import application.Squadra;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class SquadreDAO {
	
	Connection connection = null;
	
	public SquadreDAO() {
		try {
			connection = DBConnector.getConnection();
		}
		catch (SQLException e) {
			e.printStackTrace();
		}
	}
	
	/*** SELECT ***/
	public ObservableList<Squadra> getAllSquadreOrderByNome() throws SQLException {
		
		PreparedStatement preparedStatement = connection.prepareStatement("SELECT * FROM squadre ORDER BY nome");
		ResultSet rs = preparedStatement.executeQuery();
		
		ObservableList<Squadra> list_squadre = FXCollections.observableArrayList();
		
		while (rs.next()) {
			list_squadre.add(new Squadra(rs.getInt("id"), rs.getString("nome"), rs.getString("note"), rs.getInt("punti")));
		}
		
		return list_squadre;
	}
	
	public ObservableList<Squadra> getAllSquadreOrderByPunti() throws SQLException {
		
		PreparedStatement preparedStatement = connection.prepareStatement("SELECT * FROM squadre ORDER BY punti DESC, nome");
		ResultSet rs = preparedStatement.executeQuery();
		
		ObservableList<Squadra> list_squadre = FXCollections.observableArrayList();
		
		while (rs.next()) {
			list_squadre.add(new Squadra(rs.getInt("id"), rs.getString("nome"), rs.getString("note"), rs.getInt("punti")));
		}
		
		return list_squadre;
	}
	
	public ObservableList<String> getAllSquadreOnlyNome() throws SQLException {
		
		PreparedStatement preparedStatement = connection.prepareStatement("SELECT nome FROM squadre ORDER BY nome");
		ResultSet rs = preparedStatement.executeQuery();
		
		ObservableList<String> list_nomi = FXCollections.observableArrayList();
		
		while (rs.next()) {
			list_nomi.add(rs.getString("nome"));
		}
		
		return list_nomi;
	}
	
	public Squadra getSquadraById(int id) throws SQLException {
		
		PreparedStatement preparedStatement = connection.prepareStatement("SELECT * FROM squadre WHERE id=?");
		preparedStatement.setInt(1, id);
		
		ResultSet rs = preparedStatement.executeQuery();
		
		if (rs != null) {
			rs.next();
			return new Squadra(rs.getInt("id"), rs.getString("nome"), rs.getString("note"), rs.getInt("punti"));
		}
		else {
			return null;
		}
	}
	
	public int getIdSquadraByNome(String nome) throws SQLException {
		PreparedStatement preparedStatement = connection.prepareStatement("SELECT id FROM squadre WHERE nome=?");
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
	
	public int getPointsById(int id) throws SQLException {
		PreparedStatement preparedStatement = connection.prepareStatement("SELECT punti FROM squadre WHERE id=?");
		preparedStatement.setInt(1, id);
		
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
	public int removeSquadraById(int id) throws SQLException {
		
		PreparedStatement preparedStatement = connection.prepareStatement("DELETE FROM squadre WHERE id=?");
		preparedStatement.setInt(1, id);
		
		return preparedStatement.executeUpdate();
	}
	
	
	/*** UPDATE ***/
	public void updateSquadraById(Squadra s) throws SQLException {
		
		PreparedStatement preparedStatement = connection.prepareStatement("UPDATE squadre SET nome=?, note=?, punti=? WHERE id=?");
		preparedStatement.setString(1, s.getNome());
		preparedStatement.setString(2, s.getNote());
		preparedStatement.setInt(3, s.getPunti());
		preparedStatement.setInt(4, s.getId());
		
		preparedStatement.executeUpdate();
	}
	
	public void updatePuntiSquadraById(int id, int punti) throws SQLException {
		
		PreparedStatement preparedStatement = connection.prepareStatement("UPDATE squadre SET punti=punti+? WHERE id=?");
		preparedStatement.setInt(1, punti);
		preparedStatement.setInt(2, id);
		
		preparedStatement.executeUpdate();
	}
	
	public void subtractPointByNomeSquadra(String nomeSquadra, int pointsToSubtract) throws SQLException {
		PreparedStatement preparedStatement = connection.prepareStatement("UPDATE squadre SET punti=punti-? WHERE nome=?");
		preparedStatement.setInt(1, pointsToSubtract);
		preparedStatement.setString(2, nomeSquadra);
		preparedStatement.executeUpdate();
	}
	
	/*** INSERT ***/
	public void addSquadra(String nome, String note, int punti) throws SQLException {
		
		PreparedStatement preparedStatement = connection.prepareStatement("INSERT INTO squadre (nome,note,punti) VALUES (?,?,?)");
		preparedStatement.setString(1, nome);
		preparedStatement.setString(2, note);
		preparedStatement.setInt(3, punti);
		
		preparedStatement.executeUpdate();
	}
}
