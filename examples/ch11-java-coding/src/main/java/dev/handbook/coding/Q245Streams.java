package dev.handbook.coding;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.*;
import java.util.stream.*;
/** Independent coding exercise Q245. */
public final class Q245Streams {
  private Q245Streams(){}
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
}
