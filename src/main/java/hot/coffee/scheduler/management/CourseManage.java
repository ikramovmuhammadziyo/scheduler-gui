package hot.coffee.scheduler.management;

import hot.coffee.scheduler.model.Course;
import hot.coffee.scheduler.model.University;
import hot.coffee.scheduler.util.InputReader;
import hot.coffee.scheduler.util.persistence.DataStore;

public class CourseManage implements CRUD {
    private final InputReader inputReader = InputReader.instance;

    @Override
    public void add() {
        System.out.print("Enter course id: ");
        String id = inputReader.readLine();

        System.out.print("Enter course name: ");
        String name = inputReader.readLine();

        System.out.print("Enter course's credits: ");
        byte credits = inputReader.readByte();

        System.out.print("Enter course's sessions per week: ");
        byte sessionsPerWeek = inputReader.readByte();

        int i = 0;

        Course course = new Course();

        course.setCode(id);
        course.setName(name);
        course.setCredits(credits);
        course.setSessionsPerWeek(sessionsPerWeek);

        while (University.courses[i] != null) {
            i++;
        }
        University.courses[i] = course;
        DataStore.saveCourses();
    }

    @Override
    public void remove() {
        printAll();

        System.out.println("Enter the index:");
        int index = inputReader.readInt();

        University.courses[index] = null;
        DataStore.saveCourses();
    }

    @Override
    public void printAll() {
        System.out.println("Staff List:");
        for (int i = 0; i < University.courses.length; i++) {
            Course course = University.courses[i];

            if (course != null) {
                System.out.println(i + "." + course.toString());
            }
        }
    }
}