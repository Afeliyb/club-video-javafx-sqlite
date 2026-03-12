package com.clubvideo.controller;

import com.clubvideo.MainApp;
import com.clubvideo.dao.LocationDAO;
import com.clubvideo.model.Location;
import com.clubvideo.util.NotificationService;
import com.clubvideo.util.NotificationService.Notification;
import com.clubvideo.util.ThemeManager;
import javafx.animation.*;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import javafx.util.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class MainController {

    @FXML private Label     labelUsername, labelRole, labelAvatar, labelDate, labelPageTitle;
    @FXML private StackPane contentArea;
    @FXML private StackPane logoPane;
    @FXML private Label     notifBadge;
    @FXML private Button    btnTheme;
    @FXML private Label     themeIconLabel;
    @FXML private HBox      appRoot;

    @FXML private Button btnHome, btnCategories, btnTitres, btnCassettes;
    @FXML private Button btnAbonnes, btnLocations, btnRetours, btnContact;

    private Button currentActive;

    @FXML
    public void initialize() {
        String date = LocalDate.now().format(
            DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", Locale.FRENCH));
        labelDate.setText(date.substring(0,1).toUpperCase() + date.substring(1));

        // Logo animé (rotation lente)
        RotateTransition spin = new RotateTransition(Duration.seconds(8), logoPane);
        spin.setByAngle(360);
        spin.setCycleCount(RotateTransition.INDEFINITE);
        spin.setInterpolator(Interpolator.LINEAR);
        spin.play();

        loadNotifications();
        updateNotifBadge();
        updateThemeButton();
        setActive(btnHome);
        loadPage("accueil");
    }

    public void initUser(String username, String role) {
        labelUsername.setText(username);
        labelRole.setText(role.equals("administrateur") ? "Administrateur" : "Gestionnaire");
        labelAvatar.setText(username.substring(0,1).toUpperCase());
    }

    // ── Navigation ───────────────────────────────────────────────────
    @FXML private void goHome()       { navigate(btnHome,       "accueil",    "Accueil"); }
    @FXML private void goCategories() { navigate(btnCategories, "categories", "Catégories"); }
    @FXML private void goTitres()     { navigate(btnTitres,     "titres",     "Titres"); }
    @FXML private void goCassettes()  { navigate(btnCassettes,  "cassettes",  "Cassettes"); }
    @FXML private void goAbonnes()    { navigate(btnAbonnes,    "abonnes",    "Abonnés"); }
    @FXML private void goLocations()  { navigate(btnLocations,  "locations",  "Locations"); }
    @FXML private void goRetours()    { navigate(btnRetours,    "retours",    "Retours"); }
    @FXML private void goContact()    { navigate(btnContact,    "contact",    "Contact"); }

    private void navigate(Button btn, String fxml, String title) {
        setActive(btn);
        labelPageTitle.setText(title);
        loadPage(fxml);
    }

    private void setActive(Button btn) {
        if (currentActive != null) currentActive.getStyleClass().remove("sb-active");
        btn.getStyleClass().add("sb-active");
        currentActive = btn;
    }

    private void loadPage(String name) {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/com/clubvideo/fxml/" + name + ".fxml"));
            Node node = loader.load();
            node.setOpacity(0);
            node.setTranslateY(8);
            contentArea.getChildren().setAll(node);
            FadeTransition ft = new FadeTransition(Duration.millis(180), node);
            ft.setToValue(1);
            TranslateTransition tt = new TranslateTransition(Duration.millis(180), node);
            tt.setToY(0);
            tt.setInterpolator(Interpolator.EASE_OUT);
            new ParallelTransition(ft, tt).play();
        } catch (Exception e) {
            Label err = new Label("Erreur : " + e.getMessage());
            err.setStyle("-fx-text-fill:#f43f5e;");
            contentArea.getChildren().setAll(err);
            e.printStackTrace();
        }
    }

    // ── Thème ────────────────────────────────────────────────────────
    @FXML
    private void handleToggleTheme() {
        ThemeManager.toggle();
        updateThemeButton();
    }

    private void updateThemeButton() {
        if (btnTheme != null)
            btnTheme.setText(ThemeManager.isDark() ? "Thème clair" : "Thème sombre");
        if (themeIconLabel != null)
            themeIconLabel.setText(ThemeManager.isDark() ? "\uf185" : "\uf186");
    }

    // ── Panneau notifications glissant (sans freeze) ─────────────────
    @FXML
    private void handleNotifications() {
        NotificationService.markAllRead();
        updateNotifBadge();
        showNotifPanel();
    }

    private void showNotifPanel() {
        StackPane root = (StackPane) appRoot.getScene().getRoot();

        // Overlay semi-transparent pleine fenêtre
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0,0,0,0.40);");

        // Panneau à droite — occupe toute la hauteur via HBox
        HBox wrapper = new HBox();
        wrapper.setAlignment(Pos.TOP_RIGHT);
        StackPane.setAlignment(wrapper, Pos.TOP_RIGHT);
        wrapper.prefWidthProperty().bind(root.widthProperty());
        wrapper.prefHeightProperty().bind(root.heightProperty());

        VBox panel = new VBox(0);
        panel.getStyleClass().add("notif-panel");
        panel.setPrefWidth(340);
        panel.setMaxWidth(340);
        panel.prefHeightProperty().bind(root.heightProperty());

        // En-tête
        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(22, 20, 18, 20));
        header.setStyle("-fx-border-color: transparent transparent #334155 transparent; -fx-border-width: 0 0 1 0;");
        Label title = new Label("Notifications");
        title.getStyleClass().add("notif-panel-title");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Button close = new Button("\u00D7");
        close.getStyleClass().add("notif-close-btn");
        header.getChildren().addAll(title, spacer, close);
        panel.getChildren().add(header);

        // Contenu scrollable
        VBox items = new VBox(10);
        items.setPadding(new Insets(16, 16, 16, 16));
        List<Notification> notifs = NotificationService.getAll();
        if (notifs.isEmpty()) {
            Label empty = new Label("Aucune notification.");
            empty.setStyle("-fx-text-fill:#64748b; -fx-font-size:13px;");
            items.getChildren().add(empty);
        } else {
            for (Notification n : notifs) {
                VBox card = new VBox(5);
                card.setPadding(new Insets(12, 14, 12, 14));
                String style = n.type == NotificationService.Type.DANGER  ? "notif-item notif-danger"
                             : n.type == NotificationService.Type.WARNING ? "notif-item notif-warn"
                             : "notif-item notif-info";
                card.getStyleClass().addAll(style.split(" "));
                Label t = new Label(n.title);
                t.getStyleClass().add("notif-item-title");
                Label m = new Label(n.message);
                m.getStyleClass().add("notif-item-sub");
                m.setWrapText(true);
                m.setMaxWidth(290);
                card.getChildren().addAll(t, m);
                items.getChildren().add(card);
            }
        }
        ScrollPane scroll = new ScrollPane(items);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent; -fx-border-color: transparent;");
        VBox.setVgrow(scroll, Priority.ALWAYS);
        panel.getChildren().add(scroll);

        wrapper.getChildren().add(panel);
        overlay.getChildren().add(wrapper);
        root.getChildren().add(overlay);

        // Slide-in depuis la droite
        panel.setTranslateX(340);
        TranslateTransition slideIn = new TranslateTransition(Duration.millis(260), panel);
        slideIn.setToX(0);
        slideIn.setInterpolator(Interpolator.EASE_OUT);
        slideIn.play();

        Runnable closePanel = () -> {
            TranslateTransition out = new TranslateTransition(Duration.millis(200), panel);
            out.setToX(340);
            out.setInterpolator(Interpolator.EASE_IN);
            out.setOnFinished(e -> root.getChildren().remove(overlay));
            out.play();
        };

        close.setOnAction(e -> closePanel.run());

        // Clic sur le fond = ferme
        overlay.addEventFilter(MouseEvent.MOUSE_CLICKED, e -> {
            double px = panel.localToScene(panel.getBoundsInLocal()).getMinX();
            if (e.getSceneX() < px) { closePanel.run(); e.consume(); }
        });
    }

    private void updateNotifBadge() {
        if (notifBadge == null) return;
        long count = NotificationService.countUnread();
        notifBadge.setText(String.valueOf(count));
        notifBadge.setVisible(count > 0);
    }

    private void loadNotifications() {
        NotificationService.clear();
        try {
            List<Location> locs = new LocationDAO().findAll();
            int retards = (int) locs.stream().filter(l -> l.getJoursEcoules() > 7).count();
            int urgents  = (int) locs.stream().filter(l -> l.getJoursEcoules() > 14).count();

            if (urgents > 0)
                NotificationService.add("Retards critiques",
                    urgents + " cassette(s) non retournée(s) depuis plus de 14 jours.",
                    NotificationService.Type.DANGER);
            if (retards - urgents > 0)
                NotificationService.add("Retards détectés",
                    (retards - urgents) + " location(s) dépassent 7 jours sans retour.",
                    NotificationService.Type.WARNING);
            if (!locs.isEmpty())
                NotificationService.add(locs.size() + " location(s) active(s)",
                    "Consultez la page Locations pour les détails.",
                    NotificationService.Type.INFO);
            else
                NotificationService.add("Tout est à jour",
                    "Aucune location en cours.",
                    NotificationService.Type.INFO);
        } catch (Exception e) {
            NotificationService.add("Erreur système", e.getMessage(), NotificationService.Type.WARNING);
        }
    }

    // ── Déconnexion ──────────────────────────────────────────────────
    @FXML
    private void handleLogout() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
            "Voulez-vous vraiment vous déconnecter ?",
            ButtonType.YES, ButtonType.CANCEL);
        confirm.setTitle("Déconnexion");
        confirm.setHeaderText(null);
        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.YES) {
                try { MainApp.openLoginWindow(); }
                catch (Exception e) { e.printStackTrace(); }
            }
        });
    }
}
