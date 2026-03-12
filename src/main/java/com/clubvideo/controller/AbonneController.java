package com.clubvideo.controller;

import com.clubvideo.dao.AbonneDAO;
import com.clubvideo.util.ExportPDF;
import com.clubvideo.model.Abonne;
import javafx.collections.*;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import java.io.File;
import java.sql.SQLException;
import java.time.LocalDate;

public class AbonneController {

    @FXML private TableView<Abonne>           table;
    @FXML private TableColumn<Abonne,Integer> colId;
    @FXML private TableColumn<Abonne,String>  colNom, colEmail, colTel, colAdresse, colDateAbo, colQuota, colActions;
    @FXML private TextField searchField;
    @FXML private Label     statusLabel;

    private final AbonneDAO dao = new AbonneDAO();
    private final ObservableList<Abonne> data = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("nAbonne"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nomAbonne"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colTel.setCellValueFactory(new PropertyValueFactory<>("telephone"));
        colAdresse.setCellValueFactory(new PropertyValueFactory<>("adresseAbonne"));
        colDateAbo.setCellValueFactory(new PropertyValueFactory<>("dateAbonnement"));
        colQuota.setCellValueFactory(new PropertyValueFactory<>("quotaText"));

        colQuota.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                setText(item);
                Abonne ab = getTableView().getItems().get(getIndex());
                if (ab.getNombreLocation() >= 3) setStyle("-fx-text-fill:#f43f5e;-fx-font-weight:700;");
                else if (ab.getNombreLocation() > 0) setStyle("-fx-text-fill:#fbbf24;-fx-font-weight:700;");
                else setStyle("-fx-text-fill:#34d399;-fx-font-weight:700;");
            }
        });

        colActions.setCellFactory(col -> new TableCell<>() {
            private final Button be  = new Button("Modifier");
            private final Button bm  = new Button("Mail");
            private final Button bd  = new Button("Supprimer");
            private final HBox box   = new HBox(6, be, bm, bd);
            {
                be.getStyleClass().addAll("btn-action", "btn-warn");
                bm.getStyleClass().addAll("btn-action", "btn-info");
                bd.getStyleClass().addAll("btn-action", "btn-danger");
                box.setPadding(new Insets(4, 0, 4, 0));
                be.setOnAction(e -> openDialog(getTableView().getItems().get(getIndex())));
                bm.setOnAction(e -> ouvrirMail(getTableView().getItems().get(getIndex())));
                bd.setOnAction(e -> handleDelete(getTableView().getItems().get(getIndex())));
            }
            @Override protected void updateItem(String i, boolean empty) {
                super.updateItem(i, empty);
                if (empty) { setGraphic(null); return; }
                Abonne ab = getTableView().getItems().get(getIndex());
                bm.setDisable(!ab.hasEmail());
                bm.setOpacity(ab.hasEmail() ? 1.0 : 0.4);
                setGraphic(box);
            }
        });

        table.setItems(data);
        loadData();
        searchField.textProperty().addListener((o, a, b) -> handleSearch());
    }

    private void loadData() {
        try { data.setAll(dao.findAll()); setStatus(data.size() + " abonné(s)"); }
        catch (SQLException e) { showAlert(Alert.AlertType.ERROR, "Erreur", e.getMessage()); }
    }

    @FXML private void handleSearch() {
        try { data.setAll(searchField.getText().isBlank() ? dao.findAll() : dao.search(searchField.getText())); }
        catch (SQLException e) { showAlert(Alert.AlertType.ERROR, "Erreur", e.getMessage()); }
    }

    @FXML private void handleAjouter() { openDialog(null); }
    @FXML private void handleRefresh() { searchField.clear(); loadData(); }

    private void ouvrirMail(Abonne a) {
        if (!a.hasEmail()) { setStatus("Cet abonné n'a pas d'adresse email."); return; }
        try {
            String uri = "mailto:" + a.getEmail()
                + "?subject=" + encodeURI("Club Video ESGIS - Message")
                + "&body="    + encodeURI("Bonjour " + a.getNomAbonne() + ",\n\nCordialement,\nClub Video ESGIS");
            ouvrirUri(uri);
            setStatus("Messagerie ouverte pour " + a.getNomAbonne());
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible d'ouvrir la messagerie : " + e.getMessage());
        }
    }

    private void ouvrirUri(String uri) throws Exception {
        String os = System.getProperty("os.name").toLowerCase();
        if (os.contains("win"))
            new ProcessBuilder("cmd", "/c", "start", "", uri).start();
        else if (os.contains("mac"))
            new ProcessBuilder("open", uri).start();
        else
            new ProcessBuilder("xdg-open", uri).start();
    }

    private String encodeURI(String s) {
        return s.replace(" ", "%20").replace("\n", "%0A").replace(",", "%2C")
                .replace("é", "%C3%A9").replace("è", "%C3%A8").replace("ê", "%C3%AA")
                .replace("à", "%C3%A0").replace("ô", "%C3%B4").replace("î", "%C3%AE");
    }

    private void openDialog(Abonne existing) {
        Dialog<Abonne> dlg = new Dialog<>();
        dlg.setTitle(existing == null ? "Nouvel abonné" : "Modifier l'abonné");
        dlg.getDialogPane().getStylesheets().add(
            getClass().getResource("/com/clubvideo/css/style.css").toExternalForm());
        dlg.getDialogPane().getStyleClass().add("custom-dialog");

        TextField fNom  = field(existing != null ? existing.getNomAbonne() : "",    "Nom et Prénom *");
        TextField fAdr  = field(existing != null ? existing.getAdresseAbonne() : "", "Adresse postale");
        TextField fEmail= field(existing != null ? existing.getEmail() : "",          "Email (ex: nom@gmail.com)");
        TextField fTel  = field(existing != null ? existing.getTelephone() : "",      "Téléphone (ex: +22890...)");
        DatePicker dpAbo = new DatePicker(existing != null ? existing.getDateAbonnement() : LocalDate.now());
        dpAbo.getStyleClass().add("field-input");

        GridPane g = new GridPane();
        g.setHgap(12); g.setVgap(12); g.setPadding(new Insets(20));
        g.addRow(0, lbl("Nom complet *"),    fNom);
        g.addRow(1, lbl("Adresse"),          fAdr);
        g.addRow(2, lbl("Email"),            fEmail);
        g.addRow(3, lbl("Téléphone"),        fTel);
        g.addRow(4, lbl("Date abonnement *"),dpAbo);
        g.getColumnConstraints().addAll(new ColumnConstraints(150), new ColumnConstraints(280));
        dlg.getDialogPane().setContent(g);

        ButtonType save = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        dlg.getDialogPane().getButtonTypes().addAll(save, ButtonType.CANCEL);
        dlg.setResultConverter(bt -> {
            if (bt == save) {
                String n = fNom.getText().trim();
                if (n.isEmpty()) return null;
                Abonne a = existing != null ? existing : new Abonne();
                a.setNomAbonne(n);
                a.setAdresseAbonne(fAdr.getText().trim());
                a.setEmail(fEmail.getText().trim());
                a.setTelephone(fTel.getText().trim());
                a.setDateAbonnement(dpAbo.getValue() != null ? dpAbo.getValue() : LocalDate.now());
                a.setDateEntree(dpAbo.getValue() != null ? dpAbo.getValue() : LocalDate.now());
                return a;
            }
            return null;
        });
        dlg.showAndWait().ifPresent(a -> {
            try {
                if (existing == null) { dao.insert(a); setStatus("Abonné ajouté."); }
                else                  { dao.update(a); setStatus("Abonné modifié."); }
                loadData();
            } catch (SQLException e) { showAlert(Alert.AlertType.ERROR, "Erreur", e.getMessage()); }
        });
    }

    private void handleDelete(Abonne a) {
        Alert c = new Alert(Alert.AlertType.CONFIRMATION,
            "Supprimer l'abonné \"" + a.getNomAbonne() + "\" ?", ButtonType.YES, ButtonType.CANCEL);
        c.setHeaderText(null);
        c.showAndWait().ifPresent(b -> {
            if (b == ButtonType.YES) {
                try { dao.delete(a.getNAbonne()); loadData(); setStatus("Abonné supprimé."); }
                catch (SQLException e) { showAlert(Alert.AlertType.ERROR, "Impossible", e.getMessage()); }
            }
        });
    }

    @FXML
    private void handleExportPDF() {
        try {
            File f = ExportPDF.exportAbonnes(dao.findAll());
            setStatus("PDF exporté : " + f.getName());
        } catch (Exception e) { showAlert(Alert.AlertType.ERROR, "Erreur export", e.getMessage()); }
    }

    private TextField field(String val, String prompt) {
        TextField tf = new TextField(val);
        tf.setPromptText(prompt);
        tf.getStyleClass().add("field-input");
        return tf;
    }
    private Label lbl(String t) { Label l = new Label(t); l.getStyleClass().add("form-label"); return l; }
    private void setStatus(String m) { statusLabel.setText(m); }
    private void showAlert(Alert.AlertType t, String ti, String m) {
        Alert a = new Alert(t, m, ButtonType.OK); a.setTitle(ti); a.setHeaderText(null); a.showAndWait();
    }
}
