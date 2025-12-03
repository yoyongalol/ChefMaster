module com.example.chefmasterdb {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires jakarta.xml.bind;
    requires org.slf4j;
    requires java.desktop;


    opens com.example.chefmasterdb.controller to javafx.fxml;
    opens com.example.chefmasterdb.database to jakarta.xml.bind;
    opens com.example.chefmasterdb.model to jakarta.xml.bind;
    opens com.example.chefmasterdb to javafx.fxml;

    exports com.example.chefmasterdb;
    exports com.example.chefmasterdb.controller;
    exports com.example.chefmasterdb.model;
    exports com.example.chefmasterdb.dao;
    exports com.example.chefmasterdb.database;
}
