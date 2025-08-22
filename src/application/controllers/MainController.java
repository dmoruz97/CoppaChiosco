package application.controllers;

import java.net.URL;
import java.util.ResourceBundle;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;

public class MainController implements Initializable {

	@FXML
	private ImageView logo_image;
	
	@FXML
	private TextField username;
	
	@FXML
	private PasswordField password;
	
	@FXML
	private Label error_label;
	
	@FXML
	private Button submit_button;
	
	
	public MainController() {
		
	}
	
	@Override
	public void initialize(URL location, ResourceBundle resources) {
		// GNANCAOMO
		//logo_image.setImage(new Image("/resources/images/gnancaOmo.png"));
		
		// GNANCAVOLLEY
		//logo_image.setImage(new Image("/resources/images/gnancaVolley.png"));
		//logo_image.setScaleX(1.2);
		//logo_image.setScaleY(1.2);
		
		// GSP
		logo_image.setImage(new Image("/resources/images/gsp.png"));
	}
	
	
	@FXML
	public void login(ActionEvent event) {
		String user = username.getText();
		String pass = password.getText();
		
		// admin - admin
		if (user.equals("admin") && pass.equals("admin")) {
			try {
				Stage stage = (Stage) submit_button.getScene().getWindow();
				
				FXMLLoader loader = new FXMLLoader();
				URL fxmlUrl = getClass().getResource("/resources/fxml/admin.fxml");
				loader.setLocation(fxmlUrl);
				Parent root = loader.load();
				
				Scene scene = new Scene(root);
				scene.getStylesheets().add(getClass().getResource("/resources/css/admin.css").toExternalForm());
				
				stage.setScene(scene);
				stage.setMaximized(true);
				//stage.setFullScreen(true);
				stage.show();
		    }
			catch(Exception e) {
		        e.printStackTrace();
		    }
		}
		// user - user
		else if (user.equals("user") && pass.equals("user")) {
			try {
				Stage stage = (Stage) submit_button.getScene().getWindow();
				
				FXMLLoader loader = new FXMLLoader();
				URL fxmlUrl = getClass().getResource("/resources/fxml/classifica.fxml");
				loader.setLocation(fxmlUrl);
				Parent root = loader.load();
				
				Scene scene= new Scene(root);
				scene.getStylesheets().add(getClass().getResource("/resources/css/classifica.css").toExternalForm());
				
				stage.setScene(scene);
				stage.setMaximized(true);
				//stage.setFullScreen(true);
				stage.show();
		    }
			catch(Exception e) {
		        e.printStackTrace();
		    }
		}
		else {
			username.setText("");
			password.setText("");
			error_label.setText("Username o Password errati!");
			username.requestFocus();
		}
	}
}
