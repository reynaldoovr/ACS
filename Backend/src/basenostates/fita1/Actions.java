package basenostates.fita1;

// Defines centralized constants for actions used in reader and area requests,
// ensuring consistency and preventing errors. These actions represent operations like locking,
// unlocking or opening doors and are crucial for managing access control in the system.

public final class Actions {
  // possible actions in reader and area requests
  public static final String LOCK = "lock";
  public static final String UNLOCK = "unlock";
  public static final String UNLOCK_SHORTLY = "unlock_shortly";
  // possible actions in door requests
  public static final String OPEN = "open";
  public static final String CLOSE = "close";
}
