package com.clubvideo.controller;

import com.clubvideo.dao.*;
import com.clubvideo.model.*;
import com.clubvideo.util.ExportPDF;
import javafx.collections.*;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import java.io.File;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class LocationController {

    // Tableau
    @FXML private TableView<Location>           tableLocations;
    @FXML private TableColumn<Location,String>  colAbonne, colTitre, colDate, colJours, colStatut;
    @FXML private TableColumn<Location,Integer> colCassette;
    @FXML private TableColumn<Location,Void>    colAction;
    @FXML private Label                         statusLabel;

    // Recherche
    @FXML private TextField searchAbonne, searchCassette;
    @FXML private VBox      suggestionBox;
    @FXML private ListView<String> suggestionList;

    // Formulaire nouvelle location
    @FXML private ComboBox<Abonne>   cbAbonne;
    @FXML private ComboBox<Cassette> cbCassette;
    @FXML private DatePicker         dpDate;

    private final LocationDAO  locDao  = new LocationDAO();
    private final AbonneDAO    aboDao  = new AbonneDAO();
    private final CassetteDAO  casDao  = new CassetteDAO();

    private ObservableList<Location> allData = FXCollections.observableArrayList();
    private List<String> allAbonneNames;

    @FXML
    public void initialize() {
        setupColumns();
        dpDate.setValue(LocalDate.now());
        loadCombos();
        loadData();
        setupSearch();
    }

    private void setupColumns() {
        colAbonne.setCellValueFactory(new PropertyValueFactory<>("nomAbonne"));
        colCassette.setCellValueFactory(new PropertyValueFactory<>("nCassette"));
        colTitre.setCellValueFactory(new PropertyValueFactory<>("titreCassette"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("dateLocation"));
        colJours.setCellValueFactory(new PropertyValueFactory<>("joursText"));

        // Colonne jours colorée
        colJours.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String s, boolean empty) {
                super.updateItem(s, empty);
                if (empty || s == null) { setText(null); setStyle(""); return; }
                setText(s);
                Location l = getTableView().getItems().get(getIndex());
                int j = l.getJoursEcoules();
                if (j > 14)      setStyle("-fx-text-fill:#f43f5e;-fx-font-weight:700;");
                else if (j > 7)  setStyle("-fx-text-fill:#fbbf24;-fx-font-weight:700;");
                else             setStyle("-fx-text-fill:#34d399;-fx-font-weight:700;");
            }
        });

        // Colonne statut badge
        colStatut.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String s, boolean empty) {
                super.updateItem(s, empty);
                if (empty) { setText(null); setStyle(""); return; }
                Location l = getTableView().getItems().get(getIndex());
                int j = l.getJoursEcoules();
                if (j > 14)     { setText(" Critique"); setStyle("-fx-text-fill:#f43f5e;-fx-font-weight:700;"); }
                else if (j > 7) { setText(" Retard");   setStyle("-fx-text-fill:#fbbf24;-fx-font-weight:700;"); }
                else            { setText("✓ En cours");  setStyle("-fx-text-fill:#34d399;-fx-font-weight:600;"); }
            }
        });

        // Colonne action retour
        colAction.setCellFactory(col -> new TableCell<>() {
            private final Button btn = new Button(" Retour");
            { btn.getStyleClass().addAll("btn-action", "btn-info");
              btn.setOnAction(e -> handleRetour(getTableView().getItems().get(getIndex()))); }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : btn);
            }
        });

        tableLocations.setItems(allData);
    }

    private void loadCombos() {
        try {
            List<Abonne>   abos = aboDao.findAvecQuota();
            List<Cassette> cass = casDao.findDisponibles();
            cbAbonne.setItems(FXCollections.observableArrayList(abos));
            cbCassette.setItems(FXCollections.observableArrayList(cass));
            allAbonneNames = aboDao.findAll().stream()
                .map(Abonne::getNomAbonne).collect(Collectors.toList());
        } catch (SQLException e) { showAlert("Erreur", e.getMessage()); }
    }

    private void loadData() {
        try {
            allData.setAll(locDao.findAll());
            applyFilter();
        } catch (SQLException e) { showAlert("Erreur", e.getMessage()); }
    }

    // ── Recherche / filtre ───────────────────────────────────────────
    private void setupSearch() {
        // Suggestion dropdown
        if (suggestionList != null) {
            suggestionList.setOnMouseClicked(e -> {
                String selected = suggestionList.getSelectionModel().getSelectedItem();
                if (selected != null) {
                    searchAbonne.setText(selected);
                    hideSuggestions();
                    applyFilter();
                }
            });
        }
    }

    @FXML
    private void handleSearch() {
        String query = searchAbonne.getText().trim().toLowerCase();
        applyFilter();

        // Suggestions autocomplete
        if (query.length() >= 2 && allAbonneNames != null) {
            List<String> matches = allAbonneNames.stream()
                .filter(n -> n.toLowerCase().contains(query))
                .limit(6).collect(Collectors.toList());
            if (!matches.isEmpty() && suggestionList != null && suggestionBox != null) {
                suggestionList.setItems(FXCollections.observableArrayList(matches));
                suggestionBox.setVisible(true);
                suggestionBox.setManaged(true);
            } else hideSuggestions();
        } else hideSuggestions();
    }

    private void hideSuggestions() {
        if (suggestionBox != null) {
            suggestionBox.setVisible(false);
            suggestionBox.setManaged(false);
        }
    }

    private void applyFilter() {
        String nameQ     = searchAbonne.getText().trim().toLowerCase();
        String cassetteQ = searchCassette != null ? searchCassette.getText().trim() : "";

        ObservableList<Location> filtered = allData.filtered(l -> {
            boolean nameMatch = nameQ.isEmpty() ||
                (l.getNomAbonne() != null && l.getNomAbonne().toLowerCase().contains(nameQ));
            boolean casMatch  = cassetteQ.isEmpty() ||
                String.valueOf(l.getNCassette()).contains(cassetteQ);
            return nameMatch && casMatch;
        });
        tableLocations.setItems(filtered);
        setStatus(filtered.size() + " / " + allData.size() + " location(s)");
    }

    @FXML
    private void handleReset() {
        searchAbonne.clear();
        if (searchCassette != null) searchCassette.clear();
        hideSuggestions();
        tableLocations.setItems(allData);
        setStatus(allData.size() + " location(s)");
    }

    // ── Nouvelle location ────────────────────────────────────────────
    @FXML
    private void handleAdd() {
        Abonne   abo = cbAbonne.getValue();
        Cassette cas = cbCassette.getValue();
        LocalDate dt = dpDate.getValue();

        if (abo == null || cas == null || dt == null) {
            setStatus("  Sélectionnez un abonné, une cassette et une date."); return;
        }
        try {
            locDao.insert(abo.getNAbonne(), cas.getNCassette(), dt);
            setStatus("✓  Location enregistrée — " + abo.getNomAbonne() + " / Cassette #" + cas.getNCassette());
            cbAbonne.setValue(null);
            cbCassette.setValue(null);
            dpDate.setValue(LocalDate.now());
            loadCombos();
            loadData();
        } catch (SQLException e) {
            setStatus("  " + e.getMessage());
        }
    }

    private void handleRetour(Location loc) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
            "Confirmer le retour de la cassette #" + loc.getNCassette()
            + " pour " + loc.getNomAbonne() + " ?",
            ButtonType.YES, ButtonType.CANCEL);
        confirm.setTitle("Retour cassette");
        confirm.setHeaderText(null);
        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.YES) {
                try {
                    locDao.delete(loc.getNAbonne(), loc.getNCassette());
                    loadCombos();
                    loadData();
                    setStatus("✓  Retour enregistré pour " + loc.getNomAbonne());
                } catch (SQLException e) { showAlert("Erreur", e.getMessage()); }
            }
        });
    }

    @FXML private void handleRefresh() { loadCombos(); loadData(); }

    @FXML
    private void handleExportPDF() {
        try {
            File f = ExportPDF.exportLocations(locDao.findAll());
            setStatus("✓  PDF exporté sur le Bureau : " + f.getName());
        } catch (Exception e) { showAlert("Erreur export", e.getMessage()); }
    }

    private void setStatus(String msg) {
        if (statusLabel != null) statusLabel.setText(msg);
    }

    private void showAlert(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        a.setTitle(title); a.setHeaderText(null); a.showAndWait();
    }
}
