package ui;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

import core.Expense;
import core.Pool;
import core.User;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import persistence.FileHandler;
import ui.services.NavigationService;

/**
 * Displays a list of completed (inactive) pools with expandable cards
 * for participants and expenses, plus a total section.
 */
public class PoolHistoryController {

    @FXML private VBox historyContainer;
    @FXML private ScrollPane historyScrollPane;
    @FXML private Button backButton;

    private NavigationService navigationService;

    public void setNavigationService(NavigationService navigationService) {
         this.navigationService = Objects.requireNonNull(navigationService, 
            "NavigationService cannot be null");
    }

    /** Loads pools and renders the inactive ones as history cards. */
    public void loadAndDisplayHistory() {
        try {
            List<Pool> allPools = FileHandler.loadPools();
            List<Pool> inactive = allPools.stream().filter(p -> !p.isActive()).toList();
            render(inactive);
        } catch (IOException e) {
            historyContainer.getChildren().setAll(new Label("Failed to load pool history"));
            System.err.println("Error loading pools: " + e.getMessage());
        }
    }

    private void render(List<Pool> pools) {
        historyContainer.getChildren().clear();

        if (pools.isEmpty()) {
            Label empty = new Label("No completed pools Found");
            empty.setStyle("-fx-font-size: 16px; -fx-text-fill: grey;");
            historyContainer.getChildren().add(empty);
            return;
        }

        for (Pool pool : pools) {
            historyContainer.getChildren().add(createHistoryCard(pool));
        }
    }

    private VBox createHistoryCard(Pool pool) {
    VBox card = new VBox(10);
    card.setPadding(new Insets(15));
    card.setStyle("-fx-background-color: #f0f0f0; -fx-border-color: #cccccc; -fx-border-width: 1; -fx-border-radius: 10; -fx-background-radius: 10;");
    card.setPrefWidth(300);
    card.setMaxWidth(300);

    // Header
    VBox header = new VBox(4);
    header.setStyle("-fx-padding: 0 0 8 0; -fx-border-color: #e0e0e0; -fx-border-width: 0 0 1 0;");
        Label title = new Label(pool.getName());
    title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        header.getChildren().add(title);

        // Participants section (expandable)
        Label participantsHeader = new Label("▶ Participants (" + pool.getUsers().size() + ")");
        participantsHeader.getStyleClass().add("expandable-header");
        VBox participantsContent = new VBox(4);
    participantsContent.setPadding(new Insets(0, 0, 0, 0));
        participantsContent.setVisible(false);
        participantsContent.setManaged(false);
        for (User u : pool.getUsers()) {
            Label l = new Label(u.getName());
            l.setStyle("-fx-font-size: 12px; -fx-text-fill: #666666;");
            participantsContent.getChildren().add(l);
        }
        participantsHeader.setOnMouseClicked(e -> toggle(participantsHeader, participantsContent));
        VBox participantsSection = new VBox(6);
        participantsSection.getChildren().addAll(participantsHeader, participantsContent);

        // Expenses section (expandable)
        Label expensesHeader = new Label("▶ Expenses (" + pool.getExpenses().size() + ")");
        expensesHeader.getStyleClass().add("expandable-header");
        VBox expensesContent = new VBox(8);
        expensesContent.setPadding(new Insets(0, 0, 0, 0));
        expensesContent.setVisible(false);
        expensesContent.setManaged(false);
        for (Expense ex : pool.getExpenses()) {
            HBox item = new HBox(6);
            Label exLabel = new Label(String.format("• %s: $%.2f (paid by %s)", ex.getName(), ex.getAmount(), ex.getPaidBy().getName()));
            exLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #888888;");
            item.getChildren().add(exLabel);
            expensesContent.getChildren().add(item);
        }
        expensesHeader.setOnMouseClicked(e -> toggle(expensesHeader, expensesContent));
        VBox expensesSection = new VBox(6);
        expensesSection.getChildren().addAll(expensesHeader, expensesContent);

        // Total section
        double total = pool.getExpenses().stream().mapToDouble(Expense::getAmount).sum();
    VBox totalBox = new VBox(6);
    totalBox.setStyle("-fx-padding: 10 0 0 0; -fx-border-color: #e0e0e0; -fx-border-width: 1 0 0 0;");
    Label totalTitle = new Label("Expenses Summary");
    totalTitle.setStyle("-fx-font-size: 12px; -fx-text-fill: #666666;");
    Label totalValue = new Label(String.format("%d items, Total: $%.2f", pool.getExpenses().size(), total));
    totalValue.setStyle("-fx-font-size: 12px; -fx-text-fill: #666666;");
        totalBox.getChildren().addAll(totalTitle, totalValue);

        card.getChildren().addAll(header, participantsSection, expensesSection, totalBox);
    // Hover effect similar to Active Pools
    card.setOnMouseEntered(e -> card.setStyle(card.getStyle() + "; -fx-background-color: #e8e8e8;"));
    card.setOnMouseExited(e -> card.setStyle(card.getStyle().replace("; -fx-background-color: #e8e8e8;", "")));

    return card;
    }

    private void toggle(Label header, VBox content) {
        boolean show = !content.isVisible();
        content.setVisible(show);
        content.setManaged(show);
        String t = header.getText();
        if (show) {
            header.setText(t.replaceFirst("▶", "▼"));
        } else {
            header.setText(t.replaceFirst("▼", "▶"));
        }
    }

    @FXML
    private void handleBackButton() {
        navigationService.navigateTo(NavigationService.MAIN_VIEW);
    }
}
