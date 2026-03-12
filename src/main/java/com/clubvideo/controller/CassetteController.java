package com.clubvideo.controller;

import com.clubvideo.dao.*;
import com.clubvideo.util.ExportPDF;
import java.io.File;
import com.clubvideo.model.*;
import javafx.collections.*;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class CassetteController {

    @FXML private TableView<Cassette>              table;
    @FXML private TableColumn<Cassette,Integer>    colId;
    @FXML private TableColumn<Cassette,String>     colTitre, colCategorie, colDate, colPrix, colDispo, colActions;
    @FXML private TextField                        searchField;
    @FXML private Label                            statusLabel;

    private final CassetteDAO casDao  = new CassetteDAO();
    private final TitreDAO    titDao  = new TitreDAO();
    private final ObservableList<Cassette> data = FXCollections.observableArrayList();

    @FXML public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("nCassette"));
        colTitre.setCellValueFactory(new PropertyValueFactory<>("titreName"));
        colCategorie.setCellValueFactory(new PropertyValueFactory<>("categorieNom"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("dateAchat"));
        colPrix.setCellValueFactory(new PropertyValueFactory<>("prixFormatted"));
        colDispo.setCellValueFactory(new PropertyValueFactory<>("disponibiliteText"));

        // Colorer disponibilité
        colDispo.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String s, boolean empty) {
                super.updateItem(s, empty);
                if (empty||s==null){setText(null);setStyle("");return;}
                setText(s);
                Cassette c = getTableView().getItems().get(getIndex());
                setStyle(c.isDisponible() ? "-fx-text-fill:#10b981;-fx-font-weight:700;" : "-fx-text-fill:#f43f5e;-fx-font-weight:700;");
            }
        });

        colActions.setCellFactory(col -> new TableCell<>() {
            final Button be=new Button("Modifier"), bd=new Button("Supprimer");
            final HBox box=new HBox(8,be,bd);
            { be.getStyleClass().addAll("btn-action","btn-warn"); bd.getStyleClass().addAll("btn-action","btn-danger");
              box.setPadding(new Insets(4,0,4,0));
              be.setOnAction(e->openDialog(getTableView().getItems().get(getIndex())));
              bd.setOnAction(e->handleDelete(getTableView().getItems().get(getIndex()))); }
            @Override protected void updateItem(String i, boolean empty){super.updateItem(i,empty);setGraphic(empty?null:box);}
        });

        table.setItems(data);
        loadData();
        searchField.textProperty().addListener((o,a,b)->handleSearch());
    }

    private void loadData() {
        try { data.setAll(casDao.findAll()); setStatus(data.size()+" cassette(s)"); }
        catch (SQLException e) { showAlert("Erreur",e.getMessage()); }
    }

    @FXML private void handleSearch() {
        String kw=searchField.getText().toLowerCase();
        if(kw.isEmpty()){loadData();return;}
        ObservableList<Cassette> filtered=FXCollections.observableArrayList();
        for(Cassette c:data) if(c.getTitreName()!=null&&c.getTitreName().toLowerCase().contains(kw)) filtered.add(c);
        table.setItems(filtered);
    }
    @FXML private void handleAjouter() { openDialog(null); }
    @FXML private void handleRefresh() { searchField.clear(); loadData(); }

    private void openDialog(Cassette existing) {
        try {
            List<Titre> titres = titDao.findAll();
            Dialog<Cassette> dlg = new Dialog<>();
            dlg.setTitle(existing==null?"Nouvelle cassette":"Modifier la cassette");
            dlg.getDialogPane().getStylesheets().add(getClass().getResource("/com/clubvideo/css/style.css").toExternalForm());
            dlg.getDialogPane().getStyleClass().add("custom-dialog");

            ComboBox<Titre> cbTitre = new ComboBox<>(FXCollections.observableArrayList(titres)); cbTitre.getStyleClass().add("field-input"); cbTitre.setMaxWidth(Double.MAX_VALUE);
            DatePicker dpDate = new DatePicker(existing!=null?existing.getDateAchat():LocalDate.now()); dpDate.getStyleClass().add("field-input");
            TextField fPrix = new TextField(existing!=null?String.valueOf(existing.getPrix()):""); fPrix.setPromptText("Prix en FCFA"); fPrix.getStyleClass().add("field-input");
            if (existing!=null) titres.stream().filter(t->t.getIdTitre()==existing.getIdTitre()).findFirst().ifPresent(cbTitre::setValue);

            GridPane g=new GridPane(); g.setHgap(12); g.setVgap(12); g.setPadding(new Insets(20));
            g.addRow(0,lbl("Titre *"),cbTitre); g.addRow(1,lbl("Date achat *"),dpDate); g.addRow(2,lbl("Prix *"),fPrix);
            ColumnConstraints c1=new ColumnConstraints(120),c2=new ColumnConstraints(300); g.getColumnConstraints().addAll(c1,c2);
            dlg.getDialogPane().setContent(g);

            ButtonType save=new ButtonType("Enregistrer",ButtonBar.ButtonData.OK_DONE);
            dlg.getDialogPane().getButtonTypes().addAll(save,ButtonType.CANCEL);
            dlg.setResultConverter(bt->{
                if(bt==save){
                    if(cbTitre.getValue()==null) return null;
                    Cassette c=existing!=null?existing:new Cassette();
                    c.setIdTitre(cbTitre.getValue().getIdTitre());
                    c.setDateAchat(dpDate.getValue()!=null?dpDate.getValue():LocalDate.now());
                    try{c.setPrix(Double.parseDouble(fPrix.getText().trim()));}catch(Exception e){c.setPrix(0);}
                    return c;
                } return null;
            });
            dlg.showAndWait().ifPresent(c->{
                try{if(existing==null){casDao.insert(c);setStatus("Cassette ajoutée.");}else{casDao.update(c);setStatus("Cassette modifiée.");}loadData();}
                catch(SQLException e){showAlert("Erreur",e.getMessage());}
            });
        } catch(SQLException e){showAlert("Erreur",e.getMessage());}
    }

    private void handleDelete(Cassette c) {
        Alert conf=new Alert(Alert.AlertType.CONFIRMATION,"Supprimer la cassette #"+c.getNCassette()+" ?",ButtonType.YES,ButtonType.CANCEL); conf.setHeaderText(null);
        conf.showAndWait().ifPresent(b->{if(b==ButtonType.YES){try{casDao.delete(c.getNCassette());loadData();setStatus("Cassette supprimée.");}catch(SQLException e){showAlert("Impossible",e.getMessage());}}});
    }

    private Label lbl(String t){Label l=new Label(t);l.getStyleClass().add("form-label");return l;}
    private void setStatus(String m){statusLabel.setText(m);}
    private void showAlert(String ti,String m){Alert a=new Alert(Alert.AlertType.WARNING,m,ButtonType.OK);a.setTitle(ti);a.setHeaderText(null);a.showAndWait();}

    @FXML
    private void handleExportPDF() {
        try {
            File f = ExportPDF.exportCassettes(casDao.findAll());
            setStatus("✓ PDF exporté : " + f.getName());
            javafx.scene.control.Alert a = new javafx.scene.control.Alert(
                javafx.scene.control.Alert.AlertType.INFORMATION,
                "Fichier enregistré sur le Bureau :\n" + f.getName(),
                javafx.scene.control.ButtonType.OK);
            a.setTitle("Export réussi"); a.setHeaderText("PDF généré !"); a.showAndWait();
        } catch (Exception e) { showAlert("Erreur export", e.getMessage()); }
    }

}