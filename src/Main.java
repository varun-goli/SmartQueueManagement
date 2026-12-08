
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.util.Callback;

import java.io.IOException;
import java.time.LocalDate;
import java.util.Locale;

public class Main extends Application {

    private QueueManager manager;
    private ObservableList<Token> masterData;
    private FilteredList<Token> filteredData;

    private TableView<Token> table;
    private TextField searchField;
    private TextField nameField;
    private ComboBox<String> serviceBox;

    private Label totalLabel;
    private Label waitingLabel;
    private Label completedLabel;
    private Label nowServingLabel;
    private Label statusLabel;

    private Token activeToken;

    private static final String NAVY = "#14213D";
    private static final String BLUE = "#2563EB";
    private static final String BG = "#F4F7FB";
    private static final String TEXT = "#1E293B";
    private static final String MUTED = "#64748B";

    @Override
    public void start(Stage stage) {

        try {
            manager = new QueueManager();
        } catch (IOException e) {
            showAlert("Startup Error",
                "Unable to load records:\n" + e.getMessage());
            return;
        }

        masterData = FXCollections.observableArrayList(
            manager.getTokens()
        );
        filteredData = new FilteredList<>(masterData, p -> true);

        // Main layout
        BorderPane mainLayout = new BorderPane();
        mainLayout.setStyle("-fx-background-color: " + BG + ";");

        VBox sidebar = createSidebar();
        VBox dashboard = createDashboard();

        mainLayout.setLeft(sidebar);
        mainLayout.setCenter(dashboard);

        Scene scene = new Scene(mainLayout, 1250, 820);

        stage.setTitle("Smart Queue Management | College Office");
        stage.setMinWidth(950);
        stage.setMinHeight(680);
        stage.setScene(scene);

        refreshDashboard();
        stage.show();
    }

    // SIDEBAR

    private VBox createSidebar() {

        Label logo = new Label("SQ");
        logo.setFont(Font.font("Arial", 24));
        logo.setStyle(
            "-fx-background-color: " + BLUE + ";" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 12;" +
            "-fx-padding: 12 15;"
        );

        Label brand = new Label("SmartQueue");
        brand.setFont(Font.font("Arial", 20));
        brand.setStyle(
            "-fx-text-fill: white; -fx-font-weight: bold;"
        );

        Label subtitle = new Label("MANAGEMENT SYSTEM");
        subtitle.setStyle(
            "-fx-text-fill: #94A3B8; -fx-font-size: 9px;"
        );

        VBox brandText = new VBox(3, brand, subtitle);
        HBox brandBox = new HBox(12, logo, brandText);
        brandBox.setAlignment(Pos.CENTER_LEFT);
        brandBox.setPadding(new Insets(25, 18, 35, 18));

        Label menuTitle = new Label("WORKSPACE");
        menuTitle.setStyle(
            "-fx-text-fill: #94A3B8;" +
            "-fx-font-size: 10px;" +
            "-fx-font-weight: bold;"
        );

        Button dashboardBtn = navButton("▦   Dashboard", true);
        Button queueBtn = navButton("☷   Queue Management", false);
        Button customerBtn = navButton("＋   Register Customer", false);

        Label infoTitle = new Label("SYSTEM");
        infoTitle.setStyle(
            "-fx-text-fill: #94A3B8;" +
            "-fx-font-size: 10px;" +
            "-fx-font-weight: bold;"
        );

        Button recordsBtn = navButton("▤   Token Records", false);
        Button aboutBtn = navButton("ⓘ   About Project", false);

        dashboardBtn.setOnAction(e -> table.scrollTo(0));

        queueBtn.setOnAction(e -> table.requestFocus());

        customerBtn.setOnAction(e -> {
            nameField.requestFocus();
        });

        recordsBtn.setOnAction(e -> {
            searchField.clear();
            table.requestFocus();
        });

        aboutBtn.setOnAction(e -> showAlert(
            "About SmartQueue",
            "Smart Queue & Token Management System\n\n" +
            "Developed using Java and JavaFX.\n" +
            "Data storage: Java File Handling (CSV).\n" +
            "Application: College Office Queue Management."
        ));

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Label footer = new Label(
            "COLLEGE OFFICE\nQueue Administration"
        );
        footer.setStyle(
            "-fx-text-fill: #94A3B8;" +
            "-fx-font-size: 11px;" +
            "-fx-line-spacing: 5px;"
        );

        VBox sidebar = new VBox(
            15,
            brandBox,
            menuTitle,
            dashboardBtn,
            queueBtn,
            customerBtn,
            infoTitle,
            recordsBtn,
            aboutBtn,
            spacer,
            footer
        );

        sidebar.setPadding(new Insets(0, 15, 25, 15));
        sidebar.setPrefWidth(245);
        sidebar.setStyle("-fx-background-color: " + NAVY + ";");

        return sidebar;
    }

