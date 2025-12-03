module org.clinica {
    requires javafx.controls;
    requires javafx.fxml;
    requires static lombok;
    requires jakarta.persistence;
    requires jdk.compiler;
    requires org.hibernate.orm.core;

    opens org.clinica to javafx.fxml;
    exports org.clinica;
}