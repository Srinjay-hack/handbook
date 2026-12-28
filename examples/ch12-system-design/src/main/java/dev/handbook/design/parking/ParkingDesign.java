package dev.handbook.design.parking;

import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.function.*;

/** Q250: standalone, single-JVM learning model. */
public final class ParkingDesign {
  private ParkingDesign() {}

public enum Size { SMALL, MEDIUM, LARGE }
  public record Ticket(String id,int spot,Size vehicle,long entryMillis) {}
  public interface Pricing { long cents(long parkedMillis); }
  public static final class ParkingLot {
    private final List<Size> spots;
    private final Map<Integer,Ticket> occupied=new HashMap<>();
    private final AtomicLong ids=new AtomicLong();
    public ParkingLot(List<Size> sizes){spots=List.copyOf(sizes);}
    public synchronized Optional<Ticket> enter(Size vehicle,long now) {
      int selected=-1;
      for(int i=0;i<spots.size();i++)
        if(!occupied.containsKey(i)&&spots.get(i).ordinal()>=vehicle.ordinal() &&
           (selected<0||spots.get(i).ordinal()<spots.get(selected).ordinal()))selected=i;
      if(selected<0)return Optional.empty();
      Ticket ticket=new Ticket("T"+ids.incrementAndGet(),selected,vehicle,now);
      occupied.put(selected,ticket);return Optional.of(ticket);
    }
    public synchronized long exit(Ticket t,long now,Pricing pricing){
      if(!t.equals(occupied.get(t.spot())))throw new IllegalStateException("not active");
      occupied.remove(t.spot());
      return pricing.cents(Math.max(0,now-t.entryMillis()));
    }
    public synchronized int active(){return occupied.size();}
  }
}
