package dev.handbook.patterns.behavioral;
import java.util.*;
/** Encapsulates a job invocation as a command object; no persistent delivery. */
public final class CommandPattern {
 private CommandPattern(){}
 public interface Command{String id();void execute();}
 public static final class Executor{
  private final Set<String> processed=new HashSet<>();
  public synchronized boolean dispatch(Command cmd){
   Objects.requireNonNull(cmd);
   if(processed.contains(cmd.id()))return false;
   cmd.execute();
   processed.add(cmd.id());
   return true;
  }
  public synchronized int successfulCommands(){return processed.size();}
 }
 public record SubmitInvoice(String id,Runnable action) implements Command{
  public SubmitInvoice{Objects.requireNonNull(id);Objects.requireNonNull(action);}
  public void execute(){action.run();}
 }
}