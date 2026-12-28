package dev.handbook.patterns.structural;
import java.util.*;
/** Access-control proxy; in production authorization must also be server-side. */
public final class ProxyPattern{
 private ProxyPattern(){}
 public interface InvoiceReader{String find(String tenant,String invoiceId);}
 public interface TenantPolicy{boolean permitted(String caller,String tenant);}
 public static final class ProtectedReader implements InvoiceReader{
  private final InvoiceReader delegate;private final TenantPolicy policy;private final String principal;
  public ProtectedReader(InvoiceReader delegate,TenantPolicy policy,String principal){
   this.delegate=Objects.requireNonNull(delegate);this.policy=Objects.requireNonNull(policy);
   this.principal=Objects.requireNonNull(principal);
  }
  public String find(String tenant,String id){
   if(!policy.permitted(principal,tenant))throw new SecurityException("tenant denied");
   return delegate.find(tenant,id);
  }
 }
}