package dev.handbook.coding;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.*;
import java.util.stream.*;
/** Independent coding exercise Q234. */
public final class Q234HashMapKey {
  private Q234HashMapKey(){}
static class MutableKey {
    int id;MutableKey(int id){this.id=id;}
    @Override public int hashCode(){return id;}
    @Override public boolean equals(Object o){return o instanceof MutableKey other && other.id==id;}
  }
  public static boolean mutatedKeyDisappears(){
    var key=new MutableKey(1);Map<MutableKey,String> map=new HashMap<>();map.put(key,"value");
    key.id=2;return map.get(key)==null&&map.size()==1;
  }
}
