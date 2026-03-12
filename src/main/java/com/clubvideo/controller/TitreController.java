package com.clubvideo.controller;

import com.clubvideo.dao.*;
import com.clubvideo.model.*;
import javafx.collections.*;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import java.sql.SQLException;
import java.util.List;

public class TitreController {

    @FXML private TableView<Titre>              table;
    @FXML private TableColumn<Titre,Integer>    colId, colCassettes;
    @FXML private TableColumn<Titre,String>     colTitre, colAuteur, colDuree, colCategorie, colActions;
    @FXML private TextField                     searchField;
    @FXML private Label                         statusLabel;

    private final TitreDAO     titreDao = new TitreDAO();
    private final CategorieDAO catDao   = new CategorieDAO();
    private final ObservableList<Titre> data = FXCollections.observableArrayList();

    @FXML public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("idTitre"));
        colTitre.setCellValueFactory(new PropertyValueFactory<>("titre"));
        colAuteur.setCellValueFactory(new PropertyValueFactory<>("auteur"));
        colDuree.setCellValueFactory(new PropertyValueFactory<>("dureeFormatted"));
        colCategorie.setCellValueFactory(new PropertyValueFactory<>("libelleCategorie"));

        colCategorie.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String s, boolean empty) {
                super.updateItem(s, empty);
                if (empty || s == null) { setText(null); setStyle(""); return; }
                setText(s); setStyle("-fx-text-fill:#a855f7;-fx-font-weight:600;");
            }
        });

        colActions.setCellFactory(col -> new TableCell<>() {
            final Button be = new Button("Modifier"), bd = new Button("Supprimer");
            final HBox box = new HBox(8, be, bd);
            { be.getStyleClass().addAll("btn-action","btn-warn"); bd.getStyleClass().addAll("btn-action","btn-danger");
              box.setPadding(new Insets(4,0,4,0));
              be.setOnAction(e -> openDialog(getTableView().getItems().get(getIndex())));
              bd.setOnAction(e -> handleDelete(getTableView().getItems().get(getIndex()))); }
            @Override protected void updateItem(String i, boolean empty) { super.updateItem(i, empty); setGraphic(empty ? null : box); }
        });

        table.setItems(data);
        loadData();
        searchField.textProperty().addListener((o,a,b) -> handleSearch());
    }

    private void loadData() {
        try { data.setAll(titreDao.findAll()); setStatus(data.size() + " titre(s)"); }
        catch (SQLException e) { showAlert("Erreur", e.getMessage()); }
    }

    @FXML private void handleSearch() {
        try { data.setAll(searchField.getText().isEmpty() ? titreDao.findAll() : titreDao.search(searchField.getText())); }
        catch (SQLException e) { showAlert("Erreur", e.getMessage()); }
    }
    @FXML private void handleAjouter() { openDialog(null); }
    @FXML private void handleRefresh() { searchField.clear(); loadData(); }

    private void openDialog(Titre existing) {
        try {
            List<Categorie> cats = catDao.findAll();
            Dialog<Titre> dlg = new Dialog<>();
            dlg.setTitle(existing == null ? "Nouveau titre" : "Modifier le titre");
            dlg.getDialogPane().getStylesheets().add(getClass().getResource("/com/clubvideo/css/style.css").toExternalForm());
            dlg.getDialogPane().getStyleClass().add("custom-dialog");

            TextField fTitre  = new TextField(existing!=null?existing.getTitre():""); fTitre.setPromptText("Titre du film"); fTitre.getStyleClass().add("field-input");
            TextField fAuteur = new TextField(existing!=null?existing.getAuteur():""); fAuteur.setPromptText("Réalisateur"); fAuteur.getStyleClass().add("field-input");
            TextField fDuree  = new TextField(existing!=null?String.valueOf(existing.getDuree()):""); fDuree.setPromptText("Durée en minutes"); fDuree.getStyleClass().add("field-input");
            ComboBox<Categorie> cbCat = new ComboBox<>(FXCollections.observableArrayList(cats)); cbCat.getStyleClass().add("field-input"); cbCat.setMaxWidth(Double.MAX_VALUE);
            if (existing != null) cats.stream().filter(c->c.getIdCategorie()==existing.getIdCategorie()).findFirst().ifPresent(cbCat::setValue);

            GridPane g = new GridPane(); g.setHgap(12); g.setVgap(12); g.setPadding(new Insets(20));
            g.addRow(0, lbl("Titre *"), fTitre); g.addRow(1, lbl("Réalisateur *"), fAuteur);
            g.addRow(2, lbl("Durée (min) *"), fDuree); g.addRow(3, lbl("Catégorie *"), cbCat);
            ColumnConstraints c1=new ColumnConstraints(130), c2=new ColumnConstraints(280); g.getColumnConstraints().addAll(c1,c2);
            dlg.getDialogPane().setContent(g);

            ButtonType save = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
            dlg.getDialogPane().getButtonTypes().addAll(save, ButtonType.CANCEL);
            dlg.setResultConverter(bt -> {
                if (bt == save) {
                    if (fTitre.getText().trim().isEmpty() || cbCat.getValue()==null) return null;
                    Titre t = existing != null ? existing : new Titre();
                    t.setTitre(fTitre.getText().trim()); t.setAuteur(fAuteur.getText().trim());
                    try { t.setDuree(Integer.parseInt(fDuree.getText().trim())); } catch(Exception e){ t.setDuree(0); }
                    t.setIdCategorie(cbCat.getValue().getIdCategorie()); return t;
                } return null;
            });
            dlg.showAndWait().ifPresent(t -> {
                try { if(existing==null){titreDao.insert(t);setStatus("Titre ajouté.");}else{titreDao.update(t);setStatus("Titre modifié.");} loadData(); }
                catch (SQLException e) { showAlert("Erreur", e.getMessage()); }
            });
        } catch (SQLException e) { showAlert("Erreur", e.getMessage()); }
    }

    private void handleDelete(Titre t) {
        Alert c = new Alert(Alert.AlertType.CONFIRMATION, "Supprimer \"" + t.getTitre() + "\" ?", ButtonType.YES, ButtonType.CANCEL);
        c.setHeaderText(null);
        c.showAndWait().ifPresent(b -> { if(b==ButtonType.YES){try{titreDao.delete(t.getIdTitre());loadData();setStatus("Titre supprimé.");}catch(SQLException e){showAlert("Impossible",e.getMessage());}} });
    }

    private Label lbl(String t) { Label l=new Label(t); l.getStyleClass().add("form-label"); return l; }
    private void setStatus(String m) { statusLabel.setText(m); }
    private void showAlert(String ti, String m) { Alert a=new Alert(Alert.AlertType.WARNING,m,ButtonType.OK); a.setTitle(ti); a.setHeaderText(null); a.showAndWait(); }
}
