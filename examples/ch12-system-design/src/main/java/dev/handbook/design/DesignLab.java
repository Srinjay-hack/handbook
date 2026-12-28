package dev.handbook.design;

import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.function.*;

/** Java 17 interview reference models; local-JVM guarantees only unless otherwise stated. */
public final class DesignLab {
  private DesignLab() {}

  // Q249 Strategy + registry
  public record Payment(String requestId,long cents) {}
  public record Receipt(String provider,String reference) {}
  public interface PaymentStrategy { Receipt charge(Payment payment); }
  public static final class PaymentRegistry {
    private final Map<String,PaymentStrategy> providers;
    public PaymentRegistry(Map<String,PaymentStrategy> providers){this.providers=Map.copyOf(providers);}
    public Receipt pay(String provider,Payment payment) {
      if(payment.cents()<=0||payment.requestId().isBlank())throw new IllegalArgumentException();
      PaymentStrategy strategy=providers.get(provider);
      if(strategy==null)throw new IllegalArgumentException("unknown provider");
      return strategy.charge(payment);
    }
  }

  // Q250 compatible parking with one synchronized aggregate per lot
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

  // Q251 dependency DAG: supports fan-out and fan-in
  public static final class Workflow {
    public record Task(String id,List<String> prerequisites,Runnable action) {}
    private final Executor executor;
    public Workflow(Executor executor){this.executor=executor;}
    public void run(List<Task> tasks) {
      Map<String,Task> byId=new HashMap<>();
      for(Task t:tasks)if(byId.putIfAbsent(t.id(),t)!=null)throw new IllegalArgumentException("duplicate task");
      Map<String,CompletableFuture<Void>> futures=new HashMap<>();
      Set<String> visiting=new HashSet<>();
      for(Task t:tasks)build(t.id(),byId,futures,visiting);
      CompletableFuture.allOf(futures.values().toArray(new CompletableFuture<?>[0])).join();
    }
    private CompletableFuture<Void> build(String id,Map<String,Task> tasks,
        Map<String,CompletableFuture<Void>> done,Set<String> visiting) {
      if(done.containsKey(id))return done.get(id);
      Task task=tasks.get(id);if(task==null)throw new IllegalArgumentException("missing "+id);
      if(!visiting.add(id))throw new IllegalArgumentException("dependency cycle");
      var deps=new ArrayList<CompletableFuture<Void>>();
      for(String d:task.prerequisites())deps.add(build(d,tasks,done,visiting));
      visiting.remove(id);
      CompletableFuture<Void> f=CompletableFuture.allOf(deps.toArray(new CompletableFuture<?>[0]))
        .thenRunAsync(task.action(),executor);
      done.put(id,f);return f;
    }
  }

  // Q252 MVCC-like snapshots; serializes multi-key writes, not distributed transactions
  public static final class SnapshotStore<K,V> {
    private final Map<K,NavigableMap<Long,V>> histories=new HashMap<>();
    private long revision;
    public synchronized long put(K key,V value) {
      Objects.requireNonNull(key);
      histories.computeIfAbsent(key,k->new TreeMap<>()).put(++revision,value);
      return revision;
    }
    public synchronized long snapshot(){return revision;}
    public synchronized V get(K key,long version) {
      var history=histories.get(key);if(history==null)return null;
      var entry=history.floorEntry(version);return entry==null?null:entry.getValue();
    }
  }

