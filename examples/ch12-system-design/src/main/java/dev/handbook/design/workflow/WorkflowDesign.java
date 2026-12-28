package dev.handbook.design.workflow;

import java.util.*;
import java.util.concurrent.*;
import java.util.function.*;

/** Q251: prevalidate a DAG before allowing any side effect to start. */
public final class WorkflowDesign {
  private WorkflowDesign() {}

  public static final class Workflow {
    public record Task(String id,List<String> prerequisites,Runnable action) {
      public Task {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("task ID");
        prerequisites = List.copyOf(prerequisites);
        Objects.requireNonNull(action, "action");
      }
    }

    private final Executor executor;
    public Workflow(Executor executor) { this.executor = Objects.requireNonNull(executor); }

    public void run(List<Task> tasks) {
      Map<String,Task> byId=new LinkedHashMap<>();
      for(Task t:tasks) {
        if(byId.putIfAbsent(t.id(),t)!=null)
          throw new IllegalArgumentException("duplicate task: "+t.id());
      }
      // First pass validates *all* dependencies and cycles, with zero execution.
      Map<String,Integer> colors=new HashMap<>();
      for(String id:byId.keySet())validate(id,byId,colors);
      // Second pass is allowed to schedule work only after a valid DAG.
      Map<String,CompletableFuture<Void>> done=new HashMap<>();
      for(String id:byId.keySet()) schedule(id,byId,done);
      CompletableFuture.allOf(done.values().toArray(new CompletableFuture<?>[0])).join();
    }

    private void validate(String id,Map<String,Task> tasks,Map<String,Integer> colors) {
      int color=colors.getOrDefault(id,0);
      if(color==1)throw new IllegalArgumentException("dependency cycle at "+id);
      if(color==2)return;
      Task t=tasks.get(id);
      if(t==null)throw new IllegalArgumentException("missing dependency "+id);
      colors.put(id,1);
      for(String dep:t.prerequisites())validate(dep,tasks,colors);
      colors.put(id,2);
    }

    private CompletableFuture<Void> schedule(String id,Map<String,Task> tasks,
      Map<String,CompletableFuture<Void>> done) {
      if(done.containsKey(id))return done.get(id);
      Task t=tasks.get(id);
      var dependencies=new ArrayList<CompletableFuture<Void>>();
      for(String dep:t.prerequisites())dependencies.add(schedule(dep,tasks,done));
      CompletableFuture<Void> f=CompletableFuture
        .allOf(dependencies.toArray(new CompletableFuture<?>[0]))
        .thenRunAsync(t.action(),executor);
      done.put(id,f);
      return f;
    }
  }
}
