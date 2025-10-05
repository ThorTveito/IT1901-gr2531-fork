module payback.ui {
  requires transitive payback.core;
  requires payback.persistence;
  requires javafx.controls;
  requires javafx.fxml;
  requires javafx.graphics;

  opens ui to javafx.graphics, javafx.fxml;
  opens ui.services to javafx.graphics, javafx.fxml;
  exports ui;
  exports ui.services;
}
