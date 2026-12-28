package dev.handbook.patterns.behavioral;
import java.util.*;
/** Fixed import algorithm with subclass-provided parser. */
public final class TemplateMethodPattern{
 private TemplateMethodPattern(){}
 public static abstract class ImportTemplate{
  private final List<String> saved;
  protected ImportTemplate(List<String> saved){this.saved=Objects.requireNonNull(saved);}
  protected abstract String parse(String source);
  public final String importDocument(String source){
   if(source==null||source.isBlank())throw new IllegalArgumentException("payload");
   String invoice=Objects.requireNonNull(parse(source));
   if(invoice.isBlank())throw new IllegalArgumentException("parsed invoice empty");
   saved.add(invoice);return invoice;
  }
 }
 public static final class CsvImporter extends ImportTemplate{
  public CsvImporter(List<String> saved){super(saved);}
  protected String parse(String source){return source.split(",",-1)[0].trim();}
 }
 public static final class TaggedImporter extends ImportTemplate{
  public TaggedImporter(List<String> saved){super(saved);}
  protected String parse(String source){if(!source.startsWith("ID:"))throw new IllegalArgumentException();return source.substring(3).trim();}
 }
}