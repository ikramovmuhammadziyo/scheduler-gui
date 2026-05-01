package hot.coffee.scheduler.util.checker;


import hot.coffee.scheduler.enums.Positions;

public class StaffPositionChecker {
    public static boolean isValid(String position) {
        if (position == null) { System.out.println("Position can't be null"); return false; }
        else if (position.isEmpty()) { System.out.println("Position can't be empty"); return false; }
        position = position.toUpperCase();

        for (Positions validPosition : Positions.values()) { if (position.equals(validPosition.name())) return true; }
        System.out.println("Status is incorrect: '" + position + "' is not a valid university title");
        System.out.print("Valid statues: ");
        for (Positions validPosition : Positions.values()) { System.out.print(validPosition + ","); }
        System.out.println();
        return false;
    }
}