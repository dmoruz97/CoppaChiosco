package application.controllers;

import java.net.URL;
import java.sql.SQLException;
import java.util.ResourceBundle;

import application.database.BevandeDAO;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;

public class AddBevandaController implements Initializable {

	@FXML
	private TextField nome_field;
	
	@FXML
	private TextField punti_field;
	
	@FXML
	private Button add_bevanda_button;
	
	public AddBevandaController() {
		
	}
	
	@Override
	public void initialize(URL location, ResourceBundle resources) {
		// force the field to be numeric only
		punti_field.textProperty().addListener(new ChangeListener<String>() {
		    @Override
		    public void changed(ObservableValue<? extends String> observable, String oldValue, 
		        String newValue) {
		        if (!newValue.matches("\\d*")) {
		        	//!newValue.matches("\\d{0,3}([\\,]\\d{0,2})?"))
		        	punti_field.setText(newValue.replaceAll("[^\\d]", ""));
		        }
		    }
		});
		punti_field.setText("0");
		
		punti_field.setOnKeyPressed(new EventHandler<KeyEvent>() {
			@Override
			public void handle(KeyEvent ke) {
				if (ke.getCode().equals(KeyCode.ENTER)) {
					try {
						addBevanda();
					}
					catch (SQLException e) {
						e.printStackTrace();
					}
				}
			}
		});
	}
	
	@FXML
	private void addBevanda() throws SQLException {
		String nome = nome_field.getText();
		
		if (nome.equals("")) {
			Alert alert = new Alert(AlertType.WARNING);
			alert.setTitle("Attenzione");
			alert.setHeaderText(null);
			alert.setContentText("Nome della bevanda mancante!");
			
			alert.show();
		}
		else {
			String punti = punti_field.getText();
			
			int punti_int = Integer.parseInt(punti);
			
			BevandeDAO bevandeDAO = new BevandeDAO();
			bevandeDAO.addBevanda(nome, punti_int);
			
			Stage stage = (Stage)add_bevanda_button.getScene().getWindow();
			stage.close();
		}
	}
}
