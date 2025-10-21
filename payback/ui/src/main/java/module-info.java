module payback.ui {
  requires transitive payback.core;
  requires payback.persistence;
  requires javafx.controls;
  requires javafx.fxml;
  requires javafx.graphics;
  requires java.net.http;
  requires com.fasterxml.jackson.databind;

  opens ui to javafx.graphics, javafx.fxml;
  opens ui.services to javafx.graphics, javafx.fxml;
  opens ui.services.api to com.fasterxml.jackson.databind;
  
  exports ui;
  exports ui.services;
}
