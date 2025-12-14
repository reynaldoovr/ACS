package basenostates.fita1;


import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// Manages user groups, their permissions, accessible areas and work schedules.
// Implements the Singleton pattern to ensure a single instance oversees group
// creation and user management. Predefines administrator, manager and employee groups
// with permissions and schedules tailored to their roles. Facilities the assignment of
// users to groups and provides methods to verify user credentials and access permissions.

public class DirectoryUserGroups {
  private static final Logger logger = LoggerFactory.getLogger(DirectoryUserGroups.class);
  private static ArrayList<UserGroup> userGroups;

  private static DirectoryUserGroups uniqueInstance = null;

  public static DirectoryUserGroups getInstance() {
    if (uniqueInstance == null) {
      uniqueInstance = new DirectoryUserGroups();
    }
    return uniqueInstance;
  }

  @SuppressWarnings({"checkstyle:LineLength", "checkstyle:VariableDeclarationUsageDistance"})
  public void makeUserGroups() {
    logger.info("Initializing user groups with his permissions");
    ArrayList<String> adminPermissions = new ArrayList<>();
    adminPermissions.add("open");
    adminPermissions.add("close");
    adminPermissions.add("lock");
    adminPermissions.add("unlock");
    adminPermissions.add("unlock_shortly");

    ArrayList<String> managerPermissions = new ArrayList<>();
    managerPermissions.add("open");
    managerPermissions.add("close");
    managerPermissions.add("unlock_shortly");

    ArrayList<String> employeePermissions = new ArrayList<>();
    employeePermissions.add("open");
    employeePermissions.add("close");

    logger.info("Assigning spaces to the admin");
    ArrayList<Area> allAreas = new ArrayList<>();
    addAreaIfExists(allAreas, "parking");
    addAreaIfExists(allAreas, "hall");
    addAreaIfExists(allAreas, "room1");
    addAreaIfExists(allAreas, "room2");
    addAreaIfExists(allAreas, "corridor");
    addAreaIfExists(allAreas, "room3");
    addAreaIfExists(allAreas, "IT");
    addAreaIfExists(allAreas, "exterior");
    addAreaIfExists(allAreas, "stairs");

    logger.info("Assigning spaces to the manager");
    ArrayList<Area> managerAreas = new ArrayList<>();
    addAreaIfExists(managerAreas, "parking");
    addAreaIfExists(managerAreas, "hall");
    addAreaIfExists(managerAreas, "room1");
    addAreaIfExists(managerAreas, "room2");
    addAreaIfExists(managerAreas, "corridor");
    addAreaIfExists(managerAreas, "room3");
    addAreaIfExists(managerAreas, "IT");
    addAreaIfExists(managerAreas, "exterior");
    addAreaIfExists(managerAreas, "stairs");

    logger.info("Assigning spaces to the employees");
    ArrayList<Area> employeeAreas = new ArrayList<>();
    addAreaIfExists(employeeAreas, "room1");
    addAreaIfExists(employeeAreas, "room2");
    addAreaIfExists(employeeAreas, "hall");
    addAreaIfExists(employeeAreas, "room3");
    addAreaIfExists(employeeAreas, "corridor");
    addAreaIfExists(employeeAreas, "IT");
    addAreaIfExists(employeeAreas, "exterior");
    addAreaIfExists(employeeAreas, "stairs");
    addAreaIfExists(employeeAreas, "parking");

    ArrayList<DayOfWeek> workDays = new ArrayList<>();
    workDays.add(DayOfWeek.MONDAY);
    workDays.add(DayOfWeek.TUESDAY);
    workDays.add(DayOfWeek.WEDNESDAY);
    workDays.add(DayOfWeek.THURSDAY);
    workDays.add(DayOfWeek.FRIDAY);

    logger.info("Assigning schedules to user groups");
    Schedule adminSchedule = new Schedule(LocalDate.now(), LocalDate.now().plusYears(1), workDays, LocalTime.of(8, 0), LocalTime.of(18, 0));
    Schedule managerSchedule = new Schedule(LocalDate.now(), LocalDate.now().plusYears(1), workDays, LocalTime.of(9, 0), LocalTime.of(17, 0));
    Schedule employeeSchedule = new Schedule(LocalDate.now(), LocalDate.now().plusYears(1), workDays, LocalTime.of(9, 0), LocalTime.of(17, 0));

    UserGroup adminGroup = new UserGroup("Administrators", adminPermissions, allAreas, adminSchedule);
    UserGroup managerGroup = new UserGroup("Managers", managerPermissions, managerAreas, managerSchedule);
    UserGroup employeeGroup = new UserGroup("Employees", employeePermissions, employeeAreas, employeeSchedule);

    adminGroup.addUser(new User("Ana", "11343", adminGroup));

    managerGroup.addUser(new User("Marta", "05827", managerGroup));
    managerGroup.addUser(new User("Manel", "95783", managerGroup));

    employeeGroup.addUser(new User("Ernest", "74984", employeeGroup));
    employeeGroup.addUser(new User("Eulalia", "43295", employeeGroup));

    userGroups = new ArrayList<>();
    userGroups.add(adminGroup);
    userGroups.add(managerGroup);
    userGroups.add(employeeGroup);

    logger.info("User groups initialized successfully with " + userGroups.size() + "groups");
  }

  public static User findUserByCredential(String credential) {
    logger.debug("Searching for user with credential: " + credential);
    for (UserGroup group : userGroups) {
      for (User user : group.getUsers()) {
        if (user.getCredential().equals(credential)) {
          logger.info("User found: " + user);
          return user;
        }
      }
    }
    logger.warn("User with credential: " + credential + " not found");
    return null;
  }

  //we add areas to personal (admin, manager, employees)
  //addAreaIfExists(managerAreas, "parking")
  private static void addAreaIfExists(ArrayList<Area> areaList, String areaId) {
    logger.debug("Attempting to add area with ID: " + areaId);
    Area area = DirectoryAreas.findAreaById(areaId);
    if (area != null) {
      areaList.add(area);
      logger.info("Added area with ID: " + areaId + "to the list");
    } else {
      logger.warn("Error: Area with id " + areaId + " not found,skipping");
    }
  }

}

