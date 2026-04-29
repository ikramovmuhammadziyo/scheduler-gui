package hot.coffee.scheduler.util.persistence;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import hot.coffee.scheduler.model.Cohort;
import hot.coffee.scheduler.model.Course;
import hot.coffee.scheduler.model.OtherStaff;
import hot.coffee.scheduler.model.Room;
import hot.coffee.scheduler.model.Teacher;
import hot.coffee.scheduler.model.University;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class DataStore {
    private static final ObjectMapper MAPPER = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT);

    private DataStore() {
    }

    public static void loadAll() {
        loadCohorts();
        loadCourses();
        loadTeachers();
        loadRooms();
        loadStaffs();
    }

    public static void saveAll() {
        saveCohorts();
        saveCourses();
        saveTeachers();
        saveRooms();
        saveStaffs();
    }

    public static void loadCohorts() {
        Cohort[] items = readCohorts();
        University.cohorts = new Cohort[University.cohorts.length];
        int limit = Math.min(items.length, University.cohorts.length);
        for (int i = 0; i < limit; i++) {
            University.cohorts[i] = items[i];
        }
        if (items.length > University.cohorts.length) {
            System.out.println("Warning: cohorts.json has more items than capacity (" + University.cohorts.length + "). Extra items were skipped.");
        }
    }

    public static void saveCohorts() {
        writeCohorts();
    }

    public static void loadCourses() {
        Course[] items = readCourses();
        University.courses = new Course[University.courses.length];
        int limit = Math.min(items.length, University.courses.length);
        for (int i = 0; i < limit; i++) {
            University.courses[i] = items[i];
        }
        if (items.length > University.courses.length) {
            System.out.println("Warning: courses.json has more items than capacity (" + University.courses.length + "). Extra items were skipped.");
        }
    }

    public static void saveCourses() {
        writeCourses();
    }

    public static void loadTeachers() {
        Teacher[] items = readTeachers();
        University.teachers = new Teacher[University.teachers.length];
        int limit = Math.min(items.length, University.teachers.length);
        for (int i = 0; i < limit; i++) {
            University.teachers[i] = items[i];
        }
        if (items.length > University.teachers.length) {
            System.out.println("Warning: teachers.json has more items than capacity (" + University.teachers.length + "). Extra items were skipped.");
        }
    }

    public static void saveTeachers() {
        writeTeachers();
    }

    public static void loadRooms() {
        Room[] items = readRooms();
        University.rooms = new Room[University.rooms.length];
        int limit = Math.min(items.length, University.rooms.length);
        for (int i = 0; i < limit; i++) {
            University.rooms[i] = items[i];
        }
        if (items.length > University.rooms.length) {
            System.out.println("Warning: rooms.json has more items than capacity (" + University.rooms.length + "). Extra items were skipped.");
        }
    }

    public static void saveRooms() {
        writeRooms();
    }

    public static void loadStaffs() {
        OtherStaff[] items = readStaffs();
        University.staffs = new OtherStaff[University.staffs.length];
        int limit = Math.min(items.length, University.staffs.length);
        for (int i = 0; i < limit; i++) {
            University.staffs[i] = items[i];
        }
        if (items.length > University.staffs.length) {
            System.out.println("Warning: staffs.json has more items than capacity (" + University.staffs.length + "). Extra items were skipped.");
        }
    }

    public static void saveStaffs() {
        writeStaffs();
    }

    private static Cohort[] readCohorts() {
        Path file = Path.of("data", "cohorts.json");
        if (!Files.exists(file)) {
            return new Cohort[0];
        }
        try {
            return MAPPER.readValue(file.toFile(), Cohort[].class);
        } catch (IOException e) {
            System.out.println("Failed to read cohorts.json: " + e.getMessage());
            return new Cohort[0];
        }
    }

    private static void writeCohorts() {
        try {
            Files.createDirectories(Path.of("data"));
        } catch (IOException e) {
            System.out.println("Failed to create data directory: " + e.getMessage());
        }
        int count = 0;
        for (Cohort cohort : University.cohorts) {
            if (cohort != null) {
                count++;
            }
        }
        Cohort[] items = new Cohort[count];
        int index = 0;
        for (Cohort cohort : University.cohorts) {
            if (cohort != null) {
                items[index++] = cohort;
            }
        }

        try {
            MAPPER.writeValue(Path.of("data", "cohorts.json").toFile(), items);
        } catch (IOException e) {
            System.out.println("Failed to write cohorts.json: " + e.getMessage());
        }
    }

    private static Course[] readCourses() {
        Path file = Path.of("data", "courses.json");
        if (!Files.exists(file)) {
            return new Course[0];
        }
        try {
            return MAPPER.readValue(file.toFile(), Course[].class);
        } catch (IOException e) {
            System.out.println("Failed to read courses.json: " + e.getMessage());
            return new Course[0];
        }
    }

    private static void writeCourses() {
        try {
            Files.createDirectories(Path.of("data"));
        } catch (IOException e) {
            System.out.println("Failed to create data directory: " + e.getMessage());
        }
        int count = 0;
        for (Course course : University.courses) {
            if (course != null) {
                count++;
            }
        }
        Course[] items = new Course[count];
        int index = 0;
        for (Course course : University.courses) {
            if (course != null) {
                items[index++] = course;
            }
        }

        try {
            MAPPER.writeValue(Path.of("data", "courses.json").toFile(), items);
        } catch (IOException e) {
            System.out.println("Failed to write courses.json: " + e.getMessage());
        }
    }

    private static Teacher[] readTeachers() {
        Path file = Path.of("data", "teachers.json");
        if (!Files.exists(file)) {
            return new Teacher[0];
        }
        try {
            return MAPPER.readValue(file.toFile(), Teacher[].class);
        } catch (IOException e) {
            System.out.println("Failed to read teachers.json: " + e.getMessage());
            return new Teacher[0];
        }
    }

    private static void writeTeachers() {
        try {
            Files.createDirectories(Path.of("data"));
        } catch (IOException e) {
            System.out.println("Failed to create data directory: " + e.getMessage());
        }
        int count = 0;
        for (Teacher teacher : University.teachers) {
            if (teacher != null) {
                count++;
            }
        }
        Teacher[] items = new Teacher[count];
        int index = 0;
        for (Teacher teacher : University.teachers) {
            if (teacher != null) {
                items[index++] = teacher;
            }
        }

        try {
            MAPPER.writeValue(Path.of("data", "teachers.json").toFile(), items);
        } catch (IOException e) {
            System.out.println("Failed to write teachers.json: " + e.getMessage());
        }
    }

    private static Room[] readRooms() {
        Path file = Path.of("data", "rooms.json");
        if (!Files.exists(file)) {
            return new Room[0];
        }
        try {
            return MAPPER.readValue(file.toFile(), Room[].class);
        } catch (IOException e) {
            System.out.println("Failed to read rooms.json: " + e.getMessage());
            return new Room[0];
        }
    }

    private static void writeRooms() {
        try {
            Files.createDirectories(Path.of("data"));
        } catch (IOException e) {
            System.out.println("Failed to create data directory: " + e.getMessage());
        }
        int count = 0;
        for (Room room : University.rooms) {
            if (room != null) {
                count++;
            }
        }
        Room[] items = new Room[count];
        int index = 0;
        for (Room room : University.rooms) {
            if (room != null) {
                items[index++] = room;
            }
        }

        try {
            MAPPER.writeValue(Path.of("data", "rooms.json").toFile(), items);
        } catch (IOException e) {
            System.out.println("Failed to write rooms.json: " + e.getMessage());
        }
    }

    private static OtherStaff[] readStaffs() {
        Path file = Path.of("data", "staffs.json");
        if (!Files.exists(file)) {
            return new OtherStaff[0];
        }
        try {
            return MAPPER.readValue(file.toFile(), OtherStaff[].class);
        } catch (IOException e) {
            System.out.println("Failed to read staffs.json: " + e.getMessage());
            return new OtherStaff[0];
        }
    }

    private static void writeStaffs() {
        try {
            Files.createDirectories(Path.of("data"));
        } catch (IOException e) {
            System.out.println("Failed to create data directory: " + e.getMessage());
        }
        int count = 0;
        for (OtherStaff staff : University.staffs) {
            if (staff != null) {
                count++;
            }
        }
        OtherStaff[] items = new OtherStaff[count];
        int index = 0;
        for (OtherStaff staff : University.staffs) {
            if (staff != null) {
                items[index++] = staff;
            }
        }

        try {

            MAPPER.writeValue(Path.of("data", "staffs.json").toFile(), items);
        } catch (IOException e) {
            System.out.println("Failed to write staffs.json: " + e.getMessage());
        }
    }
}