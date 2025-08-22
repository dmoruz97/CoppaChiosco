package application.controllers;

import java.net.URL;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Optional;
import java.util.ResourceBundle;

import application.AutoCompleteComboBox;
import application.Bevanda;
import application.Squadra;
import application.Storico;
import application.database.BevandeDAO;
import application.database.SquadreDAO;
import application.database.StoriciDAO;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.AreaChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Callback;

public class AdminController implements Initializable {

	@FXML
	private VBox vbox;
	@FXML
	private VBox vbox_end;
	
	@FXML
	private Tab tab_squadre;
	
	@FXML
	private Tab tab_bevande;
	
	@FXML
	private Tab tab_storici;
	
	@FXML
	private TableView<Squadra> table_squadre;
	@FXML
	private TableColumn<Squadra, String> col_nome_squadra;
	@FXML
	private TableColumn<Squadra, String> col_note_squadra;
	@FXML
	private TableColumn<Squadra, Integer> col_punti_squadra;
	@FXML
	private TableColumn<Squadra, Button> col_remove_squadra;
	@FXML
	private TableColumn<Squadra, Button> col_edit_squadra;
	
	@FXML
	private TableView<Bevanda> table_bevande;
	@FXML
	private TableColumn<Bevanda, String> col_nome_bevanda;
	@FXML
	private TableColumn<Bevanda, Integer> col_punti_bevanda;
	@FXML
	private TableColumn<Bevanda, Button> col_remove_bevanda;
	@FXML
	private TableColumn<Bevanda, Button> col_edit_bevanda;
	
	@FXML
	private TableView<Storico> table_storici;
	@FXML
	private TableColumn<Storico, Integer> col_id_storico;
	@FXML
	private TableColumn<Storico, Integer> col_id_squadra;
	@FXML
	private TableColumn<Storico, Integer> col_id_bevanda;
	@FXML
	private TableColumn<Storico, String> col_nome_squadra_storico;
	@FXML
	private TableColumn<Storico, String> col_nome_bevanda_storico;
	@FXML
	private TableColumn<Storico, Integer> col_quantita_bevanda;
	@FXML
	private TableColumn<Storico, Integer> col_punti_bevanda_storico;
	@FXML
	private TableColumn<Storico, Date> col_giorno;
	@FXML
	private TableColumn<Storico, Date> col_ora;
	@FXML
	private TableColumn<Storico, Integer> col_punti_old;
	@FXML
	private TableColumn<Storico, Integer> col_punti_new;
	@FXML
	private TableColumn<Storico, Boolean> col_fromtot;
	@FXML
	private TableColumn<Storico, Button> col_remove_storico;
	@FXML
	private TableColumn<Storico, Button> col_edit_storico;
	
	
	@FXML
	private Button add_button;
	
	@FXML
	private Button exit_button;
	
	SquadreDAO squadreDAO;
	BevandeDAO bevandeDAO;
	StoriciDAO storiciDAO;
	
	ComboBox<String> squadre_field;
	AutoCompleteComboBox<String> combo_squadre;
	
	// Constructor
	public AdminController() {
		squadreDAO = new SquadreDAO();
		bevandeDAO = new BevandeDAO();
		storiciDAO = new StoriciDAO();
		
		squadre_field = new ComboBox<String>();
		squadre_field.setOnAction(event -> {
			try {
				changedSquadra(event);
			} catch (SQLException | ParseException e) {
				e.printStackTrace();
			}
		});
		combo_squadre = new AutoCompleteComboBox<>(squadre_field);
	}
	
	
	@Override
	public void initialize(URL location, ResourceBundle resources) {
		
		table_squadre.setEditable(false);
			col_remove_squadra.setText("");
			col_edit_squadra.setText("");
		
		table_bevande.setEditable(false);
			col_remove_bevanda.setText("");
			col_edit_bevanda.setText("");
			
		table_storici.setEditable(false);
			col_remove_storico.setText("");
			col_edit_storico.setText("");
		
		try {
			initComboSquadre();
		}
		catch (SQLException e1) {
			e1.printStackTrace();
		}
		
		initTable();
		
		try {
			loadData(false);
		}
		catch (Exception e) {
			e.printStackTrace();
		}		
		
		add_button.setText("AGGIUNGI SQUADRA");
	}
	
