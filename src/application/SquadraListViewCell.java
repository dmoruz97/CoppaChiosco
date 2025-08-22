package application;

import java.io.IOException;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.GridPane;
import javafx.scene.paint.Color;

public class SquadraListViewCell extends ListCell<SimplifiedSquadra>{

	@FXML
    private Label posizione_squadra;
	
	@FXML
    private Label nome_squadra;

    @FXML
    private Label punti_squadra;

    @FXML
    private GridPane grid_pane;

    private FXMLLoader mLLoader;
    
    @Override
    protected void updateItem(SimplifiedSquadra squadra, boolean empty) {
    	
        super.updateItem(squadra, empty);

        if (empty || squadra == null) {
            setText(null);
            setGraphic(null);
        }
        else {
            if (mLLoader == null) {
                mLLoader = new FXMLLoader(getClass().getResource("/resources/fxml/ListCell.fxml"));
                mLLoader.setController(this);

                try {
                    mLLoader.load();
                }
                catch (IOException e) {
                    e.printStackTrace();
                }
            }

            // Posizione nella classifica
            int posizione = squadra.getPosizione();
            posizione_squadra.setText(String.valueOf(posizione));
            
            switch (posizione) {
            	case 1:
                    posizione_squadra.setBackground(new Background(new BackgroundFill(Color.web("#FFC107"), new CornerRadii(10), Insets.EMPTY)));
            		break;
            	case 2:
            		posizione_squadra.setBackground(new Background(new BackgroundFill(Color.web("#9E9E9E"), new CornerRadii(10), Insets.EMPTY)));
            		break;
            	case 3:
            		posizione_squadra.setBackground(new Background(new BackgroundFill(Color.web("#8D6E63"), new CornerRadii(10), Insets.EMPTY)));
            		break;
            	default:
            		posizione_squadra.setBackground(new Background(new BackgroundFill(Color.web("#FFFFFF", 0.0), new CornerRadii(10), Insets.EMPTY)));
            		posizione_squadra.setTextFill(Color.web("#000000"));
            }
            
            // Nome squadra
            nome_squadra.setText(squadra.getNome());
            
            // Punti squadra
            punti_squadra.setText(String.valueOf(squadra.getPunti()));

            setText(null);
            setGraphic(grid_pane);
        }
    }
}