  // Q253 scheduled jobs and best-effort interruption, not durable
  public static final class JobScheduler implements AutoCloseable {
    private final ScheduledExecutorService timer=Executors.newSingleThreadScheduledExecutor();
    private final ExecutorService workers=Executors.newCachedThreadPool();
    private final Map<String,ScheduledFuture<?>> jobs=new ConcurrentHashMap<>();
    public void schedule(String id,Runnable work,Duration delay,Duration timeout) {
      if(delay.isNegative()||timeout.isNegative()||timeout.isZero())throw new IllegalArgumentException();
      if(jobs.containsKey(id))throw new IllegalArgumentException("duplicate id");
      ScheduledFuture<?> scheduled=timer.schedule(()->{
        Future<?> running=workers.submit(work);
        try{running.get(timeout.toNanos(),TimeUnit.NANOSECONDS);}
        catch(TimeoutException e){running.cancel(true);}
        catch(ExecutionException e){/* report to durable error store in production */}
        catch(InterruptedException e){running.cancel(true);Thread.currentThread().interrupt();}
        finally{jobs.remove(id);}
      },delay.toNanos(),TimeUnit.NANOSECONDS);
      ScheduledFuture<?> previous=jobs.putIfAbsent(id,scheduled);
      if(previous!=null){scheduled.cancel(false);throw new IllegalArgumentException("duplicate id");}
    }
    public int pending(){return jobs.size();}
    public void close(){timer.shutdownNow();workers.shutdownNow();}
  }

  // Q254 strictly local read slots; repo callable must not escape without releasing
  public static final class ReadQuota {
    private final Semaphore slots;
    public ReadQuota(int maximum){if(maximum<1)throw new IllegalArgumentException();slots=new Semaphore(maximum);}
    public <T> T read(Callable<T> query) throws Exception {
      if(!slots.tryAcquire())throw new RejectedExecutionException("read quota exceeded");
      try{return query.call();}finally{slots.release();}
    }
    public int available(){return slots.availablePermits();}
  }

  // Q255 seat ownership; local-JVM demonstration only
  public static final class TicketBooking {
    private final Set<String> booked=new HashSet<>();
    public synchronized boolean book(String show,String seat) {
      return booked.add(show+":"+seat);
    }
    public synchronized boolean isBooked(String show,String seat){return booked.contains(show+":"+seat);}
  }

  // Q256 multi-store inventory with synchronized all-or-nothing in one JVM
  public record StockKey(String store,String sku){}
  public static final class FoodInventory {
    private final Map<StockKey,Integer> units=new HashMap<>();
    public synchronized void set(StockKey k,int qty){if(qty<0)throw new IllegalArgumentException();units.put(k,qty);}
    public synchronized boolean reserve(Map<StockKey,Integer> request) {
      for(var e:request.entrySet())
        if(e.getValue()<=0||units.getOrDefault(e.getKey(),0)<e.getValue())return false;
      request.forEach((key,amount)->units.put(key,units.get(key)-amount));
      return true;
    }
    public synchronized int remaining(StockKey key){return units.getOrDefault(key,0);}
  }

  // Q257 channel adapters, transient-only retries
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

  // Q258 Fisher-Yates shuffle; previous navigates history
  public static final class MusicPlayer {
    private final List<String> songs;
    private final Random random;
    private List<String> cycle=List.of();
    private int nextIndex;
    private final Deque<String> history=new ArrayDeque<>();
    public MusicPlayer(List<String> songs,long seed){
      if(songs.isEmpty())throw new IllegalArgumentException();
      this.songs=List.copyOf(songs);this.random=new Random(seed);
      refill();
    }
    private void refill(){var copy=new ArrayList<>(songs);
      for(int i=copy.size()-1;i>0;i--)Collections.swap(copy,i,random.nextInt(i+1));
      cycle=copy;nextIndex=0;
    }
    public synchronized String next(){
      if(nextIndex==cycle.size())refill();
      String track=cycle.get(nextIndex++);history.push(track);return track;
    }
    public synchronized Optional<String> previous(){
      if(history.size()<2)return Optional.empty();
      history.pop();return Optional.of(history.peek());
    }
  }

