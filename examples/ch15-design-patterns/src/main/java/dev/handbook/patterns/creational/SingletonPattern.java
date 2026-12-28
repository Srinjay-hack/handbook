package dev.handbook.patterns.creational;
import java.util.concurrent.atomic.AtomicLong;
/** Single JVM enum singleton, unrelated to Spring singleton scope or cluster uniqueness. */
public final class SingletonPattern {
 private SingletonPattern(){}
 public enum Sequence {
  INSTANCE;
  private final AtomicLong value=new AtomicLong();
  public long next(){return value.incrementAndGet();}
 }
}