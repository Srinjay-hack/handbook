package dev.handbook.reliability.inbox;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
/** Educational in-memory dedupe only; production needs a database UNIQUE constraint. */
public final class Inbox {
  private final ConcurrentHashMap<String,String> hashes=new ConcurrentHashMap<>();
  public boolean accept(String id,String hash){
    Objects.requireNonNull(id);Objects.requireNonNull(hash);
    String old=hashes.putIfAbsent(id,hash);
    if(old!=null&&!old.equals(hash))throw new IllegalArgumentException("conflicting event");
    return old==null;
  }
  public int size(){return hashes.size();}
}