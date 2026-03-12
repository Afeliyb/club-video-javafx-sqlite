module com.clubvideo {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires itextpdf;
    opens com.clubvideo to javafx.fxml;
    opens com.clubvideo.controller to javafx.fxml;
    opens com.clubvideo.model to javafx.base;
    exports com.clubvideo;
}
