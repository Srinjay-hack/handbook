package dev.handbook.patterns.behavioral;
import java.util.*;
/** Explicit allowed state transitions instead of relying on enum ordinal ordering. */
public final class StatePattern {
 private StatePattern(){}
 public enum Status{DRAFT,SUBMITTED,ACCEPTED,REJECTED}
 public static final class InvoiceWorkflow{
  private static final Map<Status,Set<Status>> EDGES=Map.of(
   Status.DRAFT,EnumSet.of(Status.SUBMITTED),
   Status.SUBMITTED,EnumSet.of(Status.ACCEPTED,Status.REJECTED),
   Status.ACCEPTED,EnumSet.noneOf(Status.class),
   Status.REJECTED,EnumSet.noneOf(Status.class));
  private Status status=Status.DRAFT;
  public synchronized Status status(){return status;}
  public synchronized void move(Status next){
   if(next==null||!EDGES.get(status).contains(next))throw new IllegalStateException("invalid transition");
   status=next;
  }
 }
}