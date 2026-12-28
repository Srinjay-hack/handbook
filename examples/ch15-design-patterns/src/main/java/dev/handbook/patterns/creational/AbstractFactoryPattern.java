package dev.handbook.patterns.creational;
import java.util.*;
/** Creates matched families of country-specific validators and submission ports. */
public final class AbstractFactoryPattern {
 private AbstractFactoryPattern(){}
 public interface Validator {boolean valid(String taxId);}
 public interface Gateway {String submit(String invoiceId);}
 public interface CountryFactory {Validator validator();Gateway gateway();}
 public static final class IndiaFactory implements CountryFactory{
  public Validator validator(){return tax->tax!=null&&tax.startsWith("IN-");}
  public Gateway gateway(){return invoice->"IN:"+invoice;}
 }
 public static final class EuropeFactory implements CountryFactory{
  public Validator validator(){return tax->tax!=null&&tax.startsWith("EU-");}
  public Gateway gateway(){return invoice->"EU:"+invoice;}
 }
 public static String process(CountryFactory factory,String taxId,String invoiceId){
  Objects.requireNonNull(factory);
  if(!factory.validator().valid(taxId))throw new IllegalArgumentException("invalid country tax id");
  return factory.gateway().submit(Objects.requireNonNull(invoiceId));
 }
}