package hot.coffee.scheduler.management;

import hot.coffee.scheduler.model.Cohort;
import hot.coffee.scheduler.model.University;
import hot.coffee.scheduler.util.InputReader;
import hot.coffee.scheduler.util.persistence.DataStore;

public class CohortManage implements CRUD {
    private final InputReader inputReader = InputReader.instance;

    @Override
    public void add() {
        System.out.print("Enter cohort id: ");
        int id = inputReader.readInt();

        System.out.print("Enter cohort name: ");
        String name = inputReader.readLine();

        System.out.print("Enter cohort's major: ");
        String major = inputReader.readLine();

        System.out.print("Is cohort studying? (true/false): ");
        boolean isStudying = inputReader.readBoolean();

        Cohort cohort = new Cohort();

        cohort.setId(id);
        cohort.setName(name);
        cohort.setMajor(major);
        cohort.setStudying(isStudying);

        int i = 0;
        while (University.cohorts[i] != null) {
            i++;
        }

        University.cohorts[i] = cohort;
        DataStore.saveCohorts();
    }

    @Override
    public void remove() {
        printAll();

        System.out.println("Enter the index:");
        int index = inputReader.readInt();
        University.cohorts[index] = null;
        DataStore.saveCohorts();
    }

    @Override
    public void printAll() {
        System.out.println("Cohort List:");

        for (int i = 0; i < University.cohorts.length; i++) {
            Cohort cohort = University.cohorts[i];

            if (cohort != null) {
                System.out.println(i + "." + cohort.toString());
            }
        }
    }
}