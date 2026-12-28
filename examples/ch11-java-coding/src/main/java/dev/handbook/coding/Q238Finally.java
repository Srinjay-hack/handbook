package dev.handbook.coding;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.*;
import java.util.stream.*;
/** Independent coding exercise Q238. */
public final class Q238Finally {
  private Q238Finally(){}
public static int finallyReturn(){try{return 1;}finally{return 2;}}
}
