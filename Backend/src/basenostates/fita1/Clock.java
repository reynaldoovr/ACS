package basenostates.fita1;

import java.util.Observable;
import java.util.Timer;
import java.util.TimerTask;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// Clock class sends notifications to all registered observers(e.g., doors in unlock shortly state).
// The Singleton pattern say that the class will have unique instance with private constructor
// and ensure a single instance that manages time synchronization across the system.
// The use of Observer pattern helps separate the clock's behavior from the objects it affects.
// This allows easy modification if we want to notify more objects in the future.
public class Clock extends Observable {
  private static final Logger logger = LoggerFactory.getLogger(Clock.class);
  private final Timer timer;
  private static Clock instance = null; //Singleton pattern

  private Clock() {
    timer = new Timer(true);
    logger.info("Clock instance created and Timer initialized");
  }

  public static Clock getInstance() {
    if (instance == null) { //lazy initialization
      instance = new Clock();
      logger.info("Clock singleton instance created.");
    }
    return instance;
  }

  public void startClock() {
    logger.info("Clock stated.");
    TimerTask task = new TimerTask() {
      @Override
      public void run() {
        logger.debug("Clock ticked and notifying observers");
        setChanged();
        notifyObservers(); //Notification to all observers "doors at unlock_shortly"
      }
    };
    timer.scheduleAtFixedRate(task, 0, 1000);
    logger.info("Clock scheduled to tick every second.");
  }
}
