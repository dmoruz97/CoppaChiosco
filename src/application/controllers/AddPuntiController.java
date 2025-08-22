package application.controllers;

import java.io.FileNotFoundException;
import java.net.URL;
import java.sql.SQLException;
import java.sql.Time;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.ResourceBundle;

import application.AutoCompleteComboBox;
import application.Bevanda;
import application.Storico;
import application.database.BevandeDAO;
import application.database.SquadreDAO;
import application.database.StoriciDAO;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
//import javafx.scene.control.Spinner;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class AddPuntiController implements Initializable {
	
	@FXML
	private HBox hbox_combo;
	
	@FXML
	private ScrollPane scrollPane;
	
	ComboBox<String> squadre_field;
	AutoCompleteComboBox<String> combo_squadre;
	
	private Label error_no_squadra;
	
	//@FXML
	//private TextField punti_field;
	
	@FXML
	private Button add_punti_button;
	
	private GridPane grid_pane;
	
	private int id;
	private String selectedSquadra;
	
	SquadreDAO squadreDAO;
	BevandeDAO bevandeDAO;
	StoriciDAO storiciDAO;
	ObservableList<Bevanda> list_bevande;
	
	public AddPuntiController() {
		squadre_field = new ComboBox<String>();
		squadre_field.setOnAction(event -> {
			try {
				changedSquadra(event);
			} catch (SQLException e) {
				e.printStackTrace();
			}
		});
		combo_squadre = new AutoCompleteComboBox<>(squadre_field);
		
		error_no_squadra = new Label("");
		error_no_squadra.setFont(new Font("Poppins", 10));
		error_no_squadra.setTextFill(Color.web("#FF0000"));
		error_no_squadra.setPadding(new Insets(0, 0, 0, 10));
		
		squadreDAO = new SquadreDAO();
		bevandeDAO = new BevandeDAO();
		storiciDAO = new StoriciDAO();
		list_bevande = FXCollections.observableArrayList();
		selectedSquadra = new String("");
		
		grid_pane = new GridPane();
		grid_pane.setVgap(10);
		
		// Set the percentage width in the grid
		ColumnConstraints column1 = new ColumnConstraints();
	    column1.setPercentWidth(70);
	    ColumnConstraints column2 = new ColumnConstraints();
	    column2.setPercentWidth(30);
	    
	    grid_pane.getColumnConstraints().addAll(column1, column2);
	}

	@Override
	public void initialize(URL location, ResourceBundle resources) {
		// OLD CAMPO "PUNTI TOTALI"
		// force the field to be numeric only
		/*punti_field.textProperty().addListener(new ChangeListener<String>() {
		    @Override
		    public void changed(ObservableValue<? extends String> observable, String oldValue, String newValue) {
		        if (!newValue.matches("\\d*")) {
		        	punti_field.setText(newValue.replaceAll("[^\\d]", ""));
		        }
		    }
		});*/
		
		try {
			initComboBox();
			loadGrid();
		}
		catch (SQLException e) {
			e.printStackTrace();
		}
	}
	
	private void setSelectedSquadraAndId(String selectedSquadra) {
		this.selectedSquadra = selectedSquadra;
		try {
			int id_temp = squadreDAO.getIdSquadraByNome(selectedSquadra);
			if (id_temp != -1) this.id = id_temp;
		}
		catch (SQLException e) {
			
		}
	}
	
	private void initComboBox() throws SQLException {
		Label label_squadra = new Label("Squadra");
		label_squadra.setFont(new Font("Poppins", 15));
		label_squadra.setPadding(new Insets(0, 10, 0, 0));
		
		ObservableList<String> list_nomi = squadreDAO.getAllSquadreOnlyNome();
		squadre_field.getItems().addAll(list_nomi);
		squadre_field.setPlaceholder(new Label("Seleziona una squadra"));
		
		hbox_combo.getChildren().addAll(label_squadra, squadre_field, error_no_squadra);
	}
	
	private void loadGrid() throws SQLException {
		list_bevande = bevandeDAO.getAllBevandeOrderByNome();
		
		int row = 0;
		for (Bevanda bevanda : list_bevande) {
			
			// IMPOSTA LA BEVANDA
			Label label_bevanda = new Label(bevanda.getNome() + " (" + (bevanda.getPunti() + " punti)"));
			label_bevanda.setFont(new Font("Poppins", 15));
			label_bevanda.setAlignment(Pos.CENTER);
			
			// IMPOSTA LA QUANTITA' DELLA BEVANDA
			TextField quantita_bevanda = new TextField();
			quantita_bevanda.setEditable(true);
			quantita_bevanda.setPrefWidth(60);	
			quantita_bevanda.setMaxSize(60, 30);
			quantita_bevanda.setAlignment(Pos.CENTER);
			quantita_bevanda.textProperty().addListener(new ChangeListener<String>() {
			    @Override
			    public void changed(ObservableValue<? extends String> observable, String oldValue, String newValue) {
			        if (!newValue.matches("\\d*")) {
			        	quantita_bevanda.setText(newValue.replaceAll("[^\\d]", ""));
			        }
			    }
			});
			// OLD SPINNER
			/*quantita_bevanda.getEditor().textProperty().addListener(new ChangeListener<String>() {
			    @Override
			    public void changed(ObservableValue<? extends String> observable, String oldValue, String newValue) {
			        if (!newValue.matches("\\d*")) {
			        	quantita_bevanda.getEditor().setText(newValue.replaceAll("[^\\d]", ""));
			        }
			    }
			});*/
			
			grid_pane.getChildren().add(label_bevanda);
			grid_pane.getChildren().add(quantita_bevanda);
			
			GridPane.setHalignment(label_bevanda, HPos.CENTER);
			GridPane.setHalignment(quantita_bevanda, HPos.CENTER);
			
			GridPane.setRowIndex(label_bevanda, row);
			GridPane.setColumnIndex(label_bevanda, 0);
			
			GridPane.setRowIndex(quantita_bevanda, row);
			GridPane.setColumnIndex(quantita_bevanda, 1);
			
			row++;
		}
		scrollPane.setContent(grid_pane);
	}
	
	private void changedSquadra(ActionEvent e) throws SQLException {
		this.setSelectedSquadraAndId(squadre_field.getValue().toString());
		error_no_squadra.setText("");
	}

	@FXML
	private void addPunti() throws SQLException, FileNotFoundException {
		
		if (this.selectedSquadra.equals("") == false) {
			
			int actual_points = 0;
			
			int old_points = squadreDAO.getPointsById(id);
			Date date = new Date();
			Time time = new Time(date.getTime());
			
			// Map con chiave nomeBevanda => quantitaBevanda
			Map<String, Integer> map_bevanda_quantita = new HashMap<String, Integer>();
				
			for(int r=0; r<list_bevande.size(); r++) {
				//@SuppressWarnings("unchecked")
				TextField tf = (TextField) getNodeByRowColumnIndex(r, 1);
				String quantity_str = tf.getText();
				if (quantity_str != null && !quantity_str.equals("")) {
					int q = Integer.parseInt(quantity_str);
					map_bevanda_quantita.put(list_bevande.get(r).getNome(), q);
				}
			}
			
			Map<String, Integer> mappa_db = bevandeDAO.getAllBevandeMap();
			
			// Iteratore su ciò che l'utente ha inserito
			for (String key : map_bevanda_quantita.keySet()) {
				int quantita = map_bevanda_quantita.get(key).intValue();
				actual_points += quantita * mappa_db.get(key);
				
				// Inserimento dello storico
				if (quantita > 0) {
					int id_bevanda = bevandeDAO.getIdByNome(key);
					int punti_bevanda = bevandeDAO.getPuntiByNome(key);
					
					Storico s = new Storico(id, id_bevanda, selectedSquadra, key, quantita, punti_bevanda, date, time, old_points, old_points+quantita*mappa_db.get(key), false);
					storiciDAO.addStorico(s);
					
					old_points += quantita * mappa_db.get(key);
				}
			}
			
			squadreDAO.updatePuntiSquadraById(id, actual_points);
			
			Stage stage = (Stage)add_punti_button.getScene().getWindow();
			stage.close();
		}
		else {
			error_no_squadra.setText("Scegli una squadra!");
		}
	}
	
	private Node getNodeByRowColumnIndex(final int row, final int column) {
		Node result = grid_pane.getChildren().get(row*2+column);
	    return result;
	}
}
