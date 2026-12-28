package dev.handbook.coding;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.*;
import java.util.stream.*;
/** Independent coding exercise Q231. */
public final class Q231CheckedExceptions {
  private Q231CheckedExceptions(){}
static class ReaderParent {void read() throws java.io.IOException {}}
  static class ReaderChild extends ReaderParent {@Override void read() throws java.io.FileNotFoundException {}}
}
