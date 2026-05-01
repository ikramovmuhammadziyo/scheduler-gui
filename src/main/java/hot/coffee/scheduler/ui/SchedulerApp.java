package hot.coffee.scheduler.ui;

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
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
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

    private Tab buildCohortTab() {
        ListView<String> list = new ListView<>();
        refreshCohorts(list);

        TextField idField = new TextField();
        TextField nameField = new TextField();
        TextField majorField = new TextField();
        CheckBox studyingField = new CheckBox("Studying");

        GridPane form = buildFormGrid();
        addFormRow(form, 0, "Id", idField);
        addFormRow(form, 1, "Name", nameField);
        addFormRow(form, 2, "Major", majorField);
        addFormRow(form, 3, "", studyingField);

        Button addButton = new Button("Add");
        addButton.setOnAction(event -> {
            try {
                int id = Integer.parseInt(idField.getText().trim());
                String name = nameField.getText().trim();
                String major = majorField.getText().trim();
                boolean studying = studyingField.isSelected();

                if (name.isEmpty() || major.isEmpty()) {
                    showError("Name and major are required.");
                    return;
                }

                int index = findEmptySlot(University.cohorts);
                if (index < 0) {
                    showError("No space available for new cohorts.");
                    return;
                }

                Cohort cohort = new Cohort();
                cohort.setId(id);
                cohort.setName(name);
                cohort.setMajor(major);
                cohort.setStudying(studying);
                University.cohorts[index] = cohort;
                DataStore.saveCohorts();
                refreshCohorts(list);
                idField.clear();
                nameField.clear();
                majorField.clear();
                studyingField.setSelected(false);
            } catch (NumberFormatException e) {
                showError("Id must be a number.");
            }
        });

        Button removeButton = new Button("Remove Selected");
        removeButton.setOnAction(event -> {
            Integer index = parseIndex(list.getSelectionModel().getSelectedItem());
            if (index == null) {
                showError("Select a cohort to remove.");
                return;
            }
            University.cohorts[index] = null;
            DataStore.saveCohorts();
            refreshCohorts(list);
        });

        VBox left = new VBox(8, form, new HBox(8, addButton, removeButton));
        left.setPadding(new Insets(10));
        return buildTab("Cohorts", list, left);
    }

    private Tab buildCourseTab() {
        ListView<String> list = new ListView<>();
        refreshCourses(list);

        TextField codeField = new TextField();
        TextField nameField = new TextField();
        TextField creditsField = new TextField();
        TextField sessionsField = new TextField();

        GridPane form = buildFormGrid();
        addFormRow(form, 0, "Code", codeField);
        addFormRow(form, 1, "Name", nameField);
        addFormRow(form, 2, "Credits", creditsField);
        addFormRow(form, 3, "Sessions/Week", sessionsField);

        Button addButton = new Button("Add");
        addButton.setOnAction(event -> {
            String code = codeField.getText().trim();
            String name = nameField.getText().trim();
            if (code.isEmpty() || name.isEmpty()) {
                showError("Code and name are required.");
                return;
            }
            try {
                byte credits = Byte.parseByte(creditsField.getText().trim());
                byte sessions = Byte.parseByte(sessionsField.getText().trim());
                int index = findEmptySlot(University.courses);
                if (index < 0) {
                    showError("No space available for new courses.");
                    return;
                }
                Course course = new Course();
                course.setCode(code);
                course.setName(name);
                course.setCredits(credits);
                course.setSessionsPerWeek(sessions);
                University.courses[index] = course;
                DataStore.saveCourses();
                refreshCourses(list);
                codeField.clear();
                nameField.clear();
                creditsField.clear();
                sessionsField.clear();
            } catch (NumberFormatException e) {
                showError("Credits and sessions must be numbers.");
            }
        });

        Button removeButton = new Button("Remove Selected");
        removeButton.setOnAction(event -> {
            Integer index = parseIndex(list.getSelectionModel().getSelectedItem());
            if (index == null) {
                showError("Select a course to remove.");
                return;
            }
            University.courses[index] = null;
            DataStore.saveCourses();
            refreshCourses(list);
        });

        VBox left = new VBox(8, form, new HBox(8, addButton, removeButton));
        left.setPadding(new Insets(10));
        return buildTab("Courses", list, left);
    }

    private Tab buildTeacherTab() {
        ListView<String> list = new ListView<>();
        refreshTeachers(list);

        TextField nameField = new TextField();
        TextField ageField = new TextField();
        TextField statusField = new TextField();
        TextField emailField = new TextField();

        GridPane form = buildFormGrid();
        addFormRow(form, 0, "Name", nameField);
        addFormRow(form, 1, "Age", ageField);
        addFormRow(form, 2, "Status", statusField);
        addFormRow(form, 3, "Email", emailField);

        Button addButton = new Button("Add");
        addButton.setOnAction(event -> {
            String name = nameField.getText().trim();
            String status = statusField.getText().trim();
            String email = emailField.getText().trim();
            if (name.isEmpty() || status.isEmpty() || email.isEmpty()) {
                showError("Name, status, and email are required.");
                return;
            }
            if (!TeacherStatusChecker.isValid(status)) {
                showError("Invalid status. Please enter a valid status.");
                return;
            }
            if (!EmailChecker.isValid(email)) {
                showError("Invalid email address.");
                return;
            }
            try {
                byte age = Byte.parseByte(ageField.getText().trim());
                int index = findEmptySlot(University.teachers);
                if (index < 0) {
                    showError("No space available for new teachers.");
                    return;
                }
                Teacher teacher = new Teacher();
                teacher.setName(name);
                teacher.setAge(age);
                teacher.setStatus(status);
                teacher.setEmail(email);
                University.teachers[index] = teacher;
                DataStore.saveTeachers();
                refreshTeachers(list);
                nameField.clear();
                ageField.clear();
                statusField.clear();
                emailField.clear();
            } catch (NumberFormatException e) {
                showError("Age must be a number.");
            }
        });

        Button removeButton = new Button("Remove Selected");
        removeButton.setOnAction(event -> {
            Integer index = parseIndex(list.getSelectionModel().getSelectedItem());
            if (index == null) {
                showError("Select a teacher to remove.");
                return;
            }
            University.teachers[index] = null;
            DataStore.saveTeachers();
            refreshTeachers(list);
        });

        VBox left = new VBox(8, form, new HBox(8, addButton, removeButton));
        left.setPadding(new Insets(10));
        return buildTab("Teachers", list, left);
    }

    private Tab buildRoomTab() {
        ListView<String> list = new ListView<>();
        refreshRooms(list);

        TextField numberField = new TextField();
        TextField capacityField = new TextField();
        TextField descriptionField = new TextField();
        CheckBox busyField = new CheckBox("Busy");

        GridPane form = buildFormGrid();
        addFormRow(form, 0, "Number", numberField);
        addFormRow(form, 1, "Capacity", capacityField);
        addFormRow(form, 2, "Description", descriptionField);
        addFormRow(form, 3, "", busyField);

        Button addButton = new Button("Add");
        addButton.setOnAction(event -> {
            String description = descriptionField.getText().trim();
            if (description.isEmpty()) {
                showError("Description is required.");
                return;
            }
            try {
                short number = Short.parseShort(numberField.getText().trim());
                byte capacity = Byte.parseByte(capacityField.getText().trim());
                int index = findEmptySlot(University.rooms);
                if (index < 0) {
                    showError("No space available for new rooms.");
                    return;
                }
                Room room = new Room();
                room.setNumber(number);
                room.setCapacity(capacity);
                room.setDescription(description);
                room.setBusy(busyField.isSelected());
                University.rooms[index] = room;
                DataStore.saveRooms();
                refreshRooms(list);
                numberField.clear();
                capacityField.clear();
                descriptionField.clear();
                busyField.setSelected(false);
            } catch (NumberFormatException e) {
                showError("Number and capacity must be numbers.");
            }
        });

        Button removeButton = new Button("Remove Selected");
        removeButton.setOnAction(event -> {
            Integer index = parseIndex(list.getSelectionModel().getSelectedItem());
            if (index == null) {
                showError("Select a room to remove.");
                return;
            }
            University.rooms[index] = null;
            DataStore.saveRooms();
            refreshRooms(list);
        });

        VBox left = new VBox(8, form, new HBox(8, addButton, removeButton));
        left.setPadding(new Insets(10));
        return buildTab("Rooms", list, left);
    }

    private Tab buildStaffTab() {
        ListView<String> list = new ListView<>();
        refreshStaffs(list);

        TextField nameField = new TextField();
        TextField ageField = new TextField();
        TextField emailField = new TextField();
        TextField positionField = new TextField();
        TextField salaryField = new TextField();

        GridPane form = buildFormGrid();
        addFormRow(form, 0, "Name", nameField);
        addFormRow(form, 1, "Age", ageField);
        addFormRow(form, 2, "Email", emailField);
        addFormRow(form, 3, "Position", positionField);
        addFormRow(form, 4, "Salary", salaryField);

        Button addButton = new Button("Add");
        addButton.setOnAction(event -> {
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String position = positionField.getText().trim();
            if (name.isEmpty() || email.isEmpty() || position.isEmpty()) {
                showError("Name, email, and position are required.");
                return;
            }
            if (!EmailChecker.isValid(email)) {
                showError("Invalid email address.");
                return;
            }
            if (!StaffPositionChecker.isValid(position)) {
                showError("Invalid position.");
                return;
            }
            try {
                byte age = Byte.parseByte(ageField.getText().trim());
                int salary = Integer.parseInt(salaryField.getText().trim());
                int index = findEmptySlot(University.staffs);
                if (index < 0) {
                    showError("No space available for new staff.");
                    return;
                }
                OtherStaff staff = new OtherStaff();
                staff.setName(name);
                staff.setAge(age);
                staff.setEmail(email);
                staff.setPosition(position);
                staff.setSalary(salary);
                University.staffs[index] = staff;
                DataStore.saveStaffs();
                refreshStaffs(list);
                nameField.clear();
                ageField.clear();
                emailField.clear();
                positionField.clear();
                salaryField.clear();
            } catch (NumberFormatException e) {
                showError("Age and salary must be numbers.");
            }
        });

        Button removeButton = new Button("Remove Selected");
        removeButton.setOnAction(event -> {
            Integer index = parseIndex(list.getSelectionModel().getSelectedItem());
            if (index == null) {
                showError("Select a staff member to remove.");
                return;
            }
            University.staffs[index] = null;
            DataStore.saveStaffs();
            refreshStaffs(list);
        });

        VBox left = new VBox(8, form, new HBox(8, addButton, removeButton));
        left.setPadding(new Insets(10));
        return buildTab("Staff", list, left);
    }

    private Tab buildCafeteriaTab() {
        Label activeLabel = new Label();
        Label statusLabel = new Label();
        Label workTime = new Label();
        Button toggleButton = new Button("Toggle Active");

        Runnable refresh = () -> {
            activeLabel.setText("Active: " + cafeteria.isActive());
            statusLabel.setText("Open now: " + cafeteria.checkStatus());
            workTime.setText("Work time: " + cafeteria.startTime + " - " + cafeteria.endTime);
        };

        toggleButton.setOnAction(event -> {
            cafeteria.setActive(!cafeteria.isActive());
            refresh.run();
        });

        refresh.run();

        VBox box = new VBox(10, activeLabel, statusLabel, workTime, toggleButton);
        box.setPadding(new Insets(12));
        return new Tab("Cafeteria", box);
    }

    private Tab buildTab(String title, ListView<String> list, VBox formBox) {
        BorderPane pane = new BorderPane();
        pane.setCenter(list);
        pane.setRight(formBox);
        BorderPane.setMargin(list, new Insets(10));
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
        if (!label.isEmpty()) {
            grid.add(new Label(label), 0, row);
        }
        grid.add(field, 1, row);
    }

    private void refreshCohorts(ListView<String> list) {
        list.getItems().clear();
        for (int i = 0; i < University.cohorts.length; i++) {
            Cohort cohort = University.cohorts[i];
            if (cohort != null) {
                list.getItems().add(i + ". " + cohort);
            }
        }
    }

    private void refreshCourses(ListView<String> list) {
        list.getItems().clear();
        for (int i = 0; i < University.courses.length; i++) {
            Course course = University.courses[i];
            if (course != null) {
                list.getItems().add(i + ". " + course);
            }
        }
    }

    private void refreshTeachers(ListView<String> list) {
        list.getItems().clear();
        for (int i = 0; i < University.teachers.length; i++) {
            Teacher teacher = University.teachers[i];
            if (teacher != null) {
                list.getItems().add(i + ". " + teacher);
            }
        }
    }

    private void refreshRooms(ListView<String> list) {
        list.getItems().clear();
        for (int i = 0; i < University.rooms.length; i++) {
            Room room = University.rooms[i];
            if (room != null) {
                list.getItems().add(i + ". " + room);
            }
        }
    }

    private void refreshStaffs(ListView<String> list) {
        list.getItems().clear();
        for (int i = 0; i < University.staffs.length; i++) {
            OtherStaff staff = University.staffs[i];
            if (staff != null) {
                list.getItems().add(i + ". " + staff);
            }
        }
    }

    private int findEmptySlot(Object[] items) {
        for (int i = 0; i < items.length; i++) {
            if (items[i] == null) {
                return i;
            }
        }
        return -1;
    }

    private Integer parseIndex(String item) {
        if (item == null) {
            return null;
        }
        int dot = item.indexOf('.');
        if (dot <= 0) {
            return null;
        }
        try {
            return Integer.parseInt(item.substring(0, dot));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        alert.setHeaderText("Error");
        alert.showAndWait();
    }
}

