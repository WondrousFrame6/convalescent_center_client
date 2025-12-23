module com.wondrousframe6.convalescent_center_client {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;
    requires javafx.swing;
    requires javafx.media;

    requires org.controlsfx.controls;
    requires com.fasterxml.jackson.annotation;
    requires tools.jackson.core;
    requires tools.jackson.databind;
    requires java.net.http;
    requires com.fasterxml.jackson.databind;
    requires com.fasterxml.jackson.datatype.jsr310;
    requires jjwt.api;
    //requires tools.jackson.datatype.javatime;


    opens com.wondrousframe6.convalescent_center_client.view;
    opens com.wondrousframe6.convalescent_center_client.controller;
    opens com.wondrousframe6.convalescent_center_client.dto;
    exports com.wondrousframe6.convalescent_center_client.view;
    exports com.wondrousframe6.convalescent_center_client.controller;

}