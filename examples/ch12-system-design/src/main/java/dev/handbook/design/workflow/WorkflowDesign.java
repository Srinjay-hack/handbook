package dev.handbook.design.workflow;

import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.function.*;

/** Q251: standalone, single-JVM learning model. */
public final class WorkflowDesign {
  private WorkflowDesign() {}

public static final class Workflow {
    public record Task(String id,List<String> prerequisites,Runnable action) {}
    private final Executor executor;
    public Workflow(Executor executor){this.executor=executor;}
    public void run(List<Task> tasks) {
      Map<String,Task> byId=new HashMap<>();
      for(Task t:tasks)if(byId.putIfAbsent(t.id(),t)!=null)throw new IllegalArgumentException("duplicate task");
      Map<String,CompletableFuture<Void>> futures=new HashMap<>();
      Set<String> visiting=new HashSet<>();
      for(Task t:tasks)build(t.id(),byId,futures,visiting);
      CompletableFuture.allOf(futures.values().toArray(new CompletableFuture<?>[0])).join();
    }
    private CompletableFuture<Void> build(String id,Map<String,Task> tasks,
        Map<String,CompletableFuture<Void>> done,Set<String> visiting) {
      if(done.containsKey(id))return done.get(id);
      Task task=tasks.get(id);if(task==null)throw new IllegalArgumentException("missing "+id);
      if(!visiting.add(id))throw new IllegalArgumentException("dependency cycle");
      var deps=new ArrayList<CompletableFuture<Void>>();
      for(String d:task.prerequisites())deps.add(build(d,tasks,done,visiting));
      visiting.remove(id);
      CompletableFuture<Void> f=CompletableFuture.allOf(deps.toArray(new CompletableFuture<?>[0]))
        .thenRunAsync(task.action(),executor);
      done.put(id,f);return f;
    }
  }
}
