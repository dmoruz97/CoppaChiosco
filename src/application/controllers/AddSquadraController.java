package application.controllers;

import java.net.URL;
import java.sql.SQLException;
import java.util.ResourceBundle;

import application.database.SquadreDAO;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;

public class AddSquadraController implements Initializable {

	@FXML
	private TextField nome_field;
	
	@FXML
	private TextField note_field;
	
	@FXML
	private TextField punti_field;
	
	@FXML
	private Button add_squadra_button;
	
	public AddSquadraController() {
		
	}
	
	@Override
	public void initialize(URL location, ResourceBundle resources) {
		// force the field to be numeric only
		punti_field.textProperty().addListener(new ChangeListener<String>() {
		    @Override
		    public void changed(ObservableValue<? extends String> observable, String oldValue, 
		        String newValue) {
		        if (!newValue.matches("\\d*")) {
		        	punti_field.setText(newValue.replaceAll("[^\\d]", ""));
		        }
		    }
		});
		punti_field.setText("0");
		
		nome_field.setOnKeyPressed(new EventHandler<KeyEvent>() {
			@Override
			public void handle(KeyEvent ke) {
				if (ke.getCode().equals(KeyCode.ENTER)) {
					try {
						addSquadra();
					}
					catch (SQLException e) {
						e.printStackTrace();
					}
				}
			}
		});
		
		note_field.setOnKeyPressed(new EventHandler<KeyEvent>() {
			@Override
			public void handle(KeyEvent ke) {
				if (ke.getCode().equals(KeyCode.ENTER)) {
					try {
						if (!nome_field.getText().equals("")) {
							addSquadra();
						}
					}
					catch (SQLException e) {
						e.printStackTrace();
					}
				}
			}
		});
	}
	
	@FXML
	private void addSquadra() throws SQLException {
		String nome = nome_field.getText();
		
		if (nome.equals("")) {
			Alert alert = new Alert(AlertType.WARNING);
			alert.setTitle("Attenzione");
			alert.setHeaderText(null);
			alert.setContentText("Nome della squadra mancante!");
			
			alert.show();
		}
		else {
			String note = note_field.getText();
			String punti = punti_field.getText();
			
			int punti_int = Integer.parseInt(punti);
			
			SquadreDAO squadreDAO = new SquadreDAO();
			squadreDAO.addSquadra(nome, note, punti_int);
			
			Stage stage = (Stage)add_squadra_button.getScene().getWindow();
			stage.close();
		}
	}
}