  // Q259 local append-log with cursor; no broker durability or ACK semantics
  public record Event(long offset,String payload){}
  public static final class PubSub {
    private final List<Event> log=new ArrayList<>();
    private final Map<String,Integer> cursors=new HashMap<>();
    public synchronized void subscribe(String name){cursors.putIfAbsent(name,0);}
    public synchronized long publish(String payload){long off=log.size();log.add(new Event(off,payload));return off;}
    public synchronized List<Event> poll(String subscriber,int limit) {
      Integer from=cursors.get(subscriber);if(from==null)throw new IllegalArgumentException("unknown subscriber");
      return List.copyOf(log.subList(from,Math.min(log.size(),from+Math.max(0,limit))));
    }
    public synchronized void acknowledge(String subscriber,long nextOffset) {
      Integer old=cursors.get(subscriber);
      if(old==null||nextOffset<old||nextOffset>log.size())throw new IllegalArgumentException();
      cursors.put(subscriber,Math.toIntExact(nextOffset));
    }
  }

  // Q260 local invoice state and audit, not durable or across replicas
  public enum InvoiceStatus { ACCEPTED, SUBMITTED, CONFIRMED, FAILED }
  public record Audit(String invoiceId,InvoiceStatus status){}
  public static final class InvoicePipeline {
    private final Map<String,InvoiceStatus> state=new HashMap<>();
    private final List<Audit> audit=new ArrayList<>();
    public synchronized boolean accept(String key){
      if(state.containsKey(key))return false;
      state.put(key,InvoiceStatus.ACCEPTED);audit.add(new Audit(key,InvoiceStatus.ACCEPTED));return true;
    }
    public synchronized void transition(String key,InvoiceStatus status){
      InvoiceStatus old=state.get(key);if(old==null)throw new IllegalArgumentException("unknown");
      if(old==InvoiceStatus.CONFIRMED||old==InvoiceStatus.FAILED)throw new IllegalStateException("terminal");
      if(status.ordinal()<old.ordinal())throw new IllegalArgumentException("regression");
      state.put(key,status);audit.add(new Audit(key,status));
    }
    public synchronized List<Audit> history(){return List.copyOf(audit);}
  }

  // Q261 fixed-window local limiter; inject monotonic fake clock in tests
  public static final class RateLimiter {
    private record Bucket(long window,int count){}
    private final Map<String,Bucket> buckets=new HashMap<>();
    private final int limit;private final long windowNanos;private final LongSupplier ticker;
    public RateLimiter(int limit,Duration window,LongSupplier ticker){
      if(limit<1||window.isZero()||window.isNegative())throw new IllegalArgumentException();
      this.limit=limit;this.windowNanos=window.toNanos();this.ticker=ticker;
    }
    public synchronized boolean allow(String key){
      long now=ticker.getAsLong(),start=Math.floorDiv(now,windowNanos)*windowNanos;
      Bucket b=buckets.get(key);int count=(b==null||b.window()!=start)?0:b.count();
      if(count>=limit)return false;
      buckets.put(key,new Bucket(start,count+1));return true;
    }
  }

  // Q262 synchronized access-order LinkedHashMap; lazy expiry
  public static final class LruTtlCache<K,V> {
    private record Entry<V>(V value,long until){}
    private final int capacity;private final long ttlNanos;private final LongSupplier ticker;
    private final LinkedHashMap<K,Entry<V>> map=new LinkedHashMap<>(16,.75f,true);
    public LruTtlCache(int capacity,Duration ttl,LongSupplier ticker){
      if(capacity<1||ttl.isZero()||ttl.isNegative())throw new IllegalArgumentException();
      this.capacity=capacity;this.ttlNanos=ttl.toNanos();this.ticker=ticker;
    }
    public synchronized void put(K key,V value){
      map.put(key,new Entry<>(value,ticker.getAsLong()+ttlNanos));
      while(map.size()>capacity)map.remove(map.keySet().iterator().next());
    }
    public synchronized V get(K key){
      Entry<V> e=map.get(key);if(e==null)return null;
      if(ticker.getAsLong()-e.until()>=0){map.remove(key);return null;}
      return e.value();
    }
    public synchronized int size(){return map.size();}
  }
}
