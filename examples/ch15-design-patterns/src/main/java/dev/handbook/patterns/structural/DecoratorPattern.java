package dev.handbook.patterns.structural;
import java.util.*;
/** Audit decorator adds a cross-cutting action without changing Sender. */
public final class DecoratorPattern {
 private DecoratorPattern(){}
 public interface Sender{String send(String id);}
 public static final class BasicSender implements Sender{
  public String send(String id){return "sent:"+Objects.requireNonNull(id);}
 }
 public static final class AuditedSender implements Sender{
  private final Sender delegate;private final List<String> audit;
  public AuditedSender(Sender delegate,List<String> audit){
   this.delegate=Objects.requireNonNull(delegate);this.audit=Objects.requireNonNull(audit);
  }
  public String send(String id){String receipt=delegate.send(id);audit.add(id);return receipt;}
 }
}