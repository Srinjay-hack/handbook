package dev.handbook.patterns.creational;
import java.util.Objects;
/** Subclasses choose a product implementation without caller conditionals. */
public final class FactoryMethodPattern {
 private FactoryMethodPattern(){}
 public interface Formatter {String format(String reference);}
 public static abstract class Exporter {
  protected abstract Formatter createFormatter();
  public final String export(String ref){return createFormatter().format(Objects.requireNonNull(ref));}
 }
 public static final class JsonExporter extends Exporter {
  @Override protected Formatter createFormatter(){return ref->"{\"reference\":\""+ref.replace("\\","\\\\").replace("\"","\\\"")+"\"}";}
 }
 public static final class CsvExporter extends Exporter {
  @Override protected Formatter createFormatter(){return ref->"\""+ref.replace("\"","\"\"")+"\"";}
 }
}