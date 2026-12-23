module com.example.bellapizza {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires static lombok;
    requires mysql.connector.j;


    opens com.example.bellapizza to javafx.fxml;
    opens com.example.bellapizza.propietario to javafx.fxml;
    opens com.example.bellapizza.cliente to javafx.fxml;
    opens com.example.bellapizza.entities to javafx.base;
    exports com.example.bellapizza;


}