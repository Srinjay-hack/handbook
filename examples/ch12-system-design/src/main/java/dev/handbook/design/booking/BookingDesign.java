package dev.handbook.design.booking;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/** Q255: single-JVM seat allocation only; a real cluster needs a DB constraint. */
public final class BookingDesign {
  private BookingDesign() {}

  public record SeatKey(String show, String seat) {
    public SeatKey {
      if (show == null || show.isBlank() || seat == null || seat.isBlank()) {
        throw new IllegalArgumentException("show and seat must be nonempty");
      }
    }
  }

  public static final class TicketBooking {
    private final Set<SeatKey> booked = new HashSet<>();

    public synchronized boolean book(String show, String seat) {
      return booked.add(new SeatKey(show, seat));
    }

    public synchronized boolean isBooked(String show, String seat) {
      return booked.contains(new SeatKey(show, seat));
    }
  }
}
