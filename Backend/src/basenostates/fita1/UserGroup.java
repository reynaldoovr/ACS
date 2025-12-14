package basenostates.fita1;

import basenostates.fita2.AreaFinderVisitor;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// This class represents a group of users with define permissions,access to specific areas,
// the actions can do and his work schedule. Each group has a name, a list of actions they
// are allowed to perform, and a schedule that defines when they are authorized to act.
// The class provides methods to validate user permissions, access rights to spaces,
// and compliance with work schedules.

@SuppressWarnings("checkstyle:LineLength")
public class UserGroup {

  private static final Logger logger = LoggerFactory.getLogger(UserGroup.class);
  private final String name;
  private final ArrayList<String> actions;
  private final List<User> users;
  private final ArrayList<Area> areas;
  private final Schedule schedule;

  public UserGroup(String name, ArrayList<String> actions, ArrayList<Area> areas, Schedule schedule) {
    this.name = name;
    this.actions = actions;
    this.areas = areas;
    this.schedule = schedule;
    this.users = new ArrayList<>();
  }

  public void addUser(User user) {
    users.add(user);
  }

  public List<User> getUsers() {
    return users;
  }

  public boolean hasPermission(String permission) {
    return actions.contains(permission);
  }

  public String getName() {
    logger.debug("Retrieving name of UserGroup: " + name);
    return name;
  }

  public boolean canBeInSpace(Space space) {
    logger.debug("Checking if group " + name + " has access to space " + space.getId());
    for (Area area : areas) {
      if (area == null) {
        logger.warn("Null area found in the list for group.");
      } else {
        logger.debug("Group " + name + " has access to area : " + area.getId());
      }
    }
    boolean result = areas.contains(space);
    if (result) {
      logger.info("Group " + name + " has access to space " + space.getId());
    } else {
      logger.warn("Group " + name + " does not have access to space " + space.getId());
    }
    return result;
  }

  public boolean isInWorkSchedule(LocalDateTime requestDateTime) {
    logger.debug("Checking if group " + name + " is within work schedule at " + requestDateTime);
    boolean withinSchedule = schedule.isWithinSchedule(requestDateTime);
    if (withinSchedule) {
      logger.info("Group " + name + " is within work schedule at " + requestDateTime);
    } else {
      logger.warn("Group " + name + " is now within work schedule at " + requestDateTime);
    }
    return withinSchedule;
  }

  public boolean isActionAuthorized(String action, Space space, LocalDateTime requestDateTime) {
    logger.info("Verifying if action '" + action + " ' is authorized for space " + space.getId() + " at " + requestDateTime);

    boolean hasPermission = hasPermission(action);
    logger.debug("Permission check for action: " + action + "': " + hasPermission);

    boolean canBeInSpace = canBeInSpace(space);
    logger.debug("User can access space " + space.getId() + ": " + canBeInSpace);

    boolean isWithinSchedule = isInWorkSchedule(requestDateTime);
    logger.debug("User is within work schedule at " + requestDateTime + ": " + isWithinSchedule);

    boolean authorized = hasPermission && canBeInSpace && isWithinSchedule;
    logger.info("Authorization result for group " + name + " to perform action " + action + " in space " + space.getId() + ": " + authorized);
    return authorized;
  }

  public ArrayList<Space> getSpaces() {
    logger.debug("Getting spaces accessible by group: " + name);
    AreaFinderVisitor areaFinder = new AreaFinderVisitor(null);
    for (Area area : areas) {
      area.acceptVisitor(areaFinder);
    }
    ArrayList<Space> spaces = areaFinder.getSpaces();
    logger.info("Spaces accessible by group " + name + ": " + spaces);
    return spaces;
  }

  @Override
  public String toString() {
    return "UserGroup{name=' " + name + " ,permissions=" + actions + ", users=" + users + '}';
  }
}
