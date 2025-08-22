package application.controllers;

import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.Timer;
import java.util.TimerTask;
import java.util.stream.Collectors;

import application.SimplifiedSquadra;
import application.Squadra;
import application.SquadraListViewCell;
import application.Storico;
import application.database.SquadreDAO;
import application.database.StoriciDAO;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

public class ClassificaController implements Initializable {

	@FXML
	private Button exit_button;
	
	@FXML
	private Button add_punti_button;
	
	@FXML
	private ListView<SimplifiedSquadra> list_squadre;
	
	@FXML
	private MenuButton menu_view;
	@FXML
	private MenuItem item_lista;
	@FXML
	private MenuItem item_pagine;
	@FXML
	private Label label_edizione;
	
	@FXML
	private Button cancelOperation_button;
	
	boolean state_view = true;	// true -> loadClassifica()
								// false -> loadClassificaPagine()
	
	SquadreDAO squadreDAO;
	StoriciDAO storiciDAO;
	ObservableList<String> list_nomi;
	
	Timer t;
	int start_idx = 0;
	int end_idx = 0;
	
	public ClassificaController() {
		t = new Timer();
		squadreDAO = new SquadreDAO();
		storiciDAO = new StoriciDAO();
		
		// Uso per il bottone "Annulla ultima operazione"
		try {
			list_nomi = squadreDAO.getAllSquadreOnlyNome();
		}
		catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	@Override
    public void initialize(URL location, ResourceBundle resources) {		
		// premuto visualizzazione a LISTA
		item_lista.setOnAction(new EventHandler<ActionEvent>() {
		    @Override
		    public void handle(ActionEvent event) {
		    	state_view = true;
		    	loadClassifica(true);
		    }
		});
		// premuto visualizzazione a PAGINE
		item_pagine.setOnAction(new EventHandler<ActionEvent>() {
			@Override
			public void handle(ActionEvent event) {
				state_view = false;
				loadClassificaPagine(true);
			}
		});
		
		// set year to a Label
		label_edizione.setText("EDIZIONE\n" + LocalDate.now().getYear());
		
		loadClassifica(false);	// default view a LISTA
    }
	
	private void loadClassifica(boolean refresh) {
		this.t.cancel();
		try {			
			SquadreDAO squadreDAO = new SquadreDAO();
			ObservableList<Squadra> squadre_temp = squadreDAO.getAllSquadreOrderByPunti();
			ObservableList<SimplifiedSquadra> squadre = FXCollections.observableArrayList();
			
			int position = 1;
			for (Squadra s : squadre_temp) {
				squadre.add(new SimplifiedSquadra(position, s.getNome(), s.getPunti()));
				position++;
			}
			
			list_squadre.setItems(squadre);
			list_squadre.setCellFactory(squadraListView -> new SquadraListViewCell());
			
			if (refresh) {
				list_squadre.refresh();
			}
		}
		catch (SQLException e) {
			e.printStackTrace();
		}
	}
	
	private ObservableList<SimplifiedSquadra> getSquadreInterval() {
		try {
			final int MAX_SQUADRE_FOR_PAGE = 7;
			
			SquadreDAO squadreDAO = new SquadreDAO();
			ObservableList<Squadra> squadre_temp = squadreDAO.getAllSquadreOrderByPunti();
			this.end_idx = squadre_temp.size();
			ObservableList<SimplifiedSquadra> squadre = FXCollections.observableArrayList();
			ObservableList<SimplifiedSquadra> squadre_out = FXCollections.observableArrayList();
			
			int position = 1;
			for (Squadra s : squadre_temp) {
				squadre.add(new SimplifiedSquadra(position, s.getNome(), s.getPunti()));
				position++;
			}
			
			// lista che si modifica dopo 5 secondi e mostra da 11 a 20 squadre, poi da 21 a 30, ...
			// reduce the set of squadre in output by using index
			if (this.start_idx+MAX_SQUADRE_FOR_PAGE <= this.end_idx) {
				for (int i=0; i<MAX_SQUADRE_FOR_PAGE; i++) {
					squadre_out.add(squadre.get(this.start_idx));
					this.start_idx++;
				}
			}
			else {
				// finisci le ultime squadre (se ci sono)
				for (int i=this.start_idx; i<this.end_idx; i++) {
					squadre_out.add(squadre.get(i));
				}
				this.start_idx = 0;
				
				// nel caso il numero delle squadre sia un multiplo di MAX_SQUADRE_FOR_PAGE...
				if (squadre_out.isEmpty()) {
					for (int i=0; i<MAX_SQUADRE_FOR_PAGE; i++) {
						squadre_out.add(squadre.get(this.start_idx));
						this.start_idx++;
					}
				}
			}
			
			return squadre_out;
		}
		catch (SQLException e) {
			e.printStackTrace();
		}
		
		return null;
	}
	
	private void loadClassificaPagine(boolean refresh) {
		this.t = new Timer();
		t.schedule(new TimerTask() {
		    @Override
		    public void run() {
		    	Platform.runLater(() -> {
			    	ObservableList<SimplifiedSquadra> squadre = getSquadreInterval();
			    	
			    	list_squadre.setItems(squadre);
					list_squadre.setCellFactory(squadraListView -> new SquadraListViewCell());
		    	});
		    }
		}, 0, 5000);	// every 5 seconds
		
		if (refresh) {
			list_squadre.refresh();
		}
	}
	
	@FXML
	private void addPunti() {
		try {
        	FXMLLoader loader = new FXMLLoader();
			URL fxmlUrl = getClass().getResource("/resources/fxml/add_punti.fxml");
			loader.setLocation(fxmlUrl);
			Parent root = loader.load();
			
			Stage stage = new Stage();
			stage.initStyle(StageStyle.DECORATED);
			stage.setTitle("Aggiungi punti");
			stage.setResizable(false);
			stage.setScene(new Scene(root));
			stage.show();
			
			stage.setOnHidden(e -> {
				if (state_view) {
					loadClassifica(true);	// with "refresh" parameter
				}
				else {
					this.t.cancel();
					loadClassificaPagine(true);	// with "refresh" parameter
				}
			});
        }
        catch (Exception e) {
        	e.printStackTrace();
        }
	}
	
	@FXML
	private void cancelOperation() {
		List<String> list = list_nomi.stream().collect(Collectors.toList());
		list.add(0, "----------");
		
		String nomi_squadre[] = list.toArray(new String[0]);
		// create ChoiceDialog
		ChoiceDialog<String> dialog = new ChoiceDialog<String>(nomi_squadre[0], nomi_squadre);
		
		// do nothing if pressed ENTER from keyboard
		Button okButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
		okButton.setDefaultButton(false);
		okButton.setFocusTraversable(false);
		
		dialog.setTitle("Annulla operazione");
		dialog.setHeaderText("Seleziona una squadra");

		Optional<String> result = dialog.showAndWait();

		// if the result is present do something
		result.ifPresent(nomeSquadra -> {		    
		    try {
		    	// get last storici per squadra selezionata
				List<Storico> listStorici = storiciDAO.getLastStoriciByNomeSquadra(nomeSquadra);
				
				if (listStorici != null && !listStorici.isEmpty()) {
					// compute points to remove
					int pointsToSubtract = 0;
					for (Storico s : listStorici) {
						pointsToSubtract += s.getPuntinow() - s.getPuntiold();
						// delete storico
						storiciDAO.removeStoricoById(s.getId());
					}
					
					// subtract points from the selected squadra
					squadreDAO.subtractPointByNomeSquadra(nomeSquadra, pointsToSubtract);
				}
			} catch (SQLException e) {
				e.printStackTrace();
			}
		    
		    if (state_view) {
				loadClassifica(true);	// with "refresh" parameter
			}
			else {
				this.t.cancel();
				loadClassificaPagine(true);	// with "refresh" parameter
			}
		});
	}
	
	@FXML
	private void exit() {
		this.t.cancel();
		try {			
			Stage stage = (Stage) exit_button.getScene().getWindow();
		
			FXMLLoader loader = new FXMLLoader();
			URL fxmlUrl = getClass().getResource("/resources/fxml/main.fxml");
			loader.setLocation(fxmlUrl);
			Parent root = loader.load();
			
			Scene scene = new Scene(root);
			scene.getStylesheets().add(getClass().getResource("/resources/css/admin.css").toExternalForm());
			
			stage.setScene(scene);
			stage.setResizable(true);
			stage.setMaximized(true);
			//stage.setFullScreen(true);
			stage.show();
		}
		catch (Exception e) {
			e.printStackTrace();
		}
	}
}
