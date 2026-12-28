package dev.handbook.coding;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.*;
import java.util.stream.*;
/** Independent coding exercise Q240. */
public final class Q240ImmutableDto {
  private Q240ImmutableDto(){}
public record Line(String sku,long cents){}
  public record InvoiceDto(String id,List<Line> lines){
    public InvoiceDto{
      Objects.requireNonNull(id);if(id.isBlank())throw new IllegalArgumentException("id");
      lines=List.copyOf(lines);
    }
  }
}
