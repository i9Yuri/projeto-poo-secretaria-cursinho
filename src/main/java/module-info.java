module org.example.secretariacursinho {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.apache.poi.poi;
    requires org.apache.poi.ooxml;

    requires java.sql;

    requires com.google.gson;


    opens org.example.secretariacursinho to javafx.fxml;
    exports org.example.secretariacursinho;

    opens controller to javafx.fxml;
    opens model to javafx.base, com.google.gson;
}