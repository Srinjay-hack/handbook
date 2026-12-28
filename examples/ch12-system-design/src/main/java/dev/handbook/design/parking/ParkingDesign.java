package dev.handbook.design.parking;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

/** Q250: atomic single-JVM parking allocation and exit, with injected pricing. */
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
      Objects.requireNonNull(vehicle, "vehicle");
      int selected=-1;
      for(int i=0;i<spots.size();i++)
        if(!occupied.containsKey(i)&&spots.get(i).ordinal()>=vehicle.ordinal() &&
           (selected<0||spots.get(i).ordinal()<spots.get(selected).ordinal()))selected=i;
      if(selected<0)return Optional.empty();
      Ticket ticket=new Ticket("T"+ids.incrementAndGet(),selected,vehicle,now);
      occupied.put(selected,ticket);return Optional.of(ticket);
    }
    public synchronized long exit(Ticket t,long now,Pricing pricing){
      Objects.requireNonNull(t,"ticket");
      Objects.requireNonNull(pricing,"pricing");
      if(!t.equals(occupied.get(t.spot())))throw new IllegalStateException("not active");
      // Price first: an exception must not consume the ticket.
      long charged=pricing.cents(Math.max(0,now-t.entryMillis()));
      if(charged<0)throw new IllegalArgumentException("negative charge");
      occupied.remove(t.spot());
      return charged;
    }
    public synchronized int active(){return occupied.size();}
  }
}
