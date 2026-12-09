module com.example.bellapizza {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires static lombok;


    opens com.example.bellapizza to javafx.fxml;
    opens com.example.bellapizza.cliente to javafx.fxml;
    exports com.example.bellapizza;
}