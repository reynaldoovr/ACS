package basenostates.fita2;

import java.util.ArrayList;

import basenostates.fita1.Area;
import basenostates.fita1.Door;
import basenostates.fita1.Partition;
import basenostates.fita1.Space;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


// Implements the Visitor pattern to collect all doors within a building's area hierarchy.
// Visits each partition and spaces, recursively traversing the Composite structure
// to find and gather doors. The visitor separates the logic for door collection.
public class DoorCollectorVisitor implements Visitor {
  private static final Logger logger = LoggerFactory.getLogger(DoorCollectorVisitor.class);
  private final ArrayList<Door> doors = new ArrayList<>();

  public DoorCollectorVisitor() {
  }

  public ArrayList<Door> getDoors() {
    return doors;
  }

  @Override
  public void visitPartition(Partition partition) {
    logger.debug("Visiting Partition: " + partition.getId());
    for (Area area : partition.getAreas()) {
      area.acceptVisitor(this);
    }
  }

  public void visitSpace(Space space) {
    logger.debug("Visiting Space: " + space.getId());
    for (Door door : space.getDoors()) {
      doors.add(door);
      logger.debug("Collected door: " + door.getId() + " from space: " + space.getId());
    }
    logger.info("Collected doors from spaces " + space.getId() + ": " + doors);
  }
}
