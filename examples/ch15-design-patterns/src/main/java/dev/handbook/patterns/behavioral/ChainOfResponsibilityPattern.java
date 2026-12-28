package dev.handbook.patterns.behavioral;
import java.util.*;
/** A pipeline of independent request policies; each handler delegates on success. */
public final class ChainOfResponsibilityPattern{
 private ChainOfResponsibilityPattern(){}
 public record Request(String principal,String tenant,String invoice){}
 public interface Handler{String handle(Request request);}
 public static final class AuthHandler implements Handler{
  private final Handler next;
  public AuthHandler(Handler next){this.next=Objects.requireNonNull(next);}
  public String handle(Request r){
   if(r.principal()==null||r.principal().isBlank())throw new SecurityException("unauthenticated");
   return next.handle(r);
  }
 }
 public static final class TenantHandler implements Handler{
  private final Handler next;
  public TenantHandler(Handler next){this.next=Objects.requireNonNull(next);}
  public String handle(Request r){
   if(!r.principal().equals(r.tenant()))throw new SecurityException("tenant denied");
   return next.handle(r);
  }
 }
 public static final class TerminalHandler implements Handler{
  public String handle(Request r){return "accepted:"+r.invoice();}
 }
}