package dev.handbook.coding;
import org.junit.jupiter.api.Test;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.*;
import static dev.handbook.coding.Q229Dispatch.*;
import static dev.handbook.coding.Q230Overloading.*;
import static dev.handbook.coding.Q231CheckedExceptions.*;
import static dev.handbook.coding.Q232StringBoxing.*;
import static dev.handbook.coding.Q234HashMapKey.*;
import static dev.handbook.coding.Q235ArrayView.*;
import static dev.handbook.coding.Q236StreamReuse.*;
import static dev.handbook.coding.Q237Optional.*;
import static dev.handbook.coding.Q238Finally.*;
import static dev.handbook.coding.Q239LinkedList.*;
import static dev.handbook.coding.Q240ImmutableDto.*;
import static dev.handbook.coding.Q241TtlCache.*;
import static dev.handbook.coding.Q242Alternation.*;
import static dev.handbook.coding.Q243ProducerConsumer.*;
import static dev.handbook.coding.Q244Inventory.*;
import static dev.handbook.coding.Q245Streams.*;
import static dev.handbook.coding.Q246Collector.*;
import static dev.handbook.coding.Q248Inbox.*;
import static org.junit.jupiter.api.Assertions.*;
class Q245Test {
@Test void q245Streams(){
    assertEquals('w',firstUnique("swiss").orElseThrow());
    assertEquals(0x1F600,firstUnique("a😀a").orElseThrow());
    var employees=List.of(new Employee("A",100),new Employee("B",200),
      new Employee("A",200),new Employee("A",150));
    assertEquals(3L,byDept(employees).get("A"));
    assertEquals(150,secondDistinctSalary(employees).orElseThrow());
    assertEquals(150,secondDistinctSalaryLinear(employees).orElseThrow());
    assertTrue(secondDistinctSalaryLinear(List.of(new Employee("A",5))).isEmpty());
  }
}