    private Button navButton(String title, boolean selected) {

        Button button = new Button(title);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setPadding(new Insets(13, 12, 13, 15));

        button.setStyle(
            "-fx-background-color: " +
            (selected ? "#263B61" : "transparent") + ";" +
            "-fx-text-fill: " +
            (selected ? "white" : "#CBD5E1") + ";" +
            "-fx-font-size: 12px;" +
            "-fx-background-radius: 8;" +
            "-fx-cursor: hand;"
        );

        button.setOnMouseEntered(e -> {
            if (!selected) {
                button.setStyle(
                    "-fx-background-color: #203451;" +
                    "-fx-text-fill: white;" +
                    "-fx-font-size: 12px;" +
                    "-fx-background-radius: 8;"
                );
            }
        });

        button.setOnMouseExited(e -> {
            if (!selected) {
                button.setStyle(
                    "-fx-background-color: transparent;" +
                    "-fx-text-fill: #CBD5E1;" +
                    "-fx-font-size: 12px;" +
                    "-fx-background-radius: 8;"
                );
            }
        });

        return button;
    }

    // DASHBOARD

    private VBox createDashboard() {

        Label pageTitle = new Label("Dashboard");
        pageTitle.setFont(Font.font("Arial", 25));
        pageTitle.setStyle(
            "-fx-text-fill: " + TEXT + ";" +
            "-fx-font-weight: bold;"
        );

        Label pageSubtitle = new Label(
            "Monitor customers, manage tokens and track service activity."
        );
        pageSubtitle.setStyle("-fx-text-fill: " + MUTED + ";");

        Label dateLabel = new Label(
            LocalDate.now().toString()
        );
        dateLabel.setStyle(
            "-fx-background-color: white;" +
            "-fx-text-fill: " + TEXT + ";" +
            "-fx-padding: 10 16;" +
            "-fx-background-radius: 8;" +
            "-fx-border-color: #E2E8F0;" +
            "-fx-border-radius: 8;"
        );

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        VBox titleBox = new VBox(7, pageTitle, pageSubtitle);
        HBox header = new HBox(
            titleBox, headerSpacer, dateLabel
        );
        header.setAlignment(Pos.CENTER_LEFT);

        // Statistics

        totalLabel = new Label("0");
        waitingLabel = new Label("0");
        completedLabel = new Label("0");

        HBox stats = new HBox(
            15,
            createStatCard(
                "TOTAL TOKENS TODAY", totalLabel, "#2563EB", "T"
            ),
            createStatCard(
                "WAITING CUSTOMERS", waitingLabel, "#D97706", "W"
            ),
            createStatCard(
                "COMPLETED SERVICES", completedLabel, "#16A34A", "C"
            )
        );

        // Now serving panel

        Label nowTitle = new Label("CURRENTLY SERVING");
        nowTitle.setStyle(
            "-fx-text-fill: #BFDBFE;" +
            "-fx-font-size: 11px;" +
            "-fx-font-weight: bold;"
        );

        nowServingLabel = new Label("No Active Token");
        nowServingLabel.setFont(Font.font("Arial", 27));
        nowServingLabel.setStyle(
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;"
        );

        Label nowSubtitle = new Label(
            "The current customer being attended"
        );
        nowSubtitle.setStyle("-fx-text-fill: #CBD5E1;");

        VBox servingInfo = new VBox(
            10, nowTitle, nowServingLabel, nowSubtitle
        );

        Button nextButton = primaryButton("Call Next Customer");
        nextButton.setOnAction(e -> callNext());

        VBox servingPanel = new VBox(
            12, servingInfo, nextButton
        );
        servingPanel.setAlignment(Pos.CENTER_LEFT);
        servingPanel.setPadding(new Insets(25));
        servingPanel.setStyle(
            "-fx-background-color: " + NAVY + ";" +
            "-fx-background-radius: 14;"
        );

        // Registration

        Label registerTitle = sectionTitle("Register New Customer");

        nameField = new TextField();
        nameField.setPromptText("Enter customer full name");
        nameField.setPrefHeight(42);

        serviceBox = new ComboBox<>(
            FXCollections.observableArrayList(
                "Certificates",
                "Fee Payment",
                "Examination Section",
                "Scholarship",
                "General Enquiry"
            )
        );

        serviceBox.setValue("Certificates");
        serviceBox.setPrefHeight(42);
        serviceBox.setMaxWidth(Double.MAX_VALUE);

        Button generateButton = primaryButton("Generate Token");
        generateButton.setOnAction(e -> generateToken());

        GridPane formGrid = new GridPane();
        formGrid.setHgap(15);
        formGrid.setVgap(9);

        Label nameTitle = fieldTitle("CUSTOMER NAME");
        Label serviceTitle = fieldTitle("SERVICE CATEGORY");

        formGrid.add(nameTitle, 0, 0);
        formGrid.add(serviceTitle, 1, 0);
        formGrid.add(nameField, 0, 1);
        formGrid.add(serviceBox, 1, 1);
        formGrid.add(generateButton, 2, 1);

        ColumnConstraints c1 = new ColumnConstraints();
        c1.setPercentWidth(38);

        ColumnConstraints c2 = new ColumnConstraints();
        c2.setPercentWidth(35);

        ColumnConstraints c3 = new ColumnConstraints();
        c3.setPercentWidth(27);

        formGrid.getColumnConstraints().addAll(c1, c2, c3);

        VBox registrationCard = whiteCard(
            registerTitle, formGrid
        );

        // Queue table

        Label queueTitle = sectionTitle("Queue Management");

        searchField = new TextField();
        searchField.setPromptText(
            "Search token, customer or service..."
        );
        searchField.setPrefWidth(300);
        searchField.setPrefHeight(38);

        searchField.textProperty().addListener(
            (obs, oldValue, newValue) -> filterTable(newValue)
        );

        HBox queueHeader = new HBox(
            queueTitle, new Region(), searchField
        );
        HBox.setHgrow(queueHeader.getChildren().get(1),
            Priority.ALWAYS);
        queueHeader.setAlignment(Pos.CENTER_LEFT);

        table = new TableView<>();
        table.setItems(filteredData);
        table.setPlaceholder(
            new Label("No token records available.")
        );
        table.setColumnResizePolicy(
            TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );
        table.setPrefHeight(290);

        TableColumn<Token, String> tokenCol =
            new TableColumn<>("TOKEN NUMBER");
        tokenCol.setCellValueFactory(
            new PropertyValueFactory<>("tokenNumber")
        );

        TableColumn<Token, String> nameCol =
            new TableColumn<>("CUSTOMER");
        nameCol.setCellValueFactory(
            new PropertyValueFactory<>("customerName")
        );

        TableColumn<Token, String> serviceCol =
            new TableColumn<>("SERVICE");
        serviceCol.setCellValueFactory(
            new PropertyValueFactory<>("service")
        );

        TableColumn<Token, String> timeCol =
            new TableColumn<>("TIME");
        timeCol.setCellValueFactory(
            new PropertyValueFactory<>("formattedTime")
        );

        TableColumn<Token, String> statusCol =
            new TableColumn<>("STATUS");
        statusCol.setCellValueFactory(
            new PropertyValueFactory<>("status")
        );

        statusCol.setCellFactory(
            new Callback<TableColumn<Token, String>,
                TableCell<Token, String>>() {

                @Override
                public TableCell<Token, String> call(
                    TableColumn<Token, String> column) {

                    return new TableCell<>() {

                        @Override
                        protected void updateItem(
                            String status, boolean empty) {

                            super.updateItem(status, empty);

                            if (empty || status == null) {
                                setGraphic(null);
                            } else {
                                Label badge = new Label(status);
                                badge.setPadding(
                                    new Insets(5, 10, 5, 10)
                                );
                                badge.setStyle(statusStyle(status));
                                setGraphic(badge);
                            }
                        }
                    };
                }
            }
        );

        table.getColumns().addAll(
            tokenCol, nameCol, serviceCol, timeCol, statusCol
        );

        Button completeButton = actionButton(
            "Complete Service", "#16A34A"
        );
        Button skipButton = actionButton(
            "Skip Token", "#D97706"
        );
        Button cancelButton = actionButton(
            "Cancel Waiting", "#DC2626"
        );

        completeButton.setOnAction(e -> completeCurrent());
        skipButton.setOnAction(e -> skipCurrent());
        cancelButton.setOnAction(e -> cancelSelected());

        HBox actions = new HBox(
            10, completeButton, skipButton, cancelButton
        );
        actions.setAlignment(Pos.CENTER_LEFT);

        statusLabel = new Label(
            "System ready. All records are stored locally."
        );
        statusLabel.setStyle(
            "-fx-text-fill: " + MUTED + ";" +
            "-fx-font-size: 11px;"
        );

        VBox tableCard = whiteCard(
            queueHeader, table, actions, statusLabel
        );

        VBox content = new VBox(
            22,
            header,
            stats,
            servingPanel,
            registrationCard,
            tableCard
        );

        content.setPadding(new Insets(28));
        content.setStyle("-fx-background-color: " + BG + ";");

        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setStyle(
            "-fx-background: " + BG + ";" +
            "-fx-background-color: " + BG + ";"
        );

        VBox.setVgrow(scroll, Priority.ALWAYS);

        return new VBox(scroll);
    }

