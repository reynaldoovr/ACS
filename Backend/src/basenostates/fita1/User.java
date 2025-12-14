package basenostates.fita1;


import java.time.LocalDateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// Represents a user in the system, identified by their name and credential.
// A user belongs to a UserGroup, which determines their permissions and schedule.
// Provides methods to check authorization for actions in spaces, access to
// specific spaces and schedule compliance. This system follows RBAC.

public class User {

  private static final Logger logger = LoggerFactory.getLogger(User.class);
  private final String name;
  private final String credential;
  private final UserGroup userGroup;

  @SuppressWarnings("checkstyle:LineLength")
  public User(String name, String credential, UserGroup userGroup) {
    this.name = name;
    this.credential = credential;
    this.userGroup = userGroup;
    logger.info("Created user: " + name + " with credential " + credential + " .Belongs to UserGroup: " + userGroup.getName());

  }

  public String getCredential() {
    logger.debug("Retrieving credential for user: " + name);
    return credential;
  }

  @SuppressWarnings("checkstyle:LineLength")
  public boolean canDoAction(String action, Space space, LocalDateTime requestDateTime) {
    logger.debug("Checking if user " + name + " can perform action " + action + " in space " + space.getId() + " at " + requestDateTime);
    boolean isAuthorized = userGroup.isActionAuthorized(action, space, requestDateTime);
    logger.info("Authorization result for user " + name + " to perform action " + action + " in space " + space.getId() + " : " + isAuthorized);
    return isAuthorized;
  }

  //
  @SuppressWarnings("checkstyle:LineLength")
  public boolean canBeInSpace(Space space) {
    logger.debug("Checking if user " + name + " can access space " + space.getId());
    boolean canAccess = userGroup.canBeInSpace(space);
    logger.info("Access result for user " + name + " to space " + space.getId() + " : " + canAccess);
    return canAccess;
  }

  @SuppressWarnings("checkstyle:LineLength")
  public boolean canSendRequest(LocalDateTime requestDateTime) {
    logger.debug("Checking if user " + name + " can send a request at " + requestDateTime);
    boolean withinSchedule = userGroup.isInWorkSchedule(requestDateTime);
    logger.info("Schedule check result for user " + name + " at " + requestDateTime + " : " + withinSchedule);
    return withinSchedule;
  }

  @Override
  public String toString() {
    logger.debug("Converting user " + name + " to string");
    return "User{name=" + name + ", credential=" + credential + "}";
  }
}
