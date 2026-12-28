package dev.handbook.design.notification;

import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.function.*;

/** Q257: standalone, single-JVM learning model. */
public final class NotificationDesign {
  private NotificationDesign() {}

public interface Channel { void send(String destination,String text); }
  public static final class TransientDeliveryException extends RuntimeException {}
  public static final class Notifications {
    private final Map<String,Channel> channels;
    public Notifications(Map<String,Channel> channels){this.channels=Map.copyOf(channels);}
    public void send(String channel,String destination,String text,int maxAttempts) {
      if(maxAttempts<1)throw new IllegalArgumentException();
      Channel adapter=channels.get(channel);
      if(adapter==null)throw new IllegalArgumentException("unknown channel");
      for(int i=1;;i++){
        try{adapter.send(destination,text);return;}
        catch(TransientDeliveryException ex){if(i==maxAttempts)throw ex;}
      }
    }
  }
}
