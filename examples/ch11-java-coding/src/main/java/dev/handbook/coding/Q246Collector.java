package dev.handbook.coding;
import java.util.StringJoiner;
import java.util.stream.Collector;

/** Q246: an ordered collector that preserves empty strings and parallel partitions. */
public final class Q246Collector {
  private Q246Collector() {}

  public static Collector<String, StringJoiner, String> joined() {
    return Collector.of(
        () -> new StringJoiner(","),
        StringJoiner::add,
        StringJoiner::merge,
        StringJoiner::toString);
  }
}
