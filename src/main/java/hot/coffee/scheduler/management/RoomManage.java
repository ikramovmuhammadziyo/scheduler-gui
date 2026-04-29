package hot.coffee.scheduler.management;


import hot.coffee.scheduler.model.Room;
import hot.coffee.scheduler.model.University;
import hot.coffee.scheduler.util.InputReader;
import hot.coffee.scheduler.util.persistence.DataStore;

public class RoomManage implements CRUD {
    private static final InputReader inputReader = InputReader.instance;

    public void add() {
        System.out.print("Enter room's number: ");
        short number = inputReader.readShort();

        System.out.print("Enter room's capacity: ");
        byte capacity = inputReader.readByte();

        System.out.print("Enter room's description: ");
        String description = inputReader.readLine();

        System.out.print("Enter room's busyness: ");
        boolean isBusy = inputReader.readBoolean();

        Room room = new Room();
        room.setNumber(number);
        room.setCapacity(capacity);
        room.setDescription(description);
        room.setBusy(isBusy);

        int i = 0;
        while (University.rooms[i] != null) {
            i++;
        }

        University.rooms[i] = room;
        DataStore.saveRooms();
    }

    public void remove() {
        printAll();

        System.out.println("Enter the index:");
        int index = inputReader.readInt();

        University.rooms[index] = null;
        DataStore.saveRooms();
    }

    public void printAll() {
        Room[] rooms = University.rooms;

        System.out.println("Room List:");
        for (int i = 0; i < rooms.length; i++) {
            Room room = rooms[i];

            if (room != null) {
                System.out.println(i + "." + room.toString());
            }
        }
    }
}