	private void initComboSquadre() throws SQLException {
		ObservableList<String> list_nomi = squadreDAO.getAllSquadreOnlyNome();
		squadre_field.getItems().addAll(list_nomi);
		squadre_field.setPlaceholder(new Label("Seleziona una squadra"));
	}
	
	private void changedSquadra(ActionEvent e) throws SQLException, ParseException {
		
		String nome_squadra = squadre_field.getValue().toString();
		
		ObservableList<Storico> list_storici = storiciDAO.getAllStoricoByNomeSquadra(nome_squadra);
		table_storici.setItems(list_storici);
		table_storici.refresh();
		
		createLineChart(nome_squadra);
	}
	
	private void reloadDataStorici(String nome_squadra) throws SQLException, ParseException {
		ObservableList<Storico> list_storici = storiciDAO.getAllStoricoByNomeSquadra(nome_squadra);
		table_storici.setItems(list_storici);
		table_storici.refresh();
		
		createLineChart(nome_squadra);
	}
	
	// DATA
	public void loadData(boolean refresh) throws SQLException, ParseException {
		ObservableList<Squadra> list_squadre = squadreDAO.getAllSquadreOrderByNome();
		table_squadre.setItems(list_squadre);
			
		ObservableList<Bevanda> list_bevande = bevandeDAO.getAllBevandeOrderByNome();
		table_bevande.setItems(list_bevande);
		
		//ObservableList<Storico> list_storici = storiciDAO.getAllStorici();
		//table_storici.setItems(list_storici);
		
		if (refresh) {
			table_squadre.refresh();
			table_bevande.refresh();
			//table_storici.refresh();
		}
	}
	
