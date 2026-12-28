package dev.handbook.patterns.creational;
import java.util.*;
/** Explicit deep copy of mutable template contents; not Object.clone(). */
public final class PrototypePattern {
 private PrototypePattern(){}
 public static final class OrderTemplate{
  private final List<String> lines;
  public OrderTemplate(List<String> lines){this.lines=new ArrayList<>(lines);}
  public void add(String line){lines.add(Objects.requireNonNull(line));}
  public List<String> lines(){return List.copyOf(lines);}
  public OrderTemplate copy(){return new OrderTemplate(lines);}
 }
}