import java.util.function.Predicate;
import java.time.LocalDate;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.io.IOException;
import java.util.Locale;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class StudentFX extends Application {

    private final StudentManager manager = new StudentManager();
    private final ScheduleManager scheduleManager = new ScheduleManager();
    private final ObservableList<Student> records =
            FXCollections.observableArrayList();
    private final ObservableList<ScheduleEntry> scheduleRecords =
            FXCollections.observableArrayList();
    private final TextField idField = new TextField();
    private final TextField nameField = new TextField();
    private final TextField courseField = new TextField();
    private final TextField yearField = new TextField();
    private final TextField birthdayField = new TextField();
    private final TextField searchField = new TextField();
    private final Label statusLabel = new Label("Ready");
    private TableView<Student> table;
    private TableView<ScheduleEntry> scheduleTable;
    private TextField professorField;
    private TextField classNameField;
    private TextField startTimeField;
    private TextField endTimeField;
    private TextField roomField;
    private ComboBox<DayOfWeek> dayField;
    private AuthService authService;
    private AuthService.Account currentAccount;
    private Stage stage;

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        stage.setTitle("Student Record System");
        stage.setMinWidth(780);
        stage.setMinHeight(520);
        stage.setOnCloseRequest(event -> manager.saveToFile());
        try {
            authService = new AuthService();
            manager.loadFromFile();
            scheduleManager.load();
            records.setAll(manager.getStudents());
            showLoginScreen();
        } catch (IOException exception) {
            showAlert(Alert.AlertType.ERROR,
                    "Could not load account or schedule data: "
                            + exception.getMessage());
        }
        stage.show();
    }

    private void showLoginScreen() {
        Label title = new Label("Sign in to your account");
        title.getStyleClass().add("section-title");
        title.setStyle("-fx-font-size: 22px;");

        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");

        Button loginButton = styledButton("Log in", "button-primary");
        Button registerButton = styledButton("Create profile", "button-success");
        Button forgotButton = styledButton("Forgot password?", "button-secondary");
        loginButton.setMaxWidth(Double.MAX_VALUE);
        loginButton.setOnAction(event -> {
            String username = usernameField.getText().trim();
            AuthService.Account account = authService.getAccount(username);
            if (account == null) {
                showAlert(Alert.AlertType.WARNING,
                        "Username not found. Use your username, not your full name.");
            } else if (!authService.authenticate(username, passwordField.getText())) {
                showAlert(Alert.AlertType.WARNING,
                        "That username exists, but the password is incorrect.");
            } else {
                currentAccount = account;
                passwordField.clear();
                showDashboard();
            }
        });
        passwordField.setOnAction(event -> loginButton.fire());
        registerButton.setOnAction(event -> showRegistrationDialog());
        forgotButton.setOnAction(event -> showPasswordRecovery());

        VBox card = new VBox(12, title, usernameField, passwordField,
                loginButton, registerButton, forgotButton);
        card.setPadding(new Insets(26));
        card.setMaxWidth(360);
        card.getStyleClass().add("panel");
        BorderPane root = new BorderPane(card);
        root.setCenter(card);
        root.getStyleClass().add("app-root");
        root.setPadding(new Insets(24));
        setScene(root, 500, 430);
    }

    private void showDashboard() {
        BorderPane root = new BorderPane();
        TabPane tabs = new TabPane();
        Tab studentsTab = new Tab("Student records", createCenter());
        Tab scheduleTab = new Tab("Weekly schedule", createScheduleView());
        Tab profileTab = new Tab("My profile", createProfileView());
        studentsTab.setClosable(false);
        scheduleTab.setClosable(false);
        profileTab.setClosable(false);
        tabs.getTabs().addAll(studentsTab, scheduleTab, profileTab);

        root.setTop(createHeader());
        root.setCenter(tabs);
        root.setBottom(createStatusBar());
        root.getStyleClass().add("app-root");
        setScene(root, 1050, 680);
    }

    private void setScene(BorderPane root, double width, double height) {
        Scene scene = new Scene(root, width, height);
        scene.getStylesheets().add(
                getClass().getResource("/styles.css").toExternalForm());
        stage.setScene(scene);
        stage.show();
    }

    private void showRegistrationDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Create profile");
        dialog.setHeaderText("Create your account and password recovery details");
        ButtonType createButton = new ButtonType(
                "Create account", javafx.scene.control.ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(
                createButton, ButtonType.CANCEL);

        TextField username = new TextField();
        TextField fullName = new TextField();
        PasswordField password = new PasswordField();
        ComboBox<String> question = new ComboBox<>(
                FXCollections.observableArrayList(
                        AuthService.getRecoveryQuestions()));
        question.getSelectionModel().selectFirst();
        TextField answer = new TextField();
        username.setPromptText("Username");
        fullName.setPromptText("Full name");
        password.setPromptText("8+ characters, 1 uppercase, letters/numbers only");
        answer.setPromptText("Recovery answer");

        GridPane fields = new GridPane();
        fields.setHgap(10);
        fields.setVgap(10);
        fields.add(new Label("Username:"), 0, 0);
        fields.add(username, 1, 0);
        fields.add(new Label("Full name:"), 0, 1);
        fields.add(fullName, 1, 1);
        fields.add(new Label("Password:"), 0, 2);
        fields.add(password, 1, 2);
        fields.add(new Label("Recovery question:"), 0, 3);
        fields.add(question, 1, 3);
        fields.add(new Label("Answer:"), 0, 4);
        fields.add(answer, 1, 4);
        dialog.getDialogPane().setContent(fields);

        Button createAccountButton =
                (Button) dialog.getDialogPane().lookupButton(createButton);
        createAccountButton.addEventFilter(
                javafx.event.ActionEvent.ACTION, event -> {
                    try {
                        authService.register(username.getText(), fullName.getText(),
                                password.getText(), question.getValue(),
                                answer.getText());
                    } catch (IllegalArgumentException | IOException exception) {
                        event.consume();
                        showAlert(Alert.AlertType.WARNING, exception.getMessage());
                    }
                });

        dialog.showAndWait().ifPresent(result -> {
            if (result == createButton) {
                password.clear();
                showAlert(Alert.AlertType.INFORMATION,
                        "Profile created. You can now log in.");
            }
        });
    }

    private void showPasswordRecovery() {
        TextInputDialog usernameDialog = new TextInputDialog();
        usernameDialog.setTitle("Recover password");
        usernameDialog.setHeaderText("Enter your account username");
        usernameDialog.setContentText("Username:");
        usernameDialog.showAndWait().ifPresent(username -> {
            AuthService.Account account = authService.getAccount(username);
            if (account == null) {
                showAlert(Alert.AlertType.WARNING, "Account not found.");
                return;
            }
            showRecoveryAnswerDialog(username, account.getRecoveryQuestion());
        });
    }

    private void showRecoveryAnswerDialog(String username, String questionText) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Reset password");
        dialog.setHeaderText(questionText);
        ButtonType resetButton = new ButtonType(
                "Reset password",
                javafx.scene.control.ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(
                resetButton, ButtonType.CANCEL);

        TextField answer = new TextField();
        PasswordField newPassword = new PasswordField();
        PasswordField confirmPassword = new PasswordField();
        answer.setPromptText("Recovery answer");
        newPassword.setPromptText("8+ characters, 1 uppercase, letters/numbers only");
        confirmPassword.setPromptText("Confirm new password");
        VBox fields = new VBox(10, answer, newPassword, confirmPassword);
        fields.setPadding(new Insets(10));
        dialog.getDialogPane().setContent(fields);

        dialog.showAndWait().ifPresent(result -> {
            if (result != resetButton) {
                return;
            }
            if (!newPassword.getText().equals(confirmPassword.getText())) {
                showAlert(Alert.AlertType.WARNING, "Passwords do not match.");
                return;
            }
            try {
                if (authService.resetPassword(username, answer.getText(),
                        newPassword.getText())) {
                    showAlert(Alert.AlertType.INFORMATION,
                            "Password reset. You can now log in.");
                } else {
                    showAlert(Alert.AlertType.WARNING,
                            "The recovery answer is incorrect.");
                }
            } catch (IllegalArgumentException | IOException exception) {
                showAlert(Alert.AlertType.WARNING, exception.getMessage());
            } finally {
                newPassword.clear();
                confirmPassword.clear();
            }
        });
    }

    private VBox createProfileView() {
        Label profileTitle = new Label("Profile details");
        profileTitle.getStyleClass().add("section-title");
        Label name = new Label("Name: " + currentAccount.getFullName());
        Label username = new Label("Username: " + currentAccount.getUsername());

        PasswordField currentPassword = new PasswordField();
        PasswordField newPassword = new PasswordField();
        currentPassword.setPromptText("Current password");
        newPassword.setPromptText("8+ characters, 1 uppercase, letters/numbers only");
        Button changePassword = styledButton(
                "Change password", "button-primary");
        changePassword.setOnAction(event -> {
            try {
                if (authService.changePassword(currentAccount.getUsername(),
                        currentPassword.getText(), newPassword.getText())) {
                    showAlert(Alert.AlertType.INFORMATION,
                            "Password changed successfully.");
                    currentPassword.clear();
                    newPassword.clear();
                } else {
                    showAlert(Alert.AlertType.WARNING,
                            "The current password is incorrect.");
                }
            } catch (IllegalArgumentException | IOException exception) {
                showAlert(Alert.AlertType.WARNING, exception.getMessage());
            }
        });

        VBox profile = new VBox(14, profileTitle, name, username,
                new Label("Change password"), currentPassword,
                newPassword, changePassword);
        profile.setPadding(new Insets(24));
        profile.setMaxWidth(420);
        profile.getStyleClass().add("panel");
        BorderPane container = new BorderPane(profile);
        container.setCenter(profile);
        container.setPadding(new Insets(20));
        return new VBox(container);
    }

    private HBox createHeader() {
        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(14, 18, 14, 18));
        header.setSpacing(20);
        header.getStyleClass().add("app-header");

        Label title = new Label("Student Record Management");
        title.getStyleClass().add("app-title");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 22));
        title.setMaxWidth(Double.MAX_VALUE);

        searchField.setPromptText("Search ID, name, or course");
        searchField.setPrefWidth(240);
        searchField.getStyleClass().add("search-field");
        searchField.textProperty().addListener(
                (observable, oldValue, newValue) -> filterRecords(newValue));

        Button searchButton = styledButton("Search", "button-primary");
        searchButton.setOnAction(event -> filterRecords(searchField.getText()));

        HBox searchArea = new HBox(8, searchField, searchButton);
        searchArea.setAlignment(Pos.CENTER_RIGHT);

        Label accountLabel = new Label(currentAccount.getFullName());
        accountLabel.setTextFill(Color.WHITE);
        Button logoutButton = styledButton("Log out", "button-secondary");
        logoutButton.setOnAction(event -> {
            currentAccount = null;
            table = null;
            scheduleTable = null;
            showLoginScreen();
        });

        BorderPane.setMargin(header, new Insets(0));
        header.getChildren().addAll(title, searchArea, accountLabel, logoutButton);
        HBox.setHgrow(title, javafx.scene.layout.Priority.ALWAYS);
        return header;
    }

    private HBox createCenter() {
        VBox form = createForm();

        table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);

        TableColumn<Student, String> idColumn = new TableColumn<>("Student ID");
        idColumn.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleStringProperty(cell.getValue().getId()));

        TableColumn<Student, String> nameColumn = new TableColumn<>("Name");
        nameColumn.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleStringProperty(cell.getValue().getName()));

        TableColumn<Student, String> courseColumn = new TableColumn<>("Course");
        courseColumn.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleStringProperty(cell.getValue().getCourse()));

        TableColumn<Student, Number> yearColumn =
                new TableColumn<>("Year Level");
        yearColumn.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleIntegerProperty(
                        cell.getValue().getYearLevel()));

        TableColumn<Student, String> birthdayColumn =
                new TableColumn<>("Birthday");
        birthdayColumn.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleStringProperty(
                        cell.getValue().getBirthday().isEmpty()
                                ? "Not set"
                                : cell.getValue().getBirthday()));

        table.getColumns().addAll(
                idColumn, nameColumn, courseColumn, yearColumn, birthdayColumn);

        FilteredList<Student> filtered =
                new FilteredList<>(records, student -> true);
        SortedList<Student> sorted = new SortedList<>(filtered);
        sorted.comparatorProperty().bind(table.comparatorProperty());
        table.setItems(sorted);

        table.getSelectionModel().selectedItemProperty()
                .addListener((observable, oldStudent, selectedStudent) ->
                        loadSelectedStudent(selectedStudent));

        VBox tableBox = new VBox(table);
        tableBox.setPadding(new Insets(10));
        tableBox.getStyleClass().add("panel");
        VBox.setVgrow(table, javafx.scene.layout.Priority.ALWAYS);

        HBox center = new HBox(10, form, tableBox);
        center.setPadding(new Insets(10));
        HBox.setHgrow(tableBox, javafx.scene.layout.Priority.ALWAYS);
        return center;
    }

    private VBox createScheduleView() {
        professorField = new TextField();
        professorField.setText(currentAccount.getFullName());
        professorField.setEditable(false);
        classNameField = new TextField();
        startTimeField = new TextField();
        endTimeField = new TextField();
        roomField = new TextField();
        dayField = new ComboBox<>(
                FXCollections.observableArrayList(DayOfWeek.values()));
        dayField.getSelectionModel().select(DayOfWeek.MONDAY);

        GridPane fields = new GridPane();
        fields.setHgap(8);
        fields.setVgap(10);
        fields.setPadding(new Insets(12));
        fields.getStyleClass().add("form-panel");
        addScheduleField(fields, "Professor:", professorField, 0);
        addScheduleField(fields, "Class / subject:", classNameField, 1);
        addScheduleField(fields, "Day:", dayField, 2);
        addScheduleField(fields, "Start (HH:mm):", startTimeField, 3);
        addScheduleField(fields, "End (HH:mm):", endTimeField, 4);
        addScheduleField(fields, "Room:", roomField, 5);
        startTimeField.setPromptText("09:00");
        endTimeField.setPromptText("10:30");

        Button addButton = styledButton("Add class", "button-success");
        Button updateButton = styledButton("Update", "button-info");
        Button deleteButton = styledButton("Delete", "button-danger");
        Button clearButton = styledButton("Clear", "button-secondary");
        addButton.setOnAction(event -> addScheduleEntry());
        updateButton.setOnAction(event -> updateScheduleEntry());
        deleteButton.setOnAction(event -> deleteScheduleEntry());
        clearButton.setOnAction(event -> clearScheduleForm());
        GridPane actions = new GridPane();
        actions.setHgap(8);
        actions.setVgap(8);
        Button[] buttons = {addButton, updateButton, deleteButton, clearButton};
        for (int i = 0; i < buttons.length; i++) {
            buttons[i].setMaxWidth(Double.MAX_VALUE);
            actions.add(buttons[i], i % 2, i / 2);
            GridPane.setHgrow(buttons[i],
                    javafx.scene.layout.Priority.ALWAYS);
        }
        fields.add(actions, 0, 6, 2, 1);

        VBox form = new VBox(6, new Label("Class details"), fields);
        form.setPadding(new Insets(10));
        form.setPrefWidth(300);
        form.getStyleClass().add("panel");
        ((Label) form.getChildren().get(0)).getStyleClass().add("section-title");

        scheduleTable = new TableView<>();
        scheduleTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        scheduleTable.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
        TableColumn<ScheduleEntry, String> dayColumn =
                new TableColumn<>("Day");
        dayColumn.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleStringProperty(
                        cell.getValue().getDay().getDisplayName(
                                java.time.format.TextStyle.FULL, Locale.US)));
        TableColumn<ScheduleEntry, String> professorColumn =
                new TableColumn<>("Professor");
        professorColumn.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleStringProperty(
                        cell.getValue().getProfessor()));
        TableColumn<ScheduleEntry, String> classColumn =
                new TableColumn<>("Class / Subject");
        classColumn.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleStringProperty(
                        cell.getValue().getClassName()));
        TableColumn<ScheduleEntry, String> startColumn =
                new TableColumn<>("Start");
        startColumn.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleStringProperty(
                        cell.getValue().getStartTime().toString()));
        TableColumn<ScheduleEntry, String> endColumn =
                new TableColumn<>("End");
        endColumn.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleStringProperty(
                        cell.getValue().getEndTime().toString()));
        TableColumn<ScheduleEntry, String> roomColumn =
                new TableColumn<>("Room");
        roomColumn.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleStringProperty(
                        cell.getValue().getRoom()));
        scheduleTable.getColumns().addAll(dayColumn, professorColumn,
                classColumn, startColumn, endColumn, roomColumn);
        scheduleRecords.setAll(scheduleManager.getEntriesForProfessor(
                currentAccount.getFullName()));
        scheduleTable.setItems(scheduleRecords);
        scheduleTable.getSelectionModel().selectedItemProperty()
                .addListener((observable, oldEntry, selectedEntry) ->
                        loadSelectedSchedule(selectedEntry));

        Label scheduleOwner = new Label(
                "Showing classes for " + currentAccount.getFullName());
        VBox tableBox = new VBox(8, scheduleOwner, scheduleTable);
        tableBox.setPadding(new Insets(10));
        tableBox.getStyleClass().add("panel");
        VBox.setVgrow(scheduleTable, javafx.scene.layout.Priority.ALWAYS);
        HBox content = new HBox(10, form, tableBox);
        content.setPadding(new Insets(10));
        HBox.setHgrow(tableBox, javafx.scene.layout.Priority.ALWAYS);
        return new VBox(content);
    }

    private void addScheduleField(GridPane grid, String label,
                                  javafx.scene.Node input, int row) {
        grid.add(new Label(label), 0, row);
        grid.add(input, 1, row);
        GridPane.setHgrow(input, javafx.scene.layout.Priority.ALWAYS);
    }

    private void addScheduleEntry() {
        ScheduleEntry entry = readScheduleForm();
        if (entry == null) {
            return;
        }
        if (scheduleManager.hasConflict(entry, null)) {
            showAlert(Alert.AlertType.WARNING,
                    "That professor or room is already booked during this time.");
            return;
        }
        scheduleManager.add(entry);
        try {
            scheduleManager.save();
            refreshScheduleTable();
            clearScheduleForm();
            statusLabel.setText("Class added to weekly schedule");
        } catch (IOException exception) {
            scheduleManager.delete(entry);
            showAlert(Alert.AlertType.ERROR,
                    "Could not save schedule: " + exception.getMessage());
        }
    }

    private void updateScheduleEntry() {
        ScheduleEntry selected = scheduleTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING,
                    "Select a scheduled class to update.");
            return;
        }
        ScheduleEntry updated = readScheduleForm();
        if (updated == null) {
            return;
        }
        if (scheduleManager.hasConflict(updated, selected)) {
            showAlert(Alert.AlertType.WARNING,
                    "That professor or room is already booked during this time.");
            return;
        }
        scheduleManager.update(selected, updated);
        try {
            scheduleManager.save();
            refreshScheduleTable();
            statusLabel.setText("Weekly schedule updated");
        } catch (IOException exception) {
            scheduleManager.update(updated, selected);
            showAlert(Alert.AlertType.ERROR,
                    "Could not save schedule: " + exception.getMessage());
        }
    }

    private void deleteScheduleEntry() {
        ScheduleEntry selected = scheduleTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING,
                    "Select a scheduled class to delete.");
            return;
        }
        scheduleManager.delete(selected);
        try {
            scheduleManager.save();
            refreshScheduleTable();
            clearScheduleForm();
            statusLabel.setText("Class removed from weekly schedule");
        } catch (IOException exception) {
            scheduleManager.add(selected);
            showAlert(Alert.AlertType.ERROR,
                    "Could not save schedule: " + exception.getMessage());
        }
    }

    private ScheduleEntry readScheduleForm() {
        String professor = professorField.getText().trim();
        String className = classNameField.getText().trim();
        String room = roomField.getText().trim();
        if (professor.isEmpty() || className.isEmpty() || room.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Complete all class fields.");
            return null;
        }
        try {
            LocalTime start = LocalTime.parse(startTimeField.getText().trim());
            LocalTime end = LocalTime.parse(endTimeField.getText().trim());
            if (!end.isAfter(start)) {
                showAlert(Alert.AlertType.WARNING,
                        "The end time must be later than the start time.");
                return null;
            }
            return new ScheduleEntry(professor, className,
                    dayField.getValue(), start, end, room);
        } catch (DateTimeParseException exception) {
            showAlert(Alert.AlertType.WARNING,
                    "Enter start and end times in 24-hour HH:mm format.");
            return null;
        }
    }

    private void loadSelectedSchedule(ScheduleEntry entry) {
        if (entry == null) {
            return;
        }
        professorField.setText(entry.getProfessor());
        classNameField.setText(entry.getClassName());
        dayField.setValue(entry.getDay());
        startTimeField.setText(entry.getStartTime().toString());
        endTimeField.setText(entry.getEndTime().toString());
        roomField.setText(entry.getRoom());
    }

    private void clearScheduleForm() {
        professorField.setText(currentAccount.getFullName());
        classNameField.clear();
        dayField.setValue(DayOfWeek.MONDAY);
        startTimeField.clear();
        endTimeField.clear();
        roomField.clear();
        scheduleTable.getSelectionModel().clearSelection();
    }

    private void refreshScheduleTable() {
        scheduleRecords.setAll(scheduleManager.getEntriesForProfessor(
                currentAccount.getFullName()));
    }

    private VBox createForm() {
        GridPane grid = new GridPane();
        grid.setHgap(8);
        grid.setVgap(10);
        grid.setPadding(new Insets(12));
        grid.getStyleClass().add("form-panel");

        grid.add(new Label("Student ID:"), 0, 0);
        grid.add(idField, 1, 0);
        grid.add(new Label("Name:"), 0, 1);
        grid.add(nameField, 1, 1);
        grid.add(new Label("Course:"), 0, 2);
        grid.add(courseField, 1, 2);
        grid.add(new Label("Year Level:"), 0, 3);
        grid.add(yearField, 1, 3);
        grid.add(new Label("Birthday:"), 0, 4);
        grid.add(birthdayField, 1, 4);

        idField.setPrefWidth(170);
        nameField.setPrefWidth(170);
        courseField.setPrefWidth(170);
        yearField.setPrefWidth(170);
        birthdayField.setPrefWidth(170);
        birthdayField.setPromptText("MM-DD-YYYY");

        GridPane actions = new GridPane();
        actions.setHgap(8);
        actions.setVgap(8);
        actions.setPadding(new Insets(8, 0, 0, 0));

        Button addButton = styledButton("Add", "button-success");
        Button updateButton = styledButton("Update", "button-info");
        Button deleteButton = styledButton("Delete", "button-danger");
        Button saveButton = styledButton("Save", "button-primary");
        Button loadButton = styledButton("Load", "button-secondary");

        addButton.setOnAction(event -> addStudent());
        updateButton.setOnAction(event -> updateStudent());
        deleteButton.setOnAction(event -> deleteStudent());
        saveButton.setOnAction(event -> saveRecords());
        loadButton.setOnAction(event -> loadRecords());

        Button[] actionButtons = {
                addButton, updateButton, deleteButton, saveButton, loadButton
        };
        for (int i = 0; i < actionButtons.length; i++) {
            actionButtons[i].setMaxWidth(Double.MAX_VALUE);
            actions.add(actionButtons[i], i % 2, i / 2);
            GridPane.setHgrow(actionButtons[i],
                    javafx.scene.layout.Priority.ALWAYS);
        }

        grid.add(actions, 0, 5, 2, 1);
        VBox form = new VBox(new Label("Student Details"), grid);
        form.setSpacing(6);
        form.setPrefWidth(260);
        form.getStyleClass().add("panel");
        form.setPadding(new Insets(10));
        ((Label) form.getChildren().get(0)).getStyleClass().add("section-title");
        return form;
    }

    private HBox createStatusBar() {
        HBox status = new HBox(statusLabel);
        status.setPadding(new Insets(7, 12, 7, 12));
        status.getStyleClass().add("status-bar");
        statusLabel.getStyleClass().add("status-label");
        return status;
    }

    private Button styledButton(String text, String styleClass) {
        Button button = new Button(text);
        button.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        button.getStyleClass().addAll("action-button", styleClass);
        return button;
    }

    private void addStudent() {
        Student student = readForm();
        if (student == null) {
            return;
        }
        if (manager.searchStudent(student.getId()) != null) {
            showAlert(Alert.AlertType.WARNING, "Student ID already exists.");
            return;
        }
        if (!manager.addStudent(student)) {
            showAlert(Alert.AlertType.WARNING,
                    "Student ID must be 1 to "
                            + StudentManager.MAX_STUDENT_ID_LENGTH
                            + " characters. Please shorten it.");
            return;
        }
        records.setAll(manager.getStudents());
        clearForm();
        statusLabel.setText("Student added");
    }

    private void updateStudent() {
        Student selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Select a student to update.");
            return;
        }

        Student student = readForm();
        if (student == null) {
            return;
        }

        Student existing = manager.searchStudent(student.getId());
        if (!student.getId().equals(selected.getId()) && existing != null) {
            showAlert(Alert.AlertType.WARNING, "Student ID already exists.");
            return;
        }

        if (manager.updateStudent(
                selected.getId(),
                student.getId(),
                student.getName(),
                student.getCourse(),
                student.getYearLevel(),
                student.getBirthday())) {
            records.setAll(manager.getStudents());
            statusLabel.setText("Student updated");
        } else {
            showAlert(Alert.AlertType.ERROR, "Student could not be updated.");
        }
    }

    private void deleteStudent() {
        Student selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Select a student to delete.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText(null);
        confirm.setContentText("Delete student " + selected.getId() + "?");
        confirm.showAndWait().ifPresent(result -> {
            if (result == javafx.scene.control.ButtonType.OK
                    && manager.deleteStudent(selected.getId())) {
                records.setAll(manager.getStudents());
                clearForm();
                statusLabel.setText("Student deleted");
            }
        });
    }

    private Student readForm() {
        String id = idField.getText().trim();
        String name = nameField.getText().trim();
        String course = courseField.getText().trim();
        String yearText = yearField.getText().trim();
        String birthday = birthdayField.getText().trim();

        if (id.isEmpty() || name.isEmpty()
                || course.isEmpty() || yearText.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Complete all fields.");
            return null;
        }
        if (!StudentManager.isValidStudentId(id)) {
            showAlert(Alert.AlertType.WARNING,
                    "Student ID must be 1 to "
                            + StudentManager.MAX_STUDENT_ID_LENGTH
                            + " characters. Please shorten it.");
            return null;
        }

        try {
            int year = Integer.parseInt(yearText);
            if (year < 1) {
                throw new NumberFormatException();
            }
            if (!birthday.isEmpty()) {
                DateTimeFormatter formatter = DateTimeFormatter
                        .ofPattern("MM-dd-uuuu", Locale.US)
                        .withResolverStyle(java.time.format.ResolverStyle.STRICT);
                LocalDate parsedBirthday = LocalDate.parse(birthday, formatter);
                if (parsedBirthday.isAfter(LocalDate.now())) {
                    showAlert(Alert.AlertType.WARNING,
                            "Birthday cannot be in the future.");
                    return null;
                }
                birthday = parsedBirthday.format(formatter);
            }
            return new Student(id, name, course, year, birthday);
        } catch (NumberFormatException exception) {
            showAlert(Alert.AlertType.WARNING,
                    "Year level must be a whole number greater than zero.");
            return null;
        } catch (DateTimeParseException exception) {
            showAlert(Alert.AlertType.WARNING,
                    "Birthday must use the MM-DD-YYYY format.");
            return null;
        }
    }

    private void filterRecords(String query) {
        String text = query.trim().toLowerCase();
        Predicate<Student> predicate = student ->
                text.isEmpty()
                        || student.getId().toLowerCase().contains(text)
                        || student.getName().toLowerCase().contains(text)
                        || student.getCourse().toLowerCase().contains(text)
                        || student.getBirthday().toLowerCase().contains(text);

        FilteredList<Student> filtered =
                new FilteredList<>(records, predicate);
        SortedList<Student> sorted = new SortedList<>(filtered);
        sorted.comparatorProperty().bind(table.comparatorProperty());
        table.setItems(sorted);
        statusLabel.setText(filtered.size() + " record(s)");
    }

    private void loadSelectedStudent(Student student) {
        if (student == null) {
            return;
        }
        idField.setText(student.getId());
        nameField.setText(student.getName());
        courseField.setText(student.getCourse());
        yearField.setText(String.valueOf(student.getYearLevel()));
        birthdayField.setText(student.getBirthday());
    }

    private void clearForm() {
        idField.clear();
        nameField.clear();
        courseField.clear();
        yearField.clear();
        birthdayField.clear();
        searchField.clear();
        table.getSelectionModel().clearSelection();
        idField.requestFocus();
    }

    private void saveRecords() {
        manager.saveToFile();
        statusLabel.setText("Records saved");
    }

    private void loadRecords() {
        manager.loadFromFile();
        records.setAll(manager.getStudents());
        clearForm();
        statusLabel.setText("Records loaded");
    }

    private void showAlert(Alert.AlertType type, String message) {
        Alert alert = new Alert(type);
        alert.setTitle("Student Record System");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
