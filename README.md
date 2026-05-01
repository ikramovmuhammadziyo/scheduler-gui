# Scheduler GUI

## Run (JavaFX)
Use Maven to launch the GUI:

```bash
./mvnw javafx:run
```

Default password: `1234`.

## Data persistence
This app stores data as JSON files in the `data/` folder by default.

- Cohorts: `data/cohorts.json`
- Courses: `data/courses.json`
- Teachers: `data/teachers.json`
- Rooms: `data/rooms.json`
- Staff: `data/staffs.json`

You can override the data directory with:

- JVM system property: `-Dscheduler.data.dir=path/to/data`

## Tests
Run the persistence smoke test with Maven:

```
./mvnw test
```
# scheduler-gui
