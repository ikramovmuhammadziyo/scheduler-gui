package hot.coffee.scheduler.ui;

import hot.coffee.scheduler.enums.Positions;
import hot.coffee.scheduler.model.Cafeteria;
import hot.coffee.scheduler.model.Cohort;
import hot.coffee.scheduler.model.Course;
import hot.coffee.scheduler.model.OtherStaff;
import hot.coffee.scheduler.model.Room;
import hot.coffee.scheduler.model.Teacher;
import hot.coffee.scheduler.model.University;
import hot.coffee.scheduler.util.checker.EmailChecker;
import hot.coffee.scheduler.util.checker.StaffPositionChecker;
import hot.coffee.scheduler.util.checker.TeacherStatusChecker;
import hot.coffee.scheduler.util.persistence.DataStore;
import javafx.application.Application;
import javafx.beans.property.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class SchedulerApp extends Application {
    private static final String PASSWORD = "1234";
    private static final int MAX_ATTEMPTS = 3;

    private final Cafeteria cafeteria = new Cafeteria();
    private int remainingAttempts = MAX_ATTEMPTS;

    @Override
    public void start(Stage stage) {
        DataStore.loadAll();
        stage.setTitle("Scheduler GUI");
        stage.setScene(buildLoginScene(stage));
        stage.show();
    }

    // ── Login ────────────────────────────────────────────────────────────────

    private Scene buildLoginScene(Stage stage) {
        Label title = new Label("Scheduling System Login");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        Label status = new Label();
        Button loginButton = new Button("Login");

        loginButton.setOnAction(event -> {
            if (PASSWORD.equals(passwordField.getText())) {
                stage.setScene(buildMainScene());
                stage.sizeToScene();
            } else {
                remainingAttempts--;
                status.setText("Wrong password. Attempts left: " + remainingAttempts);
                passwordField.clear();
                if (remainingAttempts <= 0) {
                    loginButton.setDisable(true);
                    passwordField.setDisable(true);
                }
            }
        });

        VBox root = new VBox(10, title, passwordField, loginButton, status);
        root.setPadding(new Insets(24));
        root.setAlignment(Pos.CENTER);
        return new Scene(root, 360, 220);
    }

    // ── Main scene ───────────────────────────────────────────────────────────

    private Scene buildMainScene() {
        Label header = new Label("Welcome to Scheduling System - " + University.UNIVERSITY_NAME);

        TabPane tabPane = new TabPane(
                buildCohortTab(),
                buildCourseTab(),
                buildTeacherTab(),
                buildRoomTab(),
                buildStaffTab(),
                buildCafeteriaTab()
        );

        BorderPane root = new BorderPane();
        BorderPane.setMargin(header, new Insets(10));
        root.setTop(header);
        root.setCenter(tabPane);
        return new Scene(root, 980, 620);
    }

    // ── Cohorts tab ──────────────────────────────────────────────────────────

    private Tab buildCohortTab() {
        TableView<int[]> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<int[], Number> colIdx = new TableColumn<>("#");
        colIdx.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue()[0]));
        colIdx.setMaxWidth(50);

        TableColumn<int[], String> colName = new TableColumn<>("Name");
        colName.setCellValueFactory(c -> new SimpleStringProperty(University.cohorts[c.getValue()[0]].getName()));

        TableColumn<int[], String> colMajor = new TableColumn<>("Major");
        colMajor.setCellValueFactory(c -> new SimpleStringProperty(University.cohorts[c.getValue()[0]].getMajor()));

        TableColumn<int[], Number> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(c -> new SimpleIntegerProperty(University.cohorts[c.getValue()[0]].getId()));

        TableColumn<int[], String> colStudying = new TableColumn<>("Studying");
        colStudying.setCellValueFactory(c ->
                new SimpleStringProperty(University.cohorts[c.getValue()[0]].isStudying() ? "Yes" : "No"));

        table.getColumns().addAll(colIdx, colName, colMajor, colId, colStudying);
        refreshCohorts(table);

        TextField idField    = new TextField(); idField.setPromptText("ID");
        TextField nameField  = new TextField(); nameField.setPromptText("Name");
        TextField majorField = new TextField(); majorField.setPromptText("Major");
        CheckBox studyingBox = new CheckBox("Studying");

        // Auto-fill form on row selection
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
            if (sel == null) return;
            Cohort c = University.cohorts[sel[0]];
            idField.setText(String.valueOf(c.getId()));
            nameField.setText(c.getName());
            majorField.setText(c.getMajor());
            studyingBox.setSelected(c.isStudying());
        });

        GridPane form = buildFormGrid();
        addFormRow(form, 0, "Id",    idField);
        addFormRow(form, 1, "Name",  nameField);
        addFormRow(form, 2, "Major", majorField);
        addFormRow(form, 3, "",      studyingBox);

        Button addButton = new Button("Add");
        addButton.setOnAction(event -> {
            try {
                int    id       = Integer.parseInt(idField.getText().trim());
                String name     = nameField.getText().trim();
                String major    = majorField.getText().trim();
                boolean studying = studyingBox.isSelected();
                if (name.isEmpty() || major.isEmpty()) { showError("Name and major are required."); return; }
                int index = findEmptySlot(University.cohorts);
                if (index < 0) { showError("No space available for new cohorts."); return; }
                Cohort cohort = new Cohort();
                cohort.setId(id); cohort.setName(name); cohort.setMajor(major); cohort.setStudying(studying);
                University.cohorts[index] = cohort;
                DataStore.saveCohorts();
                refreshCohorts(table);
                idField.clear(); nameField.clear(); majorField.clear(); studyingBox.setSelected(false);
            } catch (NumberFormatException e) { showError("Id must be a number."); }
        });

        Button removeButton = new Button("Remove Selected");
        removeButton.setOnAction(event -> {
            int[] sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { showError("Select a cohort to remove."); return; }
            University.cohorts[sel[0]] = null;
            DataStore.saveCohorts();
            refreshCohorts(table);
        });

        VBox right = new VBox(8, form, new HBox(8, addButton, removeButton));
        right.setPadding(new Insets(10));
        return buildTab("Cohorts", table, right);
    }

    // ── Courses tab ──────────────────────────────────────────────────────────

    private Tab buildCourseTab() {
        TableView<int[]> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<int[], Number> colIdx = new TableColumn<>("#");
        colIdx.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue()[0]));
        colIdx.setMaxWidth(50);

        TableColumn<int[], String> colCode = new TableColumn<>("Code");
        colCode.setCellValueFactory(c -> new SimpleStringProperty(University.courses[c.getValue()[0]].getCode()));

        TableColumn<int[], String> colName = new TableColumn<>("Name");
        colName.setCellValueFactory(c -> new SimpleStringProperty(University.courses[c.getValue()[0]].getName()));

        TableColumn<int[], Number> colCredits = new TableColumn<>("Credits");
        colCredits.setCellValueFactory(c -> new SimpleIntegerProperty(University.courses[c.getValue()[0]].getCredits()));

        TableColumn<int[], Number> colSessions = new TableColumn<>("Sessions/Week");
        colSessions.setCellValueFactory(c -> new SimpleIntegerProperty(University.courses[c.getValue()[0]].getSessionsPerWeek()));

        table.getColumns().addAll(colIdx, colCode, colName, colCredits, colSessions);
        refreshCourses(table);

        TextField codeField     = new TextField(); codeField.setPromptText("Code");
        TextField nameField     = new TextField(); nameField.setPromptText("Name");
        TextField creditsField  = new TextField(); creditsField.setPromptText("Credits");
        TextField sessionsField = new TextField(); sessionsField.setPromptText("Sessions/Week");

        table.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
            if (sel == null) return;
            Course c = University.courses[sel[0]];
            codeField.setText(c.getCode());
            nameField.setText(c.getName());
            creditsField.setText(String.valueOf(c.getCredits()));
            sessionsField.setText(String.valueOf(c.getSessionsPerWeek()));
        });

        GridPane form = buildFormGrid();
        addFormRow(form, 0, "Code",          codeField);
        addFormRow(form, 1, "Name",          nameField);
        addFormRow(form, 2, "Credits",       creditsField);
        addFormRow(form, 3, "Sessions/Week", sessionsField);

        Button addButton = new Button("Add");
        addButton.setOnAction(event -> {
            String code = codeField.getText().trim();
            String name = nameField.getText().trim();
            if (code.isEmpty() || name.isEmpty()) { showError("Code and name are required."); return; }
            try {
                byte credits  = Byte.parseByte(creditsField.getText().trim());
                byte sessions = Byte.parseByte(sessionsField.getText().trim());
                int index = findEmptySlot(University.courses);
                if (index < 0) { showError("No space available for new courses."); return; }
                Course course = new Course();
                course.setCode(code); course.setName(name);
                course.setCredits(credits); course.setSessionsPerWeek(sessions);
                University.courses[index] = course;
                DataStore.saveCourses();
                refreshCourses(table);
                codeField.clear(); nameField.clear(); creditsField.clear(); sessionsField.clear();
            } catch (NumberFormatException e) { showError("Credits and sessions must be numbers."); }
        });

        Button removeButton = new Button("Remove Selected");
        removeButton.setOnAction(event -> {
            int[] sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { showError("Select a course to remove."); return; }
            University.courses[sel[0]] = null;
            DataStore.saveCourses();
            refreshCourses(table);
        });

        VBox right = new VBox(8, form, new HBox(8, addButton, removeButton));
        right.setPadding(new Insets(10));
        return buildTab("Courses", table, right);
    }

    // ── Teachers tab ─────────────────────────────────────────────────────────

    private Tab buildTeacherTab() {
        TableView<int[]> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<int[], Number> colIdx = new TableColumn<>("#");
        colIdx.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue()[0]));
        colIdx.setMaxWidth(50);

        TableColumn<int[], String> colName = new TableColumn<>("Name");
        colName.setCellValueFactory(c -> new SimpleStringProperty(University.teachers[c.getValue()[0]].getName()));

        TableColumn<int[], Number> colAge = new TableColumn<>("Age");
        colAge.setCellValueFactory(c -> new SimpleIntegerProperty(University.teachers[c.getValue()[0]].getAge()));

        TableColumn<int[], String> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(c -> new SimpleStringProperty(University.teachers[c.getValue()[0]].getStatus()));

        TableColumn<int[], String> colEmail = new TableColumn<>("Email");
        colEmail.setCellValueFactory(c -> new SimpleStringProperty(University.teachers[c.getValue()[0]].getEmail()));

        table.getColumns().addAll(colIdx, colName, colAge, colStatus, colEmail);
        refreshTeachers(table);

        TextField nameField   = new TextField(); nameField.setPromptText("Name");
        TextField ageField    = new TextField(); ageField.setPromptText("Age");
        TextField statusField = new TextField(); statusField.setPromptText("Status");
        TextField emailField  = new TextField(); emailField.setPromptText("Email");

        table.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
            if (sel == null) return;
            Teacher t = University.teachers[sel[0]];
            nameField.setText(t.getName());
            ageField.setText(String.valueOf(t.getAge()));
            statusField.setText(t.getStatus());
            emailField.setText(t.getEmail());
        });

        GridPane form = buildFormGrid();
        addFormRow(form, 0, "Name",   nameField);
        addFormRow(form, 1, "Age",    ageField);
        addFormRow(form, 2, "Status", statusField);
        addFormRow(form, 3, "Email",  emailField);

        Button addButton = new Button("Add");
        addButton.setOnAction(event -> {
            String name   = nameField.getText().trim();
            String status = statusField.getText().trim();
            String email  = emailField.getText().trim();
            if (name.isEmpty() || status.isEmpty() || email.isEmpty()) {
                showError("Name, status, and email are required."); return;
            }
            if (!TeacherStatusChecker.isValid(status)) { showError("Invalid status."); return; }
            if (!EmailChecker.isValid(email))           { showError("Invalid email address."); return; }
            try {
                byte age = Byte.parseByte(ageField.getText().trim());
                int index = findEmptySlot(University.teachers);
                if (index < 0) { showError("No space available for new teachers."); return; }
                Teacher teacher = new Teacher();
                teacher.setName(name); teacher.setAge(age);
                teacher.setStatus(status); teacher.setEmail(email);
                University.teachers[index] = teacher;
                DataStore.saveTeachers();
                refreshTeachers(table);
                nameField.clear(); ageField.clear(); statusField.clear(); emailField.clear();
            } catch (NumberFormatException e) { showError("Age must be a number."); }
        });

        Button removeButton = new Button("Remove Selected");
        removeButton.setOnAction(event -> {
            int[] sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { showError("Select a teacher to remove."); return; }
            University.teachers[sel[0]] = null;
            DataStore.saveTeachers();
            refreshTeachers(table);
        });

        VBox right = new VBox(8, form, new HBox(8, addButton, removeButton));
        right.setPadding(new Insets(10));
        return buildTab("Teachers", table, right);
    }

    // ── Rooms tab ────────────────────────────────────────────────────────────

    private Tab buildRoomTab() {
        TableView<int[]> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<int[], Number> colIdx = new TableColumn<>("#");
        colIdx.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue()[0]));
        colIdx.setMaxWidth(50);

        TableColumn<int[], Number> colNum = new TableColumn<>("Number");
        colNum.setCellValueFactory(c -> new SimpleIntegerProperty(University.rooms[c.getValue()[0]].getNumber()));

        TableColumn<int[], Number> colCap = new TableColumn<>("Capacity");
        colCap.setCellValueFactory(c -> new SimpleIntegerProperty(University.rooms[c.getValue()[0]].getCapacity()));

        TableColumn<int[], String> colDesc = new TableColumn<>("Description");
        colDesc.setCellValueFactory(c -> new SimpleStringProperty(University.rooms[c.getValue()[0]].getDescription()));

        TableColumn<int[], String> colBusy = new TableColumn<>("Busy");
        colBusy.setCellValueFactory(c ->
                new SimpleStringProperty(University.rooms[c.getValue()[0]].isBusy() ? "Yes" : "No"));

        table.getColumns().addAll(colIdx, colNum, colCap, colDesc, colBusy);
        refreshRooms(table);

        TextField numberField      = new TextField(); numberField.setPromptText("Number");
        TextField capacityField    = new TextField(); capacityField.setPromptText("Capacity");
        TextField descriptionField = new TextField(); descriptionField.setPromptText("Description");
        CheckBox  busyBox          = new CheckBox("Busy");

        table.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
            if (sel == null) return;
            Room r = University.rooms[sel[0]];
            numberField.setText(String.valueOf(r.getNumber()));
            capacityField.setText(String.valueOf(r.getCapacity()));
            descriptionField.setText(r.getDescription());
            busyBox.setSelected(r.isBusy());
        });

        GridPane form = buildFormGrid();
        addFormRow(form, 0, "Number",      numberField);
        addFormRow(form, 1, "Capacity",    capacityField);
        addFormRow(form, 2, "Description", descriptionField);
        addFormRow(form, 3, "",            busyBox);

        Button addButton = new Button("Add");
        addButton.setOnAction(event -> {
            String description = descriptionField.getText().trim();
            if (description.isEmpty()) { showError("Description is required."); return; }
            try {
                short number   = Short.parseShort(numberField.getText().trim());
                byte  capacity = Byte.parseByte(capacityField.getText().trim());
                int index = findEmptySlot(University.rooms);
                if (index < 0) { showError("No space available for new rooms."); return; }
                Room room = new Room();
                room.setNumber(number); room.setCapacity(capacity);
                room.setDescription(description); room.setBusy(busyBox.isSelected());
                University.rooms[index] = room;
                DataStore.saveRooms();
                refreshRooms(table);
                numberField.clear(); capacityField.clear(); descriptionField.clear(); busyBox.setSelected(false);
            } catch (NumberFormatException e) { showError("Number and capacity must be numbers."); }
        });

        Button removeButton = new Button("Remove Selected");
        removeButton.setOnAction(event -> {
            int[] sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { showError("Select a room to remove."); return; }
            University.rooms[sel[0]] = null;
            DataStore.saveRooms();
            refreshRooms(table);
        });

        VBox right = new VBox(8, form, new HBox(8, addButton, removeButton));
        right.setPadding(new Insets(10));
        return buildTab("Rooms", table, right);
    }

    // ── Staff tab

    private Tab buildStaffTab() {
        TableView<int[]> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<int[], Number> colIdx = new TableColumn<>("#");
        colIdx.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue()[0]));
        colIdx.setMaxWidth(50);

        TableColumn<int[], String> colName = new TableColumn<>("Name");
        colName.setCellValueFactory(c -> new SimpleStringProperty(University.staffs[c.getValue()[0]].getName()));

        TableColumn<int[], Number> colAge = new TableColumn<>("Age");
        colAge.setCellValueFactory(c -> new SimpleIntegerProperty(University.staffs[c.getValue()[0]].getAge()));

        TableColumn<int[], String> colEmail = new TableColumn<>("Email");
        colEmail.setCellValueFactory(c -> new SimpleStringProperty(University.staffs[c.getValue()[0]].getEmail()));

        TableColumn<int[], String> colPos = new TableColumn<>("Position");
        colPos.setCellValueFactory(c -> new SimpleObjectProperty(University.staffs[c.getValue()[0]].getPosition()));

        TableColumn<int[], Number> colSalary = new TableColumn<>("Salary");
        colSalary.setCellValueFactory(c -> new SimpleDoubleProperty(University.staffs[c.getValue()[0]].getSalary()));

        table.getColumns().addAll(colIdx, colName, colAge, colEmail, colPos, colSalary);
        refreshStaffs(table);

        TextField nameField     = new TextField(); nameField.setPromptText("Name");
        TextField ageField      = new TextField(); ageField.setPromptText("Age");
        TextField emailField    = new TextField(); emailField.setPromptText("Email");
        TextField positionField = new TextField(); positionField.setPromptText("Position");
        TextField salaryField   = new TextField(); salaryField.setPromptText("Salary");

        table.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
            if (sel == null) return;
            OtherStaff s = University.staffs[sel[0]];
            nameField.setText(s.getName());
            ageField.setText(String.valueOf(s.getAge()));
            emailField.setText(s.getEmail());
            positionField.setText(s.getPosition().name());
            salaryField.setText(String.valueOf(s.getSalary()));
        });

        GridPane form = buildFormGrid();
        addFormRow(form, 0, "Name",     nameField);
        addFormRow(form, 1, "Age",      ageField);
        addFormRow(form, 2, "Email",    emailField);
        addFormRow(form, 3, "Position", positionField);
        addFormRow(form, 4, "Salary",   salaryField);

        Button addButton = new Button("Add");
        addButton.setOnAction(event -> {
            String name     = nameField.getText().trim();
            String email    = emailField.getText().trim();
            Positions position = Positions.valueOf(positionField.getText().toUpperCase().trim());
            if (name.isEmpty() || email.isEmpty() || position.name().isEmpty()) {
                showError("Name, email, and position are required."); return;
            }
            if (!EmailChecker.isValid(email))              { showError("Invalid email address."); return; }
            if (!StaffPositionChecker.isValid(position.name()))   { showError("Invalid position."); return; }
            try {
                byte age    = Byte.parseByte(ageField.getText().trim());
                int  salary = Integer.parseInt(salaryField.getText().trim());
                int  index  = findEmptySlot(University.staffs);
                if (index < 0) { showError("No space available for new staff."); return; }
                OtherStaff staff = new OtherStaff();
                staff.setName(name); staff.setAge(age); staff.setEmail(email);
                staff.setPosition(position); staff.setSalary(salary);
                University.staffs[index] = staff;
                DataStore.saveStaffs();
                refreshStaffs(table);
                nameField.clear(); ageField.clear(); emailField.clear();
                positionField.clear(); salaryField.clear();
            } catch (NumberFormatException e) { showError("Age and salary must be numbers."); }
        });

        Button removeButton = new Button("Remove Selected");
        removeButton.setOnAction(event -> {
            int[] sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { showError("Select a staff member to remove."); return; }
            University.staffs[sel[0]] = null;
            DataStore.saveStaffs();
            refreshStaffs(table);
        });

        VBox right = new VBox(8, form, new HBox(8, addButton, removeButton));
        right.setPadding(new Insets(10));
        return buildTab("Staff", table, right);
    }

    // ── Cafeteria tab ────────────────────────────────────────────────────────

    private Tab buildCafeteriaTab() {
        Label activeLabel = new Label();
        Label statusLabel = new Label();
        Label workTime    = new Label();
        Button toggleButton = new Button("Toggle Active");

        Runnable refresh = () -> {
            activeLabel.setText("Active: " + cafeteria.isActive());
            statusLabel.setText("Open now: " + cafeteria.checkStatus());
            workTime.setText("Work time: " + cafeteria.startTime + " - " + cafeteria.endTime);
        };

        toggleButton.setOnAction(event -> { cafeteria.setActive(!cafeteria.isActive()); refresh.run(); });
        refresh.run();

        VBox box = new VBox(10, activeLabel, statusLabel, workTime, toggleButton);
        box.setPadding(new Insets(12));
        return new Tab("Cafeteria", box);
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private Tab buildTab(String title, TableView<int[]> table, VBox formBox) {
        BorderPane pane = new BorderPane();
        pane.setCenter(table);
        pane.setRight(formBox);
        BorderPane.setMargin(table, new Insets(10));
        formBox.setMinWidth(300);
        return new Tab(title, pane);
    }

    private GridPane buildFormGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(8);
        grid.setVgap(8);
        return grid;
    }

    private void addFormRow(GridPane grid, int row, String label, javafx.scene.Node field) {
        if (!label.isEmpty()) grid.add(new Label(label), 0, row);
        grid.add(field, 1, row);
    }

    // ── Refresh helpers ──────────────────────────────────────────────────────

    private void refreshCohorts(TableView<int[]> table) {
        table.getItems().clear();
        for (int i = 0; i < University.cohorts.length; i++)
            if (University.cohorts[i] != null) table.getItems().add(new int[]{i});
    }

    private void refreshCourses(TableView<int[]> table) {
        table.getItems().clear();
        for (int i = 0; i < University.courses.length; i++)
            if (University.courses[i] != null) table.getItems().add(new int[]{i});
    }

    private void refreshTeachers(TableView<int[]> table) {
        table.getItems().clear();
        for (int i = 0; i < University.teachers.length; i++)
            if (University.teachers[i] != null) table.getItems().add(new int[]{i});
    }

    private void refreshRooms(TableView<int[]> table) {
        table.getItems().clear();
        for (int i = 0; i < University.rooms.length; i++)
            if (University.rooms[i] != null) table.getItems().add(new int[]{i});
    }

    private void refreshStaffs(TableView<int[]> table) {
        table.getItems().clear();
        for (int i = 0; i < University.staffs.length; i++)
            if (University.staffs[i] != null) table.getItems().add(new int[]{i});
    }

    // ── Utilities ────────────────────────────────────────────────────────────

    private int findEmptySlot(Object[] items) {
        for (int i = 0; i < items.length; i++)
            if (items[i] == null) return i;
        return -1;
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        alert.setHeaderText("Error");
        alert.showAndWait();
    }
}