	// TABLE
	private void initTable() {
		table_squadre.setPlaceholder(new Text("Nessun dato da visualizzare"));
		table_squadre.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
		table_squadre.getStyleClass().add("table_view");
		col_nome_squadra.setCellValueFactory(new PropertyValueFactory<>("nome"));
		col_note_squadra.setCellValueFactory(new PropertyValueFactory<>("note"));
		col_punti_squadra.setCellValueFactory(new PropertyValueFactory<>("punti"));
		col_remove_squadra.setCellValueFactory(new PropertyValueFactory<>("remove_button"));
		col_edit_squadra.setCellValueFactory(new PropertyValueFactory<>("edit_button"));
		
		table_bevande.setPlaceholder(new Text("Nessun dato da visualizzare"));
		table_bevande.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
		table_bevande.getStyleClass().add("table_view");
		col_nome_bevanda.setCellValueFactory(new PropertyValueFactory<>("nome"));
		col_punti_bevanda.setCellValueFactory(new PropertyValueFactory<>("punti"));
		col_remove_bevanda.setCellValueFactory(new PropertyValueFactory<>("remove_button"));
		col_edit_bevanda.setCellValueFactory(new PropertyValueFactory<>("edit_button"));
		
		table_storici.setPlaceholder(new Text("Seleziona una squadra!"));
		table_storici.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
		table_storici.getStyleClass().add("table_view");
		col_id_storico.setCellValueFactory(new PropertyValueFactory<>("id"));
		col_id_squadra.setCellValueFactory(new PropertyValueFactory<>("idsquadra"));
		col_id_bevanda.setCellValueFactory(new PropertyValueFactory<>("idbevanda"));
		col_nome_squadra_storico.setCellValueFactory(new PropertyValueFactory<>("nomesquadra"));
		col_nome_bevanda_storico.setCellValueFactory(new PropertyValueFactory<>("nomebevanda"));
		col_quantita_bevanda.setCellValueFactory(new PropertyValueFactory<>("quantitabevanda"));
		col_punti_bevanda_storico.setCellValueFactory(new PropertyValueFactory<>("puntibevanda"));
		col_giorno.setCellValueFactory(new PropertyValueFactory<>("giorno"));
		col_ora.setCellValueFactory(new PropertyValueFactory<>("ora"));
		col_punti_old.setCellValueFactory(new PropertyValueFactory<>("puntiold"));
		col_punti_new.setCellValueFactory(new PropertyValueFactory<>("puntinow"));
		col_fromtot.setCellValueFactory(new PropertyValueFactory<>("fromtot"));
		col_remove_storico.setCellValueFactory(new PropertyValueFactory<>("remove_button"));
		col_edit_storico.setCellValueFactory(new PropertyValueFactory<>("edit_button"));
		
		/*** SQUADRE ***/
		Callback<TableColumn<Squadra, Button>, TableCell<Squadra, Button>> cellFactoryRemoveSquadra = new Callback<TableColumn<Squadra, Button>, TableCell<Squadra, Button>>() {
            @Override
            public TableCell<Squadra, Button> call(final TableColumn<Squadra, Button> param) {
                final TableCell<Squadra, Button> cell = new TableCell<Squadra, Button>() {

                    private final Button remove_squadra = new Button("ELIMINA");

                    {
                    	remove_squadra.setOnAction((ActionEvent event) -> {
                            Squadra squadra = getTableView().getItems().get(getIndex());
                            
                            Alert alert = new Alert(AlertType.CONFIRMATION);
                            alert.setTitle("Eliminazione squadra");
                            alert.setHeaderText("Vuoi eliminare la squadra \"" + squadra.getNome() + "\"");

                            Optional<ButtonType> result = alert.showAndWait();
                            
                            if (result.get() == ButtonType.OK){
                                try {
                                	int rowUpdated = squadreDAO.removeSquadraById(squadra.getId());
                                	
                                	if (rowUpdated == 1) {
                                		loadData(true);
                                	}
                                }
                                catch (Exception e) {
                                	e.printStackTrace();
                                }
                            }
                            else {
                                // ... user chose CANCEL or closed the dialog
                            }
                        });
                    }

                    @Override
                    public void updateItem(Button item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty) {
                            setGraphic(null);
                        } else {
                            setGraphic(remove_squadra);
                        }
                    }
                };
                return cell;
            }
        };
        
