package dev.handbook.patterns.structural;
import java.util.Objects;
/** Adapts a legacy supplier API to the application's stable gateway interface. */
public final class AdapterPattern{
 private AdapterPattern(){}
 public interface GovernmentGateway{String submit(String invoiceId);}
 public static final class LegacyGovernmentClient{
  public String pushDocument(String documentId,int countryCode){
   return "legacy-"+countryCode+"-"+documentId;
  }
 }
 public static final class IndiaGatewayAdapter implements GovernmentGateway{
  private final LegacyGovernmentClient client;
  public IndiaGatewayAdapter(LegacyGovernmentClient client){this.client=Objects.requireNonNull(client);}
  public String submit(String invoiceId){
   if(invoiceId==null||invoiceId.isBlank())throw new IllegalArgumentException("invoice");
   return client.pushDocument(invoiceId,91);
  }
 }
}