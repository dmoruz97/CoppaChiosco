package application.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import application.Storico;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class StoriciDAO {

	Connection connection = null;
	
	public StoriciDAO() {
		try {
			connection = DBConnector.getConnection();
		}
		catch (SQLException e) {
			e.printStackTrace();
		}
	}
	
	/*** SELECT ***/
	public ObservableList<Storico> getAllStorici() throws SQLException, ParseException {
		PreparedStatement preparedStatement = connection.prepareStatement("SELECT * FROM storici ORDER BY nomesquadra,giorno,ora,nomebevanda,puntiold,puntinow");
		ResultSet rs = preparedStatement.executeQuery();
		
		ObservableList<Storico> list_storici = FXCollections.observableArrayList();
		
		while (rs.next()) {
			//Date giorno = new SimpleDateFormat("dd/MM/yyyy").parse(rs.getDate("giorno").toString());
			//Time ora = new SimpleDateFormat("HH:mm").parse(rs.getTime("ora").toString());
			Date giorno = rs.getDate("giorno");
			Time ora = rs.getTime("ora");
			list_storici.add(new Storico(rs.getInt("id"), rs.getInt("idsquadra"), rs.getInt("idbevanda"), rs.getString("nomesquadra"), rs.getString("nomebevanda"), rs.getInt("quantitabevanda"), rs.getInt("puntibevanda"), giorno, ora, rs.getInt("puntiold"), rs.getInt("puntinow"), rs.getBoolean("fromtot")));
		}
		
		return list_storici;
	}
	
	public ObservableList<Storico> getAllStoricoByNomeSquadra(String nome) throws SQLException, ParseException {
		PreparedStatement preparedStatement = connection.prepareStatement("SELECT * FROM storici WHERE nomesquadra=?"); // ORDER BY giorno,ora,puntiold,puntinow,nomebevanda");
		preparedStatement.setString(1, nome);
		ResultSet rs = preparedStatement.executeQuery();
		
		ObservableList<Storico> list_storici = FXCollections.observableArrayList();
		
		while (rs.next()) {			
			//Date giorno = new SimpleDateFormat("dd/MM/yyyy").parse(rs.getDate("giorno").toString());
			//Time ora = new SimpleDateFormat("HH:mm").parse(rs.getTime("ora").toString());
			Date giorno = rs.getDate("giorno");
			Time ora = rs.getTime("ora");
			list_storici.add(new Storico(rs.getInt("id"), rs.getInt("idsquadra"), rs.getInt("idbevanda"), rs.getString("nomesquadra"), rs.getString("nomebevanda"), rs.getInt("quantitabevanda"), rs.getInt("puntibevanda"), giorno, ora, rs.getInt("puntiold"), rs.getInt("puntinow"), rs.getBoolean("fromtot")));
		}
		
		return list_storici;
	}
	
	public ObservableList<Integer> getAllPuntiNewByNomeSquadra(String nome) throws SQLException {
		PreparedStatement preparedStatement = connection.prepareStatement("SELECT puntinow FROM storici WHERE nomesquadra=? ORDER BY puntinow");
		preparedStatement.setString(1, nome);
		ResultSet rs = preparedStatement.executeQuery();
		
		ObservableList<Integer> list_punti_now = FXCollections.observableArrayList();
		
		while (rs.next()) {
			list_punti_now.add(rs.getInt("puntinow"));
		}
		
		return list_punti_now;
	}
	
	public ArrayList<Integer> getIdGreaterThanIdRemovedByNomeSquadra(int idsquadra, int id) throws SQLException {
		PreparedStatement preparedStatement = connection.prepareStatement("SELECT id FROM storici WHERE id>? AND idsquadra=?");
		preparedStatement.setInt(1, id);
		preparedStatement.setInt(2, idsquadra);
		ResultSet rs = preparedStatement.executeQuery();
		
		ArrayList<Integer> list_id = new ArrayList<Integer>();
		
		while (rs.next()) {
			list_id.add(rs.getInt("id"));
		}
		
		return list_id;
	}
	
	public int getPuntiNowById(int id) throws SQLException {
		PreparedStatement preparedStatement = connection.prepareStatement("SELECT puntinow FROM storici WHERE id=?");
		preparedStatement.setInt(1, id);
		ResultSet rs = preparedStatement.executeQuery();
		
		int punti = 0;
		while (rs.next()) {
			punti = rs.getInt("puntinow");
		}
		
		return punti;
	}
	
	public List<Storico> getLastStoriciByNomeSquadra(String nomeSquadra) throws SQLException {
		PreparedStatement preparedStatement = connection.prepareStatement(
				"SELECT * FROM storici where nomesquadra=? " + 
				"AND giorno = (SELECT MAX(giorno) from storici where nomesquadra=?) " + 
				"AND ora = (SELECT MAX(ora) from storici where nomesquadra=? " +
							"AND giorno = (SELECT MAX(giorno) from coppachiosco.storici where nomesquadra=?)" +
							")"
		);
		preparedStatement.setString(1, nomeSquadra);
		preparedStatement.setString(2, nomeSquadra);
		preparedStatement.setString(3, nomeSquadra);
		preparedStatement.setString(4, nomeSquadra);
		
		ResultSet rs = preparedStatement.executeQuery();
		
		List<Storico> listStorici = new ArrayList<Storico>();
		
		while (rs.next()) {
			listStorici.add(new Storico(rs.getInt("id"), rs.getInt("idsquadra"), rs.getInt("idbevanda"), 
					rs.getString("nomesquadra"), rs.getString("nomebevanda"),
					rs.getInt("quantitabevanda"), rs.getInt("puntibevanda"),
					rs.getDate("giorno"), rs.getTime("ora"),
					rs.getInt("puntiold"), rs.getInt("puntinow"), rs.getBoolean("fromtot")));
		}
		
		return listStorici;
	}
	
	/*** DELETE ***/
	public int removeStoricoById(int id) throws SQLException {
		PreparedStatement preparedStatement = connection.prepareStatement("DELETE FROM storici WHERE id=?");
		preparedStatement.setInt(1, id);
		
		return preparedStatement.executeUpdate();
	}
	
	/*** UPDATE ***/
	public void updateNextStoriciById(int id, int pointsToBeSubtracted) throws SQLException {
		PreparedStatement preparedStatement = connection.prepareStatement("UPDATE storici SET puntiold=puntiold-?, puntinow=puntinow-?  WHERE id=?");
		preparedStatement.setInt(1, pointsToBeSubtracted);
		preparedStatement.setInt(2, pointsToBeSubtracted);
		preparedStatement.setInt(3, id);
		
		preparedStatement.executeUpdate();
	}
	
	public void updatePuntiSquadraByIdSquadra(int punti, int idsquadra) throws SQLException {
		PreparedStatement preparedStatement = connection.prepareStatement("UPDATE squadre SET punti=? WHERE id=?");
		preparedStatement.setInt(1, punti);
		preparedStatement.setInt(2, idsquadra);
		
		preparedStatement.executeUpdate();
	}
	
	/*** INSERT ***/
	public void addStorico(Storico s) throws SQLException {
		PreparedStatement preparedStatement = connection.prepareStatement("INSERT INTO storici (idsquadra,idbevanda,nomesquadra,nomebevanda,quantitabevanda,puntibevanda,giorno,ora,puntiold,puntinow,fromtot) VALUES (?,?,?,?,?,?,?,?,?,?,?)");
		preparedStatement.setInt(1, s.getIdsquadra());
		preparedStatement.setInt(2, s.getIdbevanda());
		preparedStatement.setString(3, s.getNomesquadra());
		preparedStatement.setString(4, s.getNomebevanda());
		preparedStatement.setInt(5, s.getQuantitabevanda());
		preparedStatement.setInt(6, s.getPuntibevanda());
		
		//DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");  
		//String strDate = dateFormat.format(s.getGiorno());
		preparedStatement.setDate(7, new java.sql.Date(s.getGiorno().getTime()));
		
		//DateFormat timeFormat = new SimpleDateFormat("HH:mm");  
		//String strTime = timeFormat.format(s.getGiorno());
		preparedStatement.setTime(8, s.getOra());
		
		preparedStatement.setInt(9, s.getPuntiold());
		preparedStatement.setInt(10, s.getPuntinow());
		preparedStatement.setBoolean(11, s.isFromtot());
		
		preparedStatement.executeUpdate();
	}
}
