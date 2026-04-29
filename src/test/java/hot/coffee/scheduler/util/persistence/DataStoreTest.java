package hot.coffee.scheduler.util.persistence;

import hot.coffee.scheduler.model.Room;
import hot.coffee.scheduler.model.University;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class DataStoreTest {
    @Test
    void saveAndLoadRooms(@TempDir Path tempDir) {
        System.setProperty("scheduler.data.dir", tempDir.toString());

        University.rooms = new Room[3];
        Room room = new Room();
        room.setNumber((short) 101);
        room.setCapacity((byte) 30);
        room.setDescription("Lab");
        room.setBusy(false);
        University.rooms[0] = room;

        DataStore.saveRooms();

        University.rooms = new Room[3];
        DataStore.loadRooms();

        assertNotNull(University.rooms[0]);
        assertEquals(101, University.rooms[0].getNumber());
        assertEquals(30, University.rooms[0].getCapacity());
    }
}

