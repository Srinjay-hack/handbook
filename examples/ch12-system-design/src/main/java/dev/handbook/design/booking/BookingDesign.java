package dev.handbook.design.booking;

import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.function.*;

/** Q255: standalone, single-JVM learning model. */
public final class BookingDesign {
  private BookingDesign() {}

public static final class TicketBooking {
    private final Set<String> booked=new HashSet<>();
    public synchronized boolean book(String show,String seat) {
      return booked.add(show+":"+seat);
    }
    public synchronized boolean isBooked(String show,String seat){return booked.contains(show+":"+seat);}
  }
}