        Callback<TableColumn<Squadra, Button>, TableCell<Squadra, Button>> cellFactoryEditSquadra = new Callback<TableColumn<Squadra, Button>, TableCell<Squadra, Button>>() {
            @Override
            public TableCell<Squadra, Button> call(final TableColumn<Squadra, Button> param) {
                final TableCell<Squadra, Button> cell = new TableCell<Squadra, Button>() {

                    private final Button edit_squadra = new Button("MODIFICA");

                    {
                    	edit_squadra.setOnAction((ActionEvent event) -> {
                            Squadra squadra = getTableView().getItems().get(getIndex());
                            
                            try {
                            	FXMLLoader loader = new FXMLLoader();
                    			URL fxmlUrl = getClass().getResource("/resources/fxml/update_squadra.fxml");
                    			loader.setLocation(fxmlUrl);
                    			Parent root = loader.load();
                    			
                    			UpdateSquadraController updateSquadraController = loader.getController();
                    			updateSquadraController.populateFields(squadra.getId(), squadra.getNome(), squadra.getNote(), squadra.getPunti());
                    			
                    			Stage stage = new Stage();
                    			stage.initStyle(StageStyle.DECORATED);
                    			stage.setTitle("Modifica squadra");
                    			stage.setScene(new Scene(root));
                    			stage.show();
                    			
                    			stage.setOnHidden(e -> {
									try {
										loadData(true);
									} catch (Exception e1) {
										e1.printStackTrace();
									}
								});
                            }
                            catch (Exception e) {
                            	e.printStackTrace();
                            }
                        });
                    }

                    @Override
                    public void updateItem(Button item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty) {
                            setGraphic(null);
                        } else {
                            setGraphic(edit_squadra);
                        }
                    }
                };
                return cell;
            }
        };
        col_remove_squadra.setCellFactory(cellFactoryRemoveSquadra);
        col_edit_squadra.setCellFactory(cellFactoryEditSquadra);
        
        /*** BEVANDE ***/
        Callback<TableColumn<Bevanda, Button>, TableCell<Bevanda, Button>> cellFactoryRemoveBevanda = new Callback<TableColumn<Bevanda, Button>, TableCell<Bevanda, Button>>() {
            @Override
            public TableCell<Bevanda, Button> call(final TableColumn<Bevanda, Button> param) {
                final TableCell<Bevanda, Button> cell = new TableCell<Bevanda, Button>() {

                    private final Button remove_bevanda = new Button("ELIMINA");

                    {
                    	remove_bevanda.setOnAction((ActionEvent event) -> {
                        	Bevanda bevanda = getTableView().getItems().get(getIndex());
                        	
                        	Alert alert = new Alert(AlertType.CONFIRMATION);
                            alert.setTitle("Eliminazione bevanda");
                            alert.setHeaderText("Vuoi eliminare la bevanda \"" + bevanda.getNome() + "\"");

                            Optional<ButtonType> result = alert.showAndWait();
                            
                            if (result.get() == ButtonType.OK){
                                try {
                                	int rowUpdated = bevandeDAO.removeBevandaById(bevanda.getId());
                                	
                                	if (rowUpdated == 1) {
                                		loadData(true);
                                	}
                                }
                                catch (Exception e) {
                                	e.printStackTrace();
                                }
                            }
                            else {
                                // ... user chose CANCEL or closed the dialog
                            }
                        });
                    }

                    @Override
                    public void updateItem(Button item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty) {
                            setGraphic(null);
                        } else {
                            setGraphic(remove_bevanda);
                        }
                    }
                };
                return cell;
            }
        };
        
        Callback<TableColumn<Bevanda, Button>, TableCell<Bevanda, Button>> cellFactoryEditBevanda = new Callback<TableColumn<Bevanda, Button>, TableCell<Bevanda, Button>>() {
            @Override
            public TableCell<Bevanda, Button> call(final TableColumn<Bevanda, Button> param) {
                final TableCell<Bevanda, Button> cell = new TableCell<Bevanda, Button>() {

                    private final Button edit_bevanda = new Button("MODIFICA");

                    {
                    	edit_bevanda.setOnAction((ActionEvent event) -> {
                        	Bevanda bevanda = getTableView().getItems().get(getIndex());
                            
                            try {
                            	FXMLLoader loader = new FXMLLoader();
                    			URL fxmlUrl = getClass().getResource("/resources/fxml/update_bevanda.fxml");
                    			loader.setLocation(fxmlUrl);
                    			Parent root = loader.load();
                    			
                    			UpdateBevandaController updateBevandaController = loader.getController();
                    			updateBevandaController.populateFields(bevanda.getId(), bevanda.getNome(), bevanda.getPunti());
                    			
                    			Stage stage = new Stage();
                    			stage.initStyle(StageStyle.DECORATED);
                    			stage.setTitle("Modifica bevanda");
                    			stage.setScene(new Scene(root));
                    			stage.show();
                    			
                    			stage.setOnHidden(e -> {
									try {
										loadData(true);
									} catch (Exception e1) {
										e1.printStackTrace();
									}
								});
                            }
                            catch (Exception e) {
                            	e.printStackTrace();
                            }
                        });
                    }

                    @Override
                    public void updateItem(Button item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty) {
                            setGraphic(null);
                        } else {
                            setGraphic(edit_bevanda);
                        }
                    }
                };
                return cell;
            }
        };
        col_remove_bevanda.setCellFactory(cellFactoryRemoveBevanda);
        col_edit_bevanda.setCellFactory(cellFactoryEditBevanda);
        
        /*** STORICI ***/
        col_giorno.setCellFactory(column -> {
		    TableCell<Storico, Date> cell = new TableCell<Storico, Date>() {
		        private SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy");

		        @Override
		        protected void updateItem(Date item, boolean empty) {
		            super.updateItem(item, empty);
		            if(empty) {
		                setText(null);
		            }
		            else {
		                setText(format.format(item));
		            }
		        }
		    };

		    return cell;
		});
        
        col_ora.setCellFactory(column -> {
		    TableCell<Storico, Date> cell = new TableCell<Storico, Date>() {
		        private SimpleDateFormat format = new SimpleDateFormat("HH:mm");

		        @Override
		        protected void updateItem(Date item, boolean empty) {
		            super.updateItem(item, empty);
		            if(empty) {
		                setText(null);
		            }
		            else {
		                setText(format.format(item));
		            }
		        }
		    };

		    return cell;
		});
        
		Callback<TableColumn<Storico, Button>, TableCell<Storico, Button>> cellFactoryRemoveStorico = new Callback<TableColumn<Storico, Button>, TableCell<Storico, Button>>() {
            @Override
            public TableCell<Storico, Button> call(final TableColumn<Storico, Button> param) {
                final TableCell<Storico, Button> cell = new TableCell<Storico, Button>() {

                    private final Button remove_storico = new Button("ELIMINA");

                    {
                    	remove_storico.setOnAction((ActionEvent event) -> {
                            Storico storico = getTableView().getItems().get(getIndex());
                            
                            Alert alert = new Alert(AlertType.CONFIRMATION);
                            alert.setTitle("Eliminazione storico");
                            alert.setHeaderText("Vuoi eliminare questo storico?");

                            Optional<ButtonType> result = alert.showAndWait();
                            
                            if (result.get() == ButtonType.OK){
                                try {
                                	int rowUpdated = storiciDAO.removeStoricoById(storico.getId());
                                	
                                	if (rowUpdated == 1) {
                                		// Garantito dall'ordine di inserito degli storici nel DB
                                		// l'importante è che punti_old e punti_new siano strettamenti crescenti
                                		ArrayList<Integer> id_storici_greater_than_one_removed = storiciDAO.getIdGreaterThanIdRemovedByNomeSquadra(storico.getIdsquadra(), storico.getId());;
                                		
                                		if (id_storici_greater_than_one_removed.size() > 0) {
	                                		for (Integer id : id_storici_greater_than_one_removed) {
	                                			storiciDAO.updateNextStoriciById(id, storico.getPuntinow()-storico.getPuntiold());
	                                		}
	                                		// find the last ID removed and its final points (puntinow)
	                                		int last_id = id_storici_greater_than_one_removed.get(id_storici_greater_than_one_removed.size()-1);
	                                		int punti = storiciDAO.getPuntiNowById(last_id);
	                                		
	                                		// diminuire i punti alla squadra!
	                                		storiciDAO.updatePuntiSquadraByIdSquadra(punti, storico.getIdsquadra());
                                		}
                                		else {
                                			// lo storico da eliminare è l'ultimo per la squadra (ULTIMO NELL'ORDINE)
                                			storiciDAO.updatePuntiSquadraByIdSquadra(storico.getPuntiold(), storico.getIdsquadra());
                                		}
                                		
                                		reloadDataStorici(storico.getNomesquadra());
                                	}
                                }
                                catch (Exception e) {
                                	e.printStackTrace();
                                }
                            }
                            else {
                                // ... user chose CANCEL or closed the dialog
                            }
                        });
                    }

                    @Override
                    public void updateItem(Button item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty) {
                            setGraphic(null);
                        } else {
                            setGraphic(remove_storico);
                        }
                    }
                };
                return cell;
            }
        };
        col_remove_storico.setCellFactory(cellFactoryRemoveStorico);
	}
	
		
	@FXML
	private void changedTab() {
		vbox.getChildren().remove(1);
		
		if (tab_squadre.isSelected()) {
			if (add_button != null) {
				add_button.setText("AGGIUNGI SQUADRA");
				vbox.getChildren().add(add_button);
				if (vbox_end != null) {
					if (vbox_end.getChildren().size() > 1) vbox_end.getChildren().remove(0);
				}
			}
		}
		else if (tab_bevande.isSelected()){
			add_button.setText("AGGIUNGI BEVANDA");
			vbox.getChildren().add(add_button);
			if (vbox_end != null) {
				if (vbox_end.getChildren().size() > 1) vbox_end.getChildren().remove(0);
			}
		}
		else {
			Label label = new Label("Squadra");
			label.setFont(new Font("Poppins", 15));
			HBox.setMargin(label, new Insets(0, 10, 0, 0));
			
			HBox hbox = new HBox();
			hbox.setAlignment(Pos.CENTER);
			hbox.getChildren().addAll(label, squadre_field);
			
			VBox.setMargin(hbox, new Insets(10,0,10,1));
			vbox.getChildren().add(hbox);
		}
	}
	
	@FXML
	private void addObjects() {
		try {
        	FXMLLoader loader = new FXMLLoader();
        	URL fxmlUrl;
        	Stage stage = new Stage();
			stage.initStyle(StageStyle.DECORATED);
        	
        	if (tab_squadre.isSelected()) {
        		fxmlUrl = getClass().getResource("/resources/fxml/add_squadra.fxml");
        		stage.setTitle("Aggiungi squadra");
        	}
        	else {
        		fxmlUrl = getClass().getResource("/resources/fxml/add_bevanda.fxml");
        		stage.setTitle("Aggiungi bevanda");
        	}
			
			loader.setLocation(fxmlUrl);
			Parent root = loader.load();
			
			stage.setResizable(false);
			stage.setScene(new Scene(root));
			stage.show();
			
			stage.setOnHidden(e -> {
				try {
					loadData(true);
				} catch (Exception e1) {
					e1.printStackTrace();
				}
			});
        }
        catch (Exception e) {
        	e.printStackTrace();
        }
	}
	
	private void createLineChart(String nome_squadra) throws SQLException {
		
		ObservableList<Integer> list_punti_now = storiciDAO.getAllPuntiNewByNomeSquadra(nome_squadra);

		//defining the axes
		final NumberAxis xAxis = new NumberAxis();
		final NumberAxis yAxis = new NumberAxis();
		yAxis.setLabel("Punti");
		yAxis.setAutoRanging(true);
		
		xAxis.setAutoRanging(false);
		xAxis.setLowerBound(0);
		xAxis.setUpperBound(list_punti_now.size());
		xAxis.setTickUnit(1);
		xAxis.setMinorTickVisible(false);
		        
		final AreaChart<Number, Number> line_chart = new AreaChart<Number, Number>(xAxis, yAxis);
		line_chart.setTitle("Punti " + nome_squadra);
		       
		//defining a series
		XYChart.Series<Number, Number> series = new XYChart.Series<Number, Number>();
		series.setName("PuntiPerSquadra");
		       
		//populating the series with data
		int count = 0;
		series.getData().add(new XYChart.Data<Number, Number>(count, 0));
		for (Integer p : list_punti_now) {
			count++;
			series.getData().add(new XYChart.Data<Number, Number>(count, p));
		}
		        
		line_chart.getData().add(series);
		line_chart.setLegendVisible(false);
		line_chart.setPrefHeight(250);

		vbox_end.getChildren().clear();
		vbox_end.getChildren().addAll(line_chart, exit_button);
	}
	
	@FXML
	private void exit() {
		try {
			Stage stage = (Stage) exit_button.getScene().getWindow();
		
			FXMLLoader loader = new FXMLLoader();
			URL fxmlUrl = getClass().getResource("/resources/fxml/main.fxml");
			loader.setLocation(fxmlUrl);
			Parent root = loader.load();
			
			Scene scene = new Scene(root);
			scene.getStylesheets().add(getClass().getResource("/resources/css/admin.css").toExternalForm());
			
			stage.setScene(scene);
			stage.setMaximized(true);
			//stage.setFullScreen(true);
			stage.show();
		}
		catch (Exception e) {
			e.printStackTrace();
		}
	} 
}
