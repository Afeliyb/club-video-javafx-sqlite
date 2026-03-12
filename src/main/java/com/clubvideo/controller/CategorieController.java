package com.clubvideo.controller;

import com.clubvideo.dao.CategorieDAO;
import com.clubvideo.model.Categorie;
import javafx.collections.*;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;

import java.sql.SQLException;
import java.util.List;

/**
 * Contrôleur CRUD pour les Catégories.
 */
public class CategorieController {

    @FXML private TableView<Categorie>          table;
    @FXML private TableColumn<Categorie, Integer> colId;
    @FXML private TableColumn<Categorie, String>  colLibelle;
    @FXML private TableColumn<Categorie, String>  colActions;
    @FXML private TextField                     searchField;
    @FXML private Label                         statusLabel;

    private final CategorieDAO dao = new CategorieDAO();
    private final ObservableList<Categorie> data = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("idCategorie"));
        colLibelle.setCellValueFactory(new PropertyValueFactory<>("libelleCategorie"));

        // Colonne Actions avec boutons Modifier / Supprimer
        colActions.setCellFactory(col -> new TableCell<>() {
            private final Button btnEdit = new Button("Modifier");
            private final Button btnDel  = new Button("Supprimer");
            private final HBox   box     = new HBox(8, btnEdit, btnDel);
            {
                btnEdit.getStyleClass().addAll("btn-action","btn-warn");
                btnDel.getStyleClass().addAll("btn-action","btn-danger");
                box.setPadding(new Insets(4, 0, 4, 0));
                btnEdit.setOnAction(e -> {
                    Categorie cat = getTableView().getItems().get(getIndex());
                    openDialog(cat);
                });
                btnDel.setOnAction(e -> {
                    Categorie cat = getTableView().getItems().get(getIndex());
                    handleDelete(cat);
                });
            }
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : box);
            }
        });

        table.setItems(data);
        loadData();

        // Recherche en temps réel
        searchField.textProperty().addListener((o, a, b) -> handleSearch());
    }

    private void loadData() {
        try {
            List<Categorie> cats = dao.findAll();
            data.setAll(cats);
            setStatus(cats.size() + " catégorie(s) trouvée(s)");
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Erreur chargement", e.getMessage());
        }
    }

    @FXML
    private void handleSearch() {
        String kw = searchField.getText().trim();
        try {
            if (kw.isEmpty()) loadData();
            else data.setAll(dao.search(kw));
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Erreur recherche", e.getMessage());
        }
    }

    @FXML
    private void handleAjouter() {
        openDialog(null);
    }

    @FXML
    private void handleRefresh() {
        searchField.clear();
        loadData();
    }

    private void openDialog(Categorie existing) {
        Dialog<Categorie> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Nouvelle catégorie" : "Modifier la catégorie");
        dialog.getDialogPane().getStylesheets().add(
            getClass().getResource("/com/clubvideo/css/style.css").toExternalForm()
        );
        dialog.getDialogPane().getStyleClass().add("custom-dialog");

        // Champ
        TextField field = new TextField();
        field.setPromptText("Libellé de la catégorie");
        field.getStyleClass().add("field-input");
        if (existing != null) field.setText(existing.getLibelleCategorie());

        VBox content = new VBox(10,
            new Label("Libellé :"),
            field
        );
        content.setPadding(new Insets(20));
        content.getStyleClass().add("dialog-content");
        dialog.getDialogPane().setContent(content);

        ButtonType saveBtn = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancel  = new ButtonType("Annuler",     ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, cancel);

        dialog.setResultConverter(bt -> {
            if (bt == saveBtn) {
                String lib = field.getText().trim();
                if (lib.isEmpty()) return null;
                Categorie cat = existing != null ? existing : new Categorie();
                cat.setLibelleCategorie(lib);
                return cat;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(cat -> {
            try {
                if (existing == null) {
                    dao.insert(cat);
                    setStatus("Catégorie ajoutée avec succès.");
                } else {
                    dao.update(cat);
                    setStatus("Catégorie modifiée avec succès.");
                }
                loadData();
            } catch (SQLException e) {
                showAlert(Alert.AlertType.ERROR, "Erreur", e.getMessage());
            }
        });
    }

    private void handleDelete(Categorie cat) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
            "Supprimer la catégorie \"" + cat.getLibelleCategorie() + "\" ?",
            ButtonType.YES, ButtonType.CANCEL
        );
        confirm.setTitle("Confirmation");
        confirm.setHeaderText(null);
        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.YES) {
                try {
                    dao.delete(cat.getIdCategorie());
                    loadData();
                    setStatus("Catégorie supprimée.");
                } catch (SQLException e) {
                    showAlert(Alert.AlertType.ERROR, "Impossible de supprimer", e.getMessage());
                }
            }
        });
    }

    private void setStatus(String msg) {
        statusLabel.setText(msg);
    }

    private void showAlert(Alert.AlertType type, String title, String msg) {
        Alert alert = new Alert(type, msg, ButtonType.OK);
        alert.setTitle(title); alert.setHeaderText(null); alert.showAndWait();
    }
}
