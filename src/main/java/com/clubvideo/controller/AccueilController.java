package com.clubvideo.controller;

import com.clubvideo.dao.*;
import com.clubvideo.model.Location;
import javafx.collections.*;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import java.sql.SQLException;
import java.util.List;
import java.util.stream.Collectors;

public class AccueilController {

    @FXML private Label lblCassettes, lblCassetteSub;
    @FXML private Label lblAbonnes;
    @FXML private Label lblLocations;
    @FXML private Label lblTitres, lblTitreSub;
    @FXML private Label lblRetards;

    @FXML private PieChart pieChart;

    @FXML private TableView<Location>           tableRetards;
    @FXML private TableColumn<Location,String>  colRetAbonne, colRetTitre, colRetDate, colRetJours;
    @FXML private TableColumn<Location,Integer> colRetCassette;

    @FXML
    public void initialize() {
        colRetAbonne.setCellValueFactory(new PropertyValueFactory<>("nomAbonne"));
        colRetCassette.setCellValueFactory(new PropertyValueFactory<>("nCassette"));
        colRetTitre.setCellValueFactory(new PropertyValueFactory<>("titreCassette"));
        colRetDate.setCellValueFactory(new PropertyValueFactory<>("dateLocation"));
        colRetJours.setCellValueFactory(new PropertyValueFactory<>("joursText"));

        colRetJours.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String s, boolean empty) {
                super.updateItem(s, empty);
                if (empty || s == null) { setText(null); setStyle(""); return; }
                setText(s);
                setStyle("-fx-text-fill:#f43f5e;-fx-font-weight:700;");
            }
        });

        loadStats();
    }

    private void loadStats() {
        try {
            CassetteDAO  casDao = new CassetteDAO();
            AbonneDAO    aboDao = new AbonneDAO();
            LocationDAO  locDao = new LocationDAO();
            TitreDAO     titDao = new TitreDAO();
            CategorieDAO catDao = new CategorieDAO();

            int totalCassettes = casDao.findAll().size();
            int disponibles    = casDao.findDisponibles().size();
            int louees         = totalCassettes - disponibles;

            lblCassettes.setText(String.valueOf(totalCassettes));
            lblCassetteSub.setText(disponibles + " disponibles");
            lblAbonnes.setText(String.valueOf(aboDao.findAll().size()));

            List<Location> locs = locDao.findAll();
            lblLocations.setText(String.valueOf(locs.size()));
            lblTitres.setText(String.valueOf(titDao.findAll().size()));
            lblTitreSub.setText(catDao.findAll().size() + " catégories");

            // Retards > 7 jours
            List<Location> retards = locs.stream()
                .filter(l -> l.getJoursEcoules() > 7)
                .collect(Collectors.toList());
            lblRetards.setText(String.valueOf(retards.size()));
            tableRetards.setItems(FXCollections.observableArrayList(retards));

            // PieChart
            pieChart.getData().clear();
            pieChart.setStyle("-fx-background-color: transparent;");
            if (totalCassettes > 0) {
                PieChart.Data dDispo = new PieChart.Data("Disponibles (" + disponibles + ")", Math.max(disponibles, 0));
                PieChart.Data dLouee = new PieChart.Data("Louées (" + louees + ")", Math.max(louees, 0));
                pieChart.getData().addAll(dDispo, dLouee);

                // Appliquer les couleurs après ajout
                javafx.application.Platform.runLater(() -> {
                    if (!pieChart.getData().isEmpty()) {
                        pieChart.getData().get(0).getNode().setStyle("-fx-pie-color: #10b981;");
                        if (pieChart.getData().size() > 1)
                            pieChart.getData().get(1).getNode().setStyle("-fx-pie-color: #f43f5e;");
                    }
                    // Fond transparent
                    Node bg = pieChart.lookup(".chart-plot-background");
                    if (bg != null) bg.setStyle("-fx-background-color: transparent;");
                    Node legend = pieChart.lookup(".chart-legend");
                    if (legend != null) legend.setStyle("-fx-background-color: transparent;");
                });
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
