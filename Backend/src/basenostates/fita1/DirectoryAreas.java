package basenostates.fita1;

import basenostates.fita2.AreaFinderVisitor;
import java.util.ArrayList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// This class initializes and manages the hierarchical structure of the building, including
// partitions, spaces and doors. Implements the Singleton pattern to ensure a single instance
// controls the access to areas and doors. Supports efficient search and traversal using the
// Visitor pattern for finding areas. Provides functionality to retrieve specific areas or
// doors by ID, and organizes areas without a parent separately.

public class DirectoryAreas {
  private static final Logger logger = LoggerFactory.getLogger(DirectoryAreas.class);
  private static Area rootArea;
  private static ArrayList<Door> allDoors;
  private static ArrayList<Area> areasWithoutFather;
  private static DirectoryAreas uniqueInstance = null;

  public static DirectoryAreas getInstance() {
    if (uniqueInstance == null) {
      uniqueInstance = new DirectoryAreas();
    }
    return uniqueInstance;
  }

  @SuppressWarnings("checkstyle:VariableDeclarationUsageDistance")
  public void makeAreas() {

    logger.info("Initializing areas and doors for the building");

    Partition building = new Partition("building", "Building", null);
    Partition basement = new Partition("basement", "Basement", building);
    Partition groundFloor = new Partition("ground_floor", "Ground Floor", building);
    Partition floor1 = new Partition("floor1", "First Floor", building);

    Space parking = new Space("parking", "Parking", basement);
    Space hall = new Space("hall", "Hall", groundFloor);
    Space room1 = new Space("room1", "Room 1", groundFloor);
    Space room2 = new Space("room2", "Room 2", groundFloor);
    Space corridor = new Space("corridor", "Corridor", floor1);
    Space room3 = new Space("room3", "Room 3", floor1);
    Space it = new Space("IT", "IT Dept", floor1);
    Space exterior = new Space("exterior", "Exterior", null);
    Space stairs = new Space("stairs", "Stairs", null);

    logger.debug("Creating doors and associating them with spaces");

    Door d1 = new Door("D1", exterior, parking);
    Door d2 = new Door("D2", stairs, parking);
    Door d3 = new Door("D3", exterior, hall);
    Door d4 = new Door("D4", stairs, hall);
    Door d5 = new Door("D5", hall, room1);
    Door d6 = new Door("D6", hall, room2);
    Door d7 = new Door("D7", stairs, corridor);
    Door d8 = new Door("D8", corridor, room3);
    Door d9 = new Door("D9", corridor, it);

    parking.setDoorGivingAccess(d1);
    parking.setDoorGivingAccess(d2);
    hall.setDoorGivingAccess(d3);
    hall.setDoorGivingAccess(d4);
    room1.setDoorGivingAccess(d5);
    room2.setDoorGivingAccess(d6);
    room3.setDoorGivingAccess(d7);
    corridor.setDoorGivingAccess(d8);
    it.setDoorGivingAccess(d9);

    logger.debug("Adding spaces to partitions.");

    basement.addArea(parking);
    groundFloor.addArea(hall);
    groundFloor.addArea(room1);
    groundFloor.addArea(room2);

    floor1.addArea(corridor);
    floor1.addArea(room3);
    floor1.addArea(it);

    building.addArea(basement);
    building.addArea(groundFloor);
    building.addArea(floor1);

    rootArea = building;

    logger.info("Building initialized and setting up areas and doors without parents.");

    /*
    allDoors = new ArrayList<>();
    allDoors.add(new Door("D1", exterior, parking));
    allDoors.add(new Door("D2", stairs, parking));
    allDoors.add(new Door("D3", exterior, hall));
    allDoors.add(new Door("D4", stairs, hall));
    allDoors.add(new Door("D5", hall, room1));
    allDoors.add(new Door("D6", hall, room2));
    allDoors.add(new Door("D7", stairs, corridor));
    allDoors.add(new Door("D8", corridor, room3));
    allDoors.add(new Door("D9", corridor, it));
    */

    allDoors = new ArrayList<>();
    allDoors.add(d1);
    allDoors.add(d2);
    allDoors.add(d3);
    allDoors.add(d4);
    allDoors.add(d5);
    allDoors.add(d6);
    allDoors.add(d7);
    allDoors.add(d8);
    allDoors.add(d9);

    areasWithoutFather = new ArrayList<>();
    areasWithoutFather.add(exterior);
    areasWithoutFather.add(stairs);

    logger.info("Areas and doors setup complete");
  }

  public static Area findAreaById(String id) {
    logger.debug("Searching for area with ID: " + id);
    AreaFinderVisitor visitor = new AreaFinderVisitor(id);

    if ("ROOT".equals(id)) {
      return rootArea;
    }

    if (rootArea != null) {
      rootArea.acceptVisitor(visitor);
    }

    if (visitor.getFoundArea() == null) {
      logger.warn("Area not found in hierarchy, searching in area without parents");
      for (Area area : areasWithoutFather) {
        area.acceptVisitor(visitor);
        if (visitor.getFoundArea() != null) {
          break; // stop searching if we found area
        }
      }
    }

    Area foundArea = visitor.getFoundArea();
    if (foundArea == null) {
      logger.warn("Area with ID: " + id + " not found");
    } else {
      logger.info("Found area with ID: " + id);
    }
    return foundArea;
  }

  public static Door findDoorById(String id) {
    logger.debug("Searching for door with ID: " + id);
    for (Door door : allDoors) {
      if (door.getId().equals(id)) {
        logger.info("Found door with ID: " + id);
        return door;
      }
    }
    logger.warn("Door with ID " + id + " not found");
    return null;
  }

  public static Area getRootArea() {
    return rootArea;
  }

  public static ArrayList<Door> getAllDoors () {
    return allDoors;
  }

}
