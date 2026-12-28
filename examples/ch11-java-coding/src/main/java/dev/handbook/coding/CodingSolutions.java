package dev.handbook.coding;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.*;
import java.util.stream.*;

public final class CodingSolutions {
  private CodingSolutions(){}

  // Q229: dynamic dispatch versus static hiding.
  static class Parent { String instance(){return "P-instance";} static String stat(){return "P-static";} }
  static class Child extends Parent { @Override String instance(){return "C-instance";} static String stat(){return "C-static";} }
  public static String dispatch(){Parent p=new Child();return p.instance()+" "+p.stat();}

  // Q230: overload selected by compile-time argument type.
  static String f(Object o){return "Object";}static String f(String s){return "String";}
  public static String overloadNull(){return f(null);}
  public static String overloadObjectNull(){Object x=null;return f(x);}

  // Q231: legal narrower checked exception.
  static class ReaderParent {void read() throws java.io.IOException {}}
  static class ReaderChild extends ReaderParent {@Override void read() throws java.io.FileNotFoundException {}}

  // Q232/233: values versus identity.
  public static boolean[] stringEquality(){
    String a=new String("invoice"),b=new String("invoice");
    return new boolean[]{a==b,a.equals(b),a.intern()==b.intern()};
  }
  public static boolean boxed127Identity(){Integer a=127,b=127;return a==b;}
  public static boolean boxed128Value(){Integer a=128,b=128;return a.equals(b);}

  // Q234: mutable map key.
  static class MutableKey {
    int id;MutableKey(int id){this.id=id;}
    @Override public int hashCode(){return id;}
    @Override public boolean equals(Object o){return o instanceof MutableKey other && other.id==id;}
  }
  public static boolean mutatedKeyDisappears(){
    var key=new MutableKey(1);Map<MutableKey,String> map=new HashMap<>();map.put(key,"value");
    key.id=2;return map.get(key)==null&&map.size()==1;
  }

  // Q235: fixed-size array view.
  public static String arrayViewMutation(){
    String[] raw={"a","b"};List<String> list=Arrays.asList(raw);
    list.set(0,"x");
    try {list.add("c");throw new AssertionError("unexpected add");}
    catch(UnsupportedOperationException expected){return raw[0];}
  }

  // Q236: reuse of terminal stream.
  public static boolean streamCannotBeReused(){
    Stream<Integer> s=Stream.of(1,2,3);s.count();
    try{s.findFirst();return false;}
    catch(IllegalStateException expected){return true;}
  }

  // Q237: eager orElse.
  public static int[] optionalEagerness(){
    AtomicInteger count=new AtomicInteger();
    Optional.of("present").orElse(expensive(count));
    Optional.of("present").orElseGet(()->expensive(count));
    return new int[]{count.get()};
  }
  private static String expensive(AtomicInteger c){c.incrementAndGet();return "fallback";}

  // Q238: finally overrides return.
  public static int finallyReturn(){try{return 1;}finally{return 2;}}

  // Q239 generic singly linked list.
  public static final class Linked<T> {
    private static final class Node<T>{T value;Node<T> next;Node(T v,Node<T> n){value=v;next=n;}}
    private Node<T> head;private int size;
    public int size(){return size;}
    public void insert(int index,T value){
      if(index<0||index>size)throw new IndexOutOfBoundsException(index);
      if(index==0)head=new Node<>(value,head);
      else{Node<T> previous=node(index-1);previous.next=new Node<>(value,previous.next);}
      size++;
    }
    public T delete(int index){
      if(index<0||index>=size)throw new IndexOutOfBoundsException(index);
      T deleted;
      if(index==0){deleted=head.value;head=head.next;}
      else{Node<T> prev=node(index-1);deleted=prev.next.value;prev.next=prev.next.next;}
      size--;return deleted;
    }
    public T get(int index){return node(index).value;}
    private Node<T> node(int i){
      if(i<0||i>=size)throw new IndexOutOfBoundsException(i);
      Node<T> n=head;while(i-->0)n=n.next;return n;
    }
  }

  // Q240 immutable record with immutable element records.
  public record Line(String sku,long cents){}
  public record InvoiceDto(String id,List<Line> lines){
    public InvoiceDto{
      Objects.requireNonNull(id);if(id.isBlank())throw new IllegalArgumentException("id");
      lines=List.copyOf(lines);
    }
  }

  // Q241 local TTL cache. Expiration is lazy; cleanup() releases idle expired entries.
  public static final class TtlCache<K,V> {
    private record Entry<V>(V value,long deadline){}
    private final ConcurrentHashMap<K,Entry<V>> map=new ConcurrentHashMap<>();
    private final long ttlNanos;
    public TtlCache(Duration ttl){
      Objects.requireNonNull(ttl);
      if(ttl.isZero()||ttl.isNegative()||ttl.compareTo(Duration.ofDays(1))>0)
        throw new IllegalArgumentException("ttl must be >0 and <=1 day");
      ttlNanos=ttl.toNanos();
    }
    public void put(K key,V value){map.put(Objects.requireNonNull(key),
      new Entry<>(Objects.requireNonNull(value),System.nanoTime()+ttlNanos));}
    public V get(K key){
      Entry<V> v=map.computeIfPresent(key,(k,old)->
        System.nanoTime()-old.deadline>=0?null:old);
      return v==null?null:v.value;
    }
    public void cleanup(){map.entrySet().removeIf(e->System.nanoTime()-e.getValue().deadline>=0);}
    public int size(){return map.size();}
  }

