package hot.coffee.scheduler;

import hot.coffee.scheduler.app.Scheduler;
import hot.coffee.scheduler.ui.SchedulerApp;

import java.util.Scanner;

public class Main {
//    private static final String PASSWORD = "1234";
//    private static final byte MAX_ATTEMPTS = 3;
//
//    public static void main(String[] args) {
//        Scanner scanner = new Scanner(System.in);
//        byte attempts = 0;
//
//        do {
//            System.out.print("Enter password: ");
//            String passwordEntered = scanner.next();
//
//            if (passwordEntered.equals(Main.PASSWORD)) {
//                Scheduler.start();
//                break;
//            } else {
//                System.out.println("Oops! Password is wrong!!!");
//                attempts++;
//                System.out.println("You have " + (MAX_ATTEMPTS - attempts) + " more attempts");
//            }
//
//        } while (attempts < MAX_ATTEMPTS);
//    }

    static void main() {
        SchedulerApp.launch();
    }
}
