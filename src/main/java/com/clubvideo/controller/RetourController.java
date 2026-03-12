package com.clubvideo.controller;

import com.clubvideo.dao.*;
import com.clubvideo.model.*;
import javafx.collections.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import java.sql.SQLException;
import java.util.List;

public class RetourController {

    @FXML private ComboBox<Abonne>   cbAbonne;
    @FXML private ComboBox<Location> cbCassette;
    @FXML private Label              retourStatus;

    @FXML private TableView<Location>           tableLocations;
    @FXML private TableColumn<Location,String>  colNom, colTitre, colDate, colJours;
    @FXML private TableColumn<Location,Integer> colCassette;

    private final AbonneDAO  aboDao = new AbonneDAO();
    private final LocationDAO locDao = new LocationDAO();

    @FXML public void initialize() {
        colNom.setCellValueFactory(new PropertyValueFactory<>("nomAbonne"));
        colCassette.setCellValueFactory(new PropertyValueFactory<>("nCassette"));
        colTitre.setCellValueFactory(new PropertyValueFactory<>("titreCassette"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("dateLocation"));
        colJours.setCellValueFactory(new PropertyValueFactory<>("joursText"));

        colJours.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String s, boolean empty) {
                super.updateItem(s, empty);
                if(empty||s==null){setText(null);setStyle("");return;}
                setText(s);
                Location l=getTableView().getItems().get(getIndex());
                setStyle(l.getJoursEcoules()>7?"-fx-text-fill:#f43f5e;-fx-font-weight:700;":"-fx-text-fill:#10b981;-fx-font-weight:700;");
            }
        });

        loadAbonnes();
        loadAllLocations();

        cbAbonne.setOnAction(e -> loadCassettesAbonne());
    }

    private void loadAbonnes() {
        try {
            List<Abonne> abos = aboDao.findAll().stream().filter(a -> a.getNombreLocation() > 0).toList();
            cbAbonne.setItems(FXCollections.observableArrayList(abos));
        } catch (SQLException e) { setStatus("Erreur : " + e.getMessage(), false); }
    }

    private void loadCassettesAbonne() {
        cbCassette.getItems().clear();
        Abonne ab = cbAbonne.getValue();
        if (ab == null) return;
        try {
            List<Location> locs = locDao.findByAbonne(ab.getNAbonne());
            cbCassette.setItems(FXCollections.observableArrayList(locs));
        } catch (SQLException e) { setStatus("Erreur : " + e.getMessage(), false); }
    }

    private void loadAllLocations() {
        try { tableLocations.setItems(FXCollections.observableArrayList(locDao.findAll())); }
        catch (SQLException e) { setStatus("Erreur chargement : " + e.getMessage(), false); }
    }

    @FXML private void handleConfirmer() {
        Abonne ab   = cbAbonne.getValue();
        Location loc = cbCassette.getValue();
        if (ab == null || loc == null) { setStatus("Sélectionnez un abonné et une cassette.", false); return; }

        Alert c = new Alert(Alert.AlertType.CONFIRMATION,
            "Confirmer le retour de la cassette #" + loc.getNCassette() + " (" + loc.getTitreCassette() + ") ?",
            ButtonType.YES, ButtonType.CANCEL);
        c.setTitle("Confirmation retour"); c.setHeaderText(null);
        c.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.YES) {
                try {
                    locDao.enregistrerRetour(ab.getNAbonne(), loc.getNCassette());
                    setStatus("Retour enregistré avec succès !", true);
                    loadAbonnes();
                    cbAbonne.setValue(null);
                    cbCassette.getItems().clear();
                    loadAllLocations();
                } catch (SQLException e) { setStatus("Erreur : " + e.getMessage(), false); }
            }
        });
    }

    private void setStatus(String msg, boolean ok) {
        retourStatus.setText(msg);
        retourStatus.setStyle(ok ? "-fx-text-fill:#10b981;" : "-fx-text-fill:#f43f5e;");
    }
}