    // COMPONENTS

    private VBox createStatCard(
        String title, Label value, String color, String symbol) {

        Label icon = new Label(symbol);
        icon.setStyle(
            "-fx-background-color: " + color + "18;" +
            "-fx-text-fill: " + color + ";" +
            "-fx-font-size: 17px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 10 13;" +
            "-fx-background-radius: 9;"
        );

        Label heading = new Label(title);
        heading.setStyle(
            "-fx-text-fill: " + MUTED + ";" +
            "-fx-font-size: 10px;" +
            "-fx-font-weight: bold;"
        );

        value.setFont(Font.font("Arial", 27));
        value.setStyle(
            "-fx-text-fill: " + TEXT + ";" +
            "-fx-font-weight: bold;"
        );

        VBox details = new VBox(8, heading, value);
        VBox card = new VBox(15, icon, details);

        card.setPadding(new Insets(20));
        card.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 12;" +
            "-fx-border-color: #E8EDF5;" +
            "-fx-border-radius: 12;"
        );

        HBox.setHgrow(card, Priority.ALWAYS);
        card.setMaxWidth(Double.MAX_VALUE);

        return card;
    }

    private VBox whiteCard(javafx.scene.Node... nodes) {
        VBox card = new VBox(16, nodes);
        card.setPadding(new Insets(22));
        card.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 13;" +
            "-fx-border-color: #E8EDF5;" +
            "-fx-border-radius: 13;"
        );
        return card;
    }

    private Label sectionTitle(String title) {
        Label label = new Label(title);
        label.setFont(Font.font("Arial", 16));
        label.setStyle(
            "-fx-text-fill: " + TEXT + ";" +
            "-fx-font-weight: bold;"
        );
        return label;
    }

    private Label fieldTitle(String title) {
        Label label = new Label(title);
        label.setStyle(
            "-fx-text-fill: " + MUTED + ";" +
            "-fx-font-size: 10px;" +
            "-fx-font-weight: bold;"
        );
        return label;
    }

    private Button primaryButton(String title) {
        Button button = actionButton(title, BLUE);
        button.setPrefHeight(42);
        return button;
    }

    private Button actionButton(String title, String color) {
        Button button = new Button(title);
        button.setStyle(
            "-fx-background-color: " + color + ";" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-font-size: 11px;" +
            "-fx-background-radius: 7;" +
            "-fx-padding: 11 16;" +
            "-fx-cursor: hand;"
        );
        return button;
    }

    private String statusStyle(String status) {
        String color;
        String background;

        switch (status) {
            case "WAITING":
                color = "#B45309";
                background = "#FEF3C7";
                break;
            case "CALLED":
                color = "#1D4ED8";
                background = "#DBEAFE";
                break;
            case "COMPLETED":
                color = "#15803D";
                background = "#DCFCE7";
                break;
            case "SKIPPED":
                color = "#6D28D9";
                background = "#EDE9FE";
                break;
            default:
                color = "#B91C1C";
                background = "#FEE2E2";
        }

        return "-fx-text-fill: " + color + ";" +
            "-fx-background-color: " + background + ";" +
            "-fx-background-radius: 15;" +
            "-fx-font-size: 10px;" +
            "-fx-font-weight: bold;";
    }

    // OPERATIONS

    private void generateToken() {
        String name = nameField.getText().trim();
        String service = serviceBox.getValue();

        if (name.isEmpty()) {
            showAlert("Missing Information",
                "Please enter the customer name.");
            return;
        }

        if (name.length() > 60) {
            showAlert("Invalid Name",
                "Customer name must not exceed 60 characters.");
            return;
        }

        if (!name.matches("[\\p{L}\\p{M} .'-]+")) {
            showAlert("Invalid Name",
                "Please enter a valid customer name.");
            return;
        }

        try {
            Token token = manager.addToken(name, service);

            nameField.clear();
            refreshDashboard();

            statusLabel.setText(
                "Token generated successfully: " +
                token.getTokenNumber()
            );

            showAlert("Token Generated Successfully",
                "Customer: " + name +
                "\nToken: " + token.getTokenNumber() +
                "\nService: " + service);

        } catch (IOException e) {
            showAlert("Storage Error", e.getMessage());
        }
    }

    private void callNext() {

        if (activeToken != null &&
            activeToken.getStatus().equals("CALLED")) {

            showAlert("Current Token Active",
                "Complete or skip the current token first.");
            return;
        }

        try {
            activeToken = manager.callNext();

            if (activeToken == null) {
                nowServingLabel.setText("Queue Empty");
                statusLabel.setText("No waiting customers.");
                showAlert("Queue Empty",
                    "There are no waiting customers.");
            } else {
                nowServingLabel.setText(
                    activeToken.getTokenNumber()
                );

                statusLabel.setText(
                    "Now serving: " + activeToken.getCustomerName()
                );
            }

            refreshDashboard();

        } catch (IOException e) {
            showAlert("Error", e.getMessage());
        }
    }

    private void completeCurrent() {
        if (!isActive()) return;

        try {
            manager.completeToken(activeToken);

            statusLabel.setText(
                activeToken.getTokenNumber() +
                " service completed."
            );

            activeToken = null;
            nowServingLabel.setText("No Active Token");

            refreshDashboard();

        } catch (IOException e) {
            showAlert("Error", e.getMessage());
        }
    }

    private void skipCurrent() {
        if (!isActive()) return;

        try {
            manager.skipToken(activeToken);

            statusLabel.setText(
                "Current token skipped."
            );

            activeToken = null;
            nowServingLabel.setText("No Active Token");

            refreshDashboard();

        } catch (IOException e) {
            showAlert("Error", e.getMessage());
        }
    }

    private void cancelSelected() {
        Token selected = table.getSelectionModel()
            .getSelectedItem();

        if (selected == null) {
            showAlert("Select a Token",
                "Select a waiting customer from the table.");
            return;
        }

        if (!selected.getStatus().equals("WAITING")) {
            showAlert("Cannot Cancel",
                "Only waiting tokens can be cancelled.");
            return;
        }

        try {
            manager.cancelToken(selected);
            refreshDashboard();

            statusLabel.setText(
                selected.getTokenNumber() + " cancelled."
            );

        } catch (IOException e) {
            showAlert("Error", e.getMessage());
        }
    }

    private boolean isActive() {
        if (activeToken == null ||
            !activeToken.getStatus().equals("CALLED")) {

            showAlert("No Active Token",
                "Call the next customer first.");
            return false;
        }

        return true;
    }

    private void filterTable(String query) {
        String search = query.toLowerCase(Locale.ROOT).trim();

        filteredData.setPredicate(token ->
            token.getTokenNumber().toLowerCase(Locale.ROOT)
                .contains(search) ||
            token.getCustomerName().toLowerCase(Locale.ROOT)
                .contains(search) ||
            token.getService().toLowerCase(Locale.ROOT)
                .contains(search) ||
            token.getStatus().toLowerCase(Locale.ROOT)
                .contains(search)
        );
    }

    private void refreshDashboard() {
        masterData.setAll(manager.getTokens());

        if (table != null) {
            table.refresh();
        }

        totalLabel.setText(
            String.valueOf(manager.getTodayCount())
        );

        waitingLabel.setText(
            String.valueOf(manager.countStatus("WAITING"))
        );

        completedLabel.setText(
            String.valueOf(manager.countStatus("COMPLETED"))
        );
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @Override
    public void stop() {
        if (manager != null) {
            try {
                manager.save();
            } catch (IOException e) {
                System.err.println(
                    "Unable to save records: " + e.getMessage()
                );
            }
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
