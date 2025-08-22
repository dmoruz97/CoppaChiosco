package application.controllers;

import java.net.URL;
import java.sql.SQLException;
import java.util.ResourceBundle;

import application.Bevanda;
import application.database.BevandeDAO;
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

public class UpdateBevandaController implements Initializable {
	
	private int id;
	
	@FXML
	private TextField new_nome_field;
	
	@FXML
	private TextField new_punti_field;
	
	@FXML
	private Button edit_bevanda_button;
	
	
	public UpdateBevandaController() {
		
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
		
		new_punti_field.setOnKeyPressed(new EventHandler<KeyEvent>() {
			@Override
			public void handle(KeyEvent ke) {
				if (ke.getCode().equals(KeyCode.ENTER)) {
					try {
						updateBevanda(new ActionEvent());
					}
					catch (SQLException e) {
						e.printStackTrace();
					}
				}
			}
		});
	}
	
	public void populateFields(int id, String old_nome, int old_punti) {
		this.id = id;
		new_nome_field.setText(old_nome);
		new_punti_field.setText(old_punti + "");
	
	}
	
	@FXML
	private void updateBevanda(ActionEvent event) throws SQLException {
		String new_nome = new_nome_field.getText();
		if (new_nome.equals("")) {
			Alert alert = new Alert(AlertType.WARNING);
			alert.setTitle("Attenzione");
			alert.setHeaderText(null);
			alert.setContentText("Nome della bevanda mancante!");
			
			alert.show();
			new_nome_field.requestFocus();
		}
		else {
			String new_punti = new_punti_field.getText();
			
			if (new_punti.equals("") || new_punti.contains(",") || new_punti.contains(".")) {
				Alert alert = new Alert(AlertType.WARNING);
				alert.setTitle("Attenzione");
				alert.setHeaderText(null);
				alert.setContentText("Punti della bevanda non validi!");
				
				alert.show();
				new_punti_field.requestFocus();
			}
			else {
				int new_punti_int = Integer.parseInt(new_punti);
				
				Bevanda b = new Bevanda(id, new_nome, new_punti_int);
				
				BevandeDAO bevandeDAO = new BevandeDAO();
				bevandeDAO.updateBevandaById(b);
				
				Stage stage = (Stage)edit_bevanda_button.getScene().getWindow();
				stage.close();
			}
		}
	}

}