  // Q242 alternation via intrinsic monitor, spurious wakeup-safe predicate.
  public static List<Integer> alternating(int max) throws InterruptedException {
    if(max<0)throw new IllegalArgumentException();
    Object lock=new Object();int[] next={1};List<Integer> result=new ArrayList<>();
    Thread odd=new Thread(()->printParity(lock,next,result,max,1));
    Thread even=new Thread(()->printParity(lock,next,result,max,0));
    odd.start();even.start();odd.join();even.join();return result;
  }
  private static void printParity(Object lock,int[] next,List<Integer> out,int max,int parity){
    synchronized(lock){
      while(true){
        while(next[0]<=max&&next[0]%2!=parity)
          try{lock.wait();}catch(InterruptedException e){
            Thread.currentThread().interrupt();lock.notifyAll();return;
          }
        if(next[0]>max){lock.notifyAll();return;}
        out.add(next[0]++);lock.notifyAll();
      }
    }
  }

  // Q243 bounded producer consumer, one producer + consumer, sentinel shutdown.
  public static List<Integer> producerConsumer(List<Integer> values) throws InterruptedException {
    BlockingQueue<Integer> queue=new ArrayBlockingQueue<>(2);
    int poison=Integer.MIN_VALUE;
    if(values.contains(poison))throw new IllegalArgumentException("sentinel reserved");
    List<Integer> output=new ArrayList<>();
    Thread producer=new Thread(()->{
      try {for(int value:values)queue.put(value);queue.put(poison);}
      catch(InterruptedException e){Thread.currentThread().interrupt();}
    });
    Thread consumer=new Thread(()->{
      try {while(true){int value=queue.take();if(value==poison)return;output.add(value);}}
      catch(InterruptedException e){Thread.currentThread().interrupt();}
    });
    consumer.start();producer.start();producer.join();consumer.join();return output;
  }

  // Q244 local atomic CAS; cluster-wide requires conditional DB update.
  public static final class Inventory {
    private final AtomicInteger remaining;
    public Inventory(int quantity){if(quantity<0)throw new IllegalArgumentException();
      remaining=new AtomicInteger(quantity);}
    public boolean reserve(){
      while(true){int old=remaining.get();if(old==0)return false;
        if(remaining.compareAndSet(old,old-1))return true;}
    }
    public int remaining(){return remaining.get();}
  }

  // Q245 UTF-16-safe first unique and employee aggregation.
  public record Employee(String dept,int salary){}
  public static OptionalInt firstUnique(String text) {
    Map<Integer,Long> frequencies=text.codePoints().boxed().collect(
      Collectors.groupingBy(Function.identity(),LinkedHashMap::new,Collectors.counting()));
    return frequencies.entrySet().stream().filter(e->e.getValue()==1)
      .mapToInt(Map.Entry::getKey).findFirst();
  }
  public static Map<String,Long> byDept(List<Employee> employees) {
    return employees.stream().collect(Collectors.groupingBy(Employee::dept,Collectors.counting()));
  }
  public static OptionalInt secondDistinctSalary(List<Employee> employees) {
    return employees.stream().mapToInt(Employee::salary).distinct().boxed()
      .sorted(Comparator.reverseOrder()).skip(1).mapToInt(Integer::intValue).findFirst();
  }
  public static OptionalInt secondDistinctSalaryLinear(List<Employee> employees){
    Integer first=null,second=null;
    for(Employee e:employees){
      int s=e.salary();
      if(first==null||s>first){
        if(first!=null&&!first.equals(s))second=first;
        first=s;
      }else if(s!=first&&(second==null||s>second))second=s;
    }
    return second==null?OptionalInt.empty():OptionalInt.of(second);
  }

  // Q246 custom collector: legal isolated StringBuilder partial states.
  public static Collector<String,StringBuilder,String> joined(){
    return Collector.of(StringBuilder::new,
      (a,s)->{if(a.length()>0)a.append(",");a.append(s);},
      (a,b)->{if(b.length()>0){if(a.length()>0)a.append(",");a.append(b);}return a;},
      StringBuilder::toString);
  }

  // Q248 local demonstration only. DB UNIQUE + transaction needed in production.
  public static final class IdempotentInbox {
    private final ConcurrentHashMap<String,String> seen=new ConcurrentHashMap<>();
    public boolean process(String id,String payloadHash) {
      Objects.requireNonNull(id);Objects.requireNonNull(payloadHash);
      String old=seen.putIfAbsent(id,payloadHash);
      if(old!=null&&!old.equals(payloadHash))throw new IllegalArgumentException("conflicting payload");
      return old==null;
    }
  }
}
