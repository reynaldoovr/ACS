package basenostates.fita1;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// Represents the work schedule for user groups,specifying the days and times when actions
// are allowed for performing actions. Ensures user actions are only authorized
// within the specified schedule. Validates if a given date and time falls within
// the configured range of allowed operations.

@SuppressWarnings("checkstyle:LineLength")
public class Schedule {
  private static final Logger logger = LoggerFactory.getLogger(Schedule.class);
  private final LocalDate startDate;
  private final LocalDate endDate;
  private final ArrayList<DayOfWeek> workDays;
  private final LocalTime startTime;
  private final LocalTime endTime;

  public Schedule(LocalDate startDate, LocalDate endDate, ArrayList<DayOfWeek> workDays, LocalTime startTime, LocalTime endTime) {
    this.startDate = startDate;
    this.endDate = endDate;
    this.workDays = workDays;
    this.startTime = startTime;
    this.endTime = endTime;
    logger.info("Start date: " + startDate + " ,End date: " + endDate + " ,work days: " + workDays + " ,start time:  " + startTime + " , end time: " + endTime);
  }

  @SuppressWarnings("checkstyle:VariableDeclarationUsageDistance")
  public boolean isWithinSchedule(LocalDateTime requestDateTime) {
    LocalDate today = requestDateTime.toLocalDate();
    LocalTime now = requestDateTime.toLocalTime();
    DayOfWeek dayOfWeek = today.getDayOfWeek();

    logger.debug("Checking if requestDateTime " + requestDateTime + " is within schedule.");

    if (today.isBefore(startDate) || today.isAfter(endDate)) {
      logger.warn("Request date " + today + " is not in the schedule range( " + startDate + " to " + endDate + " )");
      return false;
    }
    if (!workDays.contains(dayOfWeek)) {
      logger.warn("Day " + dayOfWeek + " is not within the allowed work days: " + workDays);
      return false;
    }
    boolean withinTime = now.isAfter(startTime) && now.isBefore(endTime);

    if (!withinTime) {
      logger.warn("Time " + now + " is outside the allowed range ( " + startTime + " to " + endTime + ").");
    }
    logger.info("RequestDateTime " + requestDateTime + " is within schedule: " + withinTime);
    return withinTime;
  }

}
