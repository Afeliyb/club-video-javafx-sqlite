package com.clubvideo.controller;

import com.clubvideo.dao.AbonneDAO;
import com.clubvideo.model.Abonne;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.sql.SQLException;
import java.util.List;

public class ContactController {

    @FXML private ComboBox<Abonne> cbAbonne;
    @FXML private ComboBox<String> cbObjet;
    @FXML private TextArea         taMessage;
    @FXML private Label            lblEmailAbonne;
    @FXML private Label            lblStatus;

    private final AbonneDAO dao = new AbonneDAO();

    private static final List<String> OBJETS = List.of(
        "Club Vidéo ESGIS — Rappel de retour",
        "Club Vidéo ESGIS — Retard constaté",
        "Club Vidéo ESGIS — Confirmation d'abonnement",
        "Club Vidéo ESGIS — Information importante",
        "Club Vidéo ESGIS — Renouvellement d'abonnement"
    );

    @FXML
    public void initialize() {
        cbObjet.setItems(FXCollections.observableArrayList(OBJETS));
        cbObjet.setValue(OBJETS.get(0));

        try {
            List<Abonne> abonnes = dao.findAll();
            cbAbonne.setItems(FXCollections.observableArrayList(abonnes));
        } catch (SQLException e) {
            lblStatus.setText("Erreur chargement abonnés : " + e.getMessage());
        }

        // Affiche l'email quand on sélectionne un abonné
        cbAbonne.setOnAction(e -> {
            Abonne sel = cbAbonne.getValue();
            if (sel == null) { lblEmailAbonne.setText(""); return; }
            if (sel.hasEmail()) {
                lblEmailAbonne.setText("  " + sel.getEmail()
                    + (sel.getTelephone().isBlank() ? "" : "   |   " + sel.getTelephone()));
                lblEmailAbonne.setStyle("-fx-text-fill:#34d399;");
            } else {
                lblEmailAbonne.setText("Aucun email enregistré pour cet abonné.");
                lblEmailAbonne.setStyle("-fx-text-fill:#f43f5e;");
            }
            // Pré-remplir le message avec le nom
            if (taMessage.getText().isBlank()) {
                taMessage.setText("Bonjour " + sel.getNomAbonne() + ",\n\n"
                    + "\n\nCordialement,\nClub Vidéo ESGIS\nTél : +228 97 44 75 63");
                taMessage.positionCaret(taMessage.getText().indexOf("\n\n") + 2);
            }
        });
    }

    @FXML
    private void handleEnvoyer() {
        Abonne dest = cbAbonne.getValue();
        if (dest == null) { lblStatus.setText("Sélectionnez un abonné."); return; }
        if (!dest.hasEmail()) { lblStatus.setText("Cet abonné n'a pas d'email."); return; }

        String objet   = cbObjet.getValue() != null ? cbObjet.getValue() : "Club Vidéo ESGIS";
        String message = taMessage.getText().trim();
        if (message.isBlank()) { lblStatus.setText("Rédigez un message."); return; }

        try {
            String uri = "mailto:" + dest.getEmail()
                + "?subject=" + encode(objet)
                + "&body="    + encode(message);
            String os = System.getProperty("os.name").toLowerCase();
            if (os.contains("win"))
                new ProcessBuilder("cmd", "/c", "start", "", uri).start();
            else if (os.contains("mac"))
                new ProcessBuilder("open", uri).start();
            else
                new ProcessBuilder("xdg-open", uri).start();
            lblStatus.setText("Messagerie ouverte pour " + dest.getNomAbonne());
        } catch (Exception e) {
            lblStatus.setText("Erreur : " + e.getMessage());
        }
    }

    @FXML
    private void handleEffacer() {
        cbAbonne.setValue(null);
        cbObjet.setValue(OBJETS.get(0));
        taMessage.clear();
        lblEmailAbonne.setText("");
        lblStatus.setText("");
    }

    private String encode(String s) {
        try { return java.net.URLEncoder.encode(s, "UTF-8").replace("+", "%20"); }
        catch (Exception e) { return s.replace(" ", "%20"); }
    }
}
