package application.controllers;

import java.net.URL;
import java.sql.SQLException;
import java.util.ResourceBundle;

import application.Squadra;
import application.database.SquadreDAO;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.event.ActionEvent;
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

public class UpdateSquadraController implements Initializable {
	
	private int id;
	
	@FXML
	private TextField new_nome_field;
	
	@FXML
	private TextField new_note_field;
	
	@FXML
	private TextField new_punti_field;
	
	@FXML
	private Button edit_squadra_button;
	
	
	public UpdateSquadraController() {
		
	}
	

	@Override
	public void initialize(URL location, ResourceBundle resources) {
		
		// force the field to be numeric only
		new_punti_field.textProperty().addListener(new ChangeListener<String>() {
		    @Override
		    public void changed(ObservableValue<? extends String> observable, String oldValue, 
		        String newValue) {
		        if (!newValue.matches("\\d*")) {
		        	new_punti_field.setText(newValue.replaceAll("[^\\d]", ""));
		        }
		    }
		});
		
		new_nome_field.setOnKeyPressed(new EventHandler<KeyEvent>() {
			@Override
			public void handle(KeyEvent ke) {
				if (ke.getCode().equals(KeyCode.ENTER)) {
					try {
						updateSquadra(new ActionEvent());
					}
					catch (SQLException e) {
						e.printStackTrace();
					}
				}
			}
		});
		
		new_note_field.setOnKeyPressed(new EventHandler<KeyEvent>() {
			@Override
			public void handle(KeyEvent ke) {
				if (ke.getCode().equals(KeyCode.ENTER)) {
					try {
						if (!new_nome_field.getText().equals("")) {
							updateSquadra(new ActionEvent());
						}
					}
					catch (SQLException e) {
						e.printStackTrace();
					}
				}
			}
		});
	}
	
	public void populateFields(int id, String old_nome, String old_note, int old_punti) {
		this.id = id;
		new_nome_field.setText(old_nome);
		new_note_field.setText(old_note);
		new_punti_field.setText(old_punti + "");
	
	}
	
	@FXML
	private void updateSquadra(ActionEvent event) throws SQLException {
		String new_nome = new_nome_field.getText();
		
		if (new_nome.equals("")) {
			Alert alert = new Alert(AlertType.WARNING);
			alert.setTitle("Attenzione");
			alert.setHeaderText(null);
			alert.setContentText("Nome della squadra mancante!");
			
			alert.show();
			new_nome_field.requestFocus();
		}
		else {
			String new_note = new_note_field.getText();
			String new_punti = new_punti_field.getText();
			
			if (new_punti.equals("") || new_punti.contains(",") || new_punti.contains(".")) {
				Alert alert = new Alert(AlertType.WARNING);
				alert.setTitle("Attenzione");
				alert.setHeaderText(null);
				alert.setContentText("Punti della squadra non validi!");
				
				alert.show();
				new_punti_field.requestFocus();
			}
			else {
				int new_punti_int = Integer.parseInt(new_punti);
				
				Squadra s = new Squadra(id, new_nome, new_note, new_punti_int);
				
				SquadreDAO squadreDAO = new SquadreDAO();
				squadreDAO.updateSquadraById(s);
				
				Stage stage = (Stage)edit_squadra_button.getScene().getWindow();
				stage.close();
			}
		}
	}

}
