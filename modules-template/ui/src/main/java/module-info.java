module payback.ui {
  requires transitive payback.core;
  requires javafx.controls;
  requires javafx.fxml;
  requires javafx.graphics;

  opens ui to javafx.graphics, javafx.fxml;
  exports ui;
}
