# Graphs — Java DSA Problems

[Chapter 14](README.md) · [Runnable Java 17 source](../../examples/ch14-dsa/src/main/java/dev/handbook/dsa/graphs/GraphsProblems.java) · [JUnit tests](../../examples/ch14-dsa/src/test/java/dev/handbook/dsa/graphs/GraphsProblemsTest.java)

**Caveat:** Several trie prompts intentionally present baseline implementations and discuss trie optimizations as interview follow-ups. Complexity is for the **actual Java method shown**, not a hypothetical faster implementation. The graphs chapter uses BFS, DFS, Dijkstra and DSU; edge data is assumed well formed.

## Q367. BFS shortest path unweighted

**Problem:** Implement BFS shortest path unweighted, documenting data constraints and output conventions.

**Brute-force alternative:** Enumerate simple paths exponentially.

**Runnable Java 17 method:**

```java
public static int bfsDistance(int n,int[][] edges,int source,int dest) {
    List<List<Integer>> g=graph(n,edges,false);
    int[] dist=new int[n];
    Arrays.fill(dist,-1);
    Queue<Integer> q=new ArrayDeque<>();
    q.add(source);
    dist[source]=0;
    while(!q.isEmpty()) {
        int u=q.remove();
        if(u==dest)return dist[u];
        for(int v:g.get(u))if(dist[v]==-1) {
            dist[v]=dist[u]+1;
            q.add(v);
        }
    }
    return -1;
}
```

**Explanation / dry run:** 0 reaches 1 and 3, then 1 reaches 2 at distance 2.

**Complexity of this implementation:** O(V+E) time and O(V+E) adjacency storage.

**Edge cases and common mistakes:** Check empty inputs, disconnected parts, repeated data, null constraints, overflow and mutable input. For trie-related exercises explicitly distinguish a simple reference implementation from a true trie-optimized approach.

**JUnit verification:** `assertTrue(bfsDistance(4,new int[][]{{0,1},{1,2},{0,3}},0,2)==2);`

**Interview follow-up:** Why does BFS not work for weighted shortest paths?

---

## Q368. DFS count components

**Problem:** Implement DFS count components, documenting data constraints and output conventions.

**Brute-force alternative:** For each vertex check connectivity to all others repeatedly.

**Runnable Java 17 method:**

```java
public static int components(int n,int[][] edges) {
    List<List<Integer>> g=graph(n,edges,false);
    boolean[] seen=new boolean[n];
    int count=0;
    for(int i=0;i<n;i++)if(!seen[i]) {
        count++;
        Deque<Integer> st=new ArrayDeque<>();
        st.push(i);
        seen[i]=true;
        while(!st.isEmpty()) {
            int u=st.pop();
            for(int v:g.get(u))if(!seen[v]) {
                seen[v]=true;
                st.push(v);
            }
        }
    }
    return count;
}
```

**Explanation / dry run:** 0,1,2 form component 1; 3,4 form component 2.

**Complexity of this implementation:** O(V+E) time, O(V+E) graph and O(V) visited/stack.

**Edge cases and common mistakes:** Check empty inputs, disconnected parts, repeated data, null constraints, overflow and mutable input. For trie-related exercises explicitly distinguish a simple reference implementation from a true trie-optimized approach.

**JUnit verification:** `assertTrue(components(5,new int[][]{{0,1},{1,2},{3,4}})==2);`

**Interview follow-up:** How do union-find components compare for streaming edges?

---

## Q369. Course schedule topological order possible

**Problem:** Implement Course schedule topological order possible, documenting data constraints and output conventions.

**Brute-force alternative:** Try all course permutations factorial time.

**Runnable Java 17 method:**

```java
public static boolean canFinish(int n,int[][] prerequisites) {
    int[][] e=new int[prerequisites.length][2];
    for(int i=0;i<e.length;i++) {
        e[i][0]=prerequisites[i][1];
        e[i][1]=prerequisites[i][0];
    }
    List<List<Integer>> g=graph(n,e,true);
    int[] indeg=new int[n];
    for(int[] edge:e)indeg[edge[1]]++;
    Queue<Integer> q=new ArrayDeque<>();
    for(int i=0;i<n;i++)if(indeg[i]==0)q.add(i);
    int visited=0;
    while(!q.isEmpty()) {
        int u=q.remove();
        visited++;
        for(int v:g.get(u))if(--indeg[v]==0)q.add(v);
    }
    return visited==n;
}
```

**Explanation / dry run:** Prerequisite 0→1: indegree0 0, pop 0 then 1; both visited.

**Complexity of this implementation:** O(V+E) time, O(V+E) space.

**Edge cases and common mistakes:** Check empty inputs, disconnected parts, repeated data, null constraints, overflow and mutable input. For trie-related exercises explicitly distinguish a simple reference implementation from a true trie-optimized approach.

**JUnit verification:** `assertTrue(canFinish(2,new int[][]{{1,0}}) && !canFinish(2,new int[][]{{1,0},{0,1}}));`

**Interview follow-up:** How do you produce the actual topological order?

---

## Q370. Bipartite graph

**Problem:** Implement Bipartite graph, documenting data constraints and output conventions.

**Brute-force alternative:** Try every two-color assignment 2^V.

**Runnable Java 17 method:**

```java
public static boolean bipartite(int n,int[][] edges) {
    List<List<Integer>> g=graph(n,edges,false);
    int[] color=new int[n];
    for(int i=0;i<n;i++)if(color[i]==0) {
        Queue<Integer> q=new ArrayDeque<>();
        q.add(i);
        color[i]=1;
        while(!q.isEmpty()) {
            int u=q.remove();
            for(int v:g.get(u)) {
                if(color[v]==color[u])return false;
                if(color[v]==0) {
                    color[v]=-color[u];
                    q.add(v);
                }
            }
        }
    }
    return true;
}
```

**Explanation / dry run:** Even cycle admits alternating colors; odd triangle fails.

**Complexity of this implementation:** O(V+E) time and space.

**Edge cases and common mistakes:** Check empty inputs, disconnected parts, repeated data, null constraints, overflow and mutable input. For trie-related exercises explicitly distinguish a simple reference implementation from a true trie-optimized approach.

**JUnit verification:** `assertTrue(bipartite(4,new int[][]{{0,1},{1,2},{2,3},{3,0}}) && !bipartite(3,new int[][]{{0,1},{1,2},{2,0}}));`

**Interview follow-up:** What about disconnected vertices and self-loops?

---

## Q371. Dijkstra shortest distance

**Problem:** Implement Dijkstra shortest distance, documenting data constraints and output conventions.

**Brute-force alternative:** Repeatedly relax all edges Bellman–Ford O(VE).

**Runnable Java 17 method:**

```java
public static long dijkstra(int n,int[][] edges,int src,int dest) {
    List<List<int[]>> g=new ArrayList<>();
    for(int i=0;i<n;i++)g.add(new ArrayList<>());
    for(int[] e:edges) {
        if(e[2]<0)throw new IllegalArgumentException();
        g.get(e[0]).add(new int[] {
            e[1],e[2]
        }
        );
    }
    long[] dist=new long[n];
    Arrays.fill(dist,Long.MAX_VALUE);
    dist[src]=0;
    PriorityQueue<long[]> pq=new PriorityQueue<>(Comparator.comparingLong(x->x[0]));
    pq.add(new long[] {
        0,src
    }
    );
    while(!pq.isEmpty()) {
        long[] x=pq.poll();
        int u=(int)x[1];
        if(x[0]!=dist[u])continue;
        for(int[] edge:g.get(u)) {
            int v=edge[0];
            long nd=x[0]+edge[1];
            if(nd<dist[v]) {
                dist[v]=nd;
                pq.add(new long[] {
                    nd,v
                }
                );
            }
        }
    }
    return dist[dest]==Long.MAX_VALUE?-1:dist[dest];
}
```

**Explanation / dry run:** 0→2 cost1, 2→1 cost1 beats direct 0→1 cost5.

**Complexity of this implementation:** O((V+E)log V) time, O(V+E) space, nonnegative weights.

**Edge cases and common mistakes:** Check empty inputs, disconnected parts, repeated data, null constraints, overflow and mutable input. For trie-related exercises explicitly distinguish a simple reference implementation from a true trie-optimized approach.

**JUnit verification:** `assertTrue(dijkstra(3,new int[][]{{0,1,5},{0,2,1},{2,1,1}},0,1)==2);`

**Interview follow-up:** Why does Dijkstra fail with negative weights?

---

## Q372. Union-find cycle undirected

**Problem:** Implement Union-find cycle undirected, documenting data constraints and output conventions.

**Brute-force alternative:** DFS cycle detection O(V+E).

**Runnable Java 17 method:**

```java
public static boolean unionCycle(int n,int[][] edges) {
    int[] parent=new int[n],size=new int[n];
    for(int i=0;i<n;i++) {
        parent[i]=i;
        size[i]=1;
    }
    for(int[] e:edges) {
        int a=find(parent,e[0]),b=find(parent,e[1]);
        if(a==b)return true;
        if(size[a]<size[b]) {
            int t=a;
            a=b;
            b=t;
        }
        parent[b]=a;
        size[a]+=size[b];
    }
    return false;
}
private static int find(int[] p,int x) {
    while(x!=p[x]) {
        p[x]=p[p[x]];
        x=p[x];
    }
    return x;
}
```

**Explanation / dry run:** 0–1 and 1–2 merge; edge 2–0 joins same root → cycle.

**Complexity of this implementation:** O(E α(V)) time, O(V) parent space.

**Edge cases and common mistakes:** Check empty inputs, disconnected parts, repeated data, null constraints, overflow and mutable input. For trie-related exercises explicitly distinguish a simple reference implementation from a true trie-optimized approach.

**JUnit verification:** `assertTrue(unionCycle(3,new int[][]{{0,1},{1,2},{2,0}}) && !unionCycle(3,new int[][]{{0,1},{1,2}}));`

**Interview follow-up:** How does duplicate undirected edge affect cycle detection?

---

## Q373. Number of islands

**Problem:** Implement Number of islands, documenting data constraints and output conventions.

**Brute-force alternative:** For every land cell check all cells for connectivity O((RC)²).

**Runnable Java 17 method:**

```java
public static int islands(char[][] grid) {
    int n=grid.length,count=0;
    for(int i=0;i<n;i++)for(int j=0;j<grid[i].length;j++)if(grid[i][j]=='1') {
        count++;
        Deque<int[]> q=new ArrayDeque<>();
        q.push(new int[] {
            i,j
        }
        );
        grid[i][j]='0';
        while(!q.isEmpty()) {
            int[] p=q.pop();
            for(int[] d:new int[][] {
                {
                    1,0
                }
                , {
                    -1,0
                }
                , {
                    0,1
                }
                , {
                    0,-1
                }
            }
            ) {
                int r=p[0]+d[0],c=p[1]+d[1];
                if(r>=0&&r<n&&c>=0&&c<grid[r].length&&grid[r][c]=='1') {
                    grid[r][c]='0';
                    q.push(new int[] {
                        r,c
                    }
                    );
                }
            }
        }
    }
    return count;
}
```

**Explanation / dry run:** Top-left three 1s connect, bottom-right 1 separate → 2.

**Complexity of this implementation:** O(RC) time and O(RC) worst stack; mutates grid.

**Edge cases and common mistakes:** Check empty inputs, disconnected parts, repeated data, null constraints, overflow and mutable input. For trie-related exercises explicitly distinguish a simple reference implementation from a true trie-optimized approach.

**JUnit verification:** `assertTrue(islands(new char[][]{{'1','1','0'},{'0','1','0'},{'0','0','1'}})==2);`

**Interview follow-up:** How to avoid input mutation and handle diagonals?

---

## Q374. Flood fill

**Problem:** Implement Flood fill, documenting data constraints and output conventions.

**Brute-force alternative:** Repeated full-grid scans for matching connected cells.

**Runnable Java 17 method:**

```java
public static int[][] flood(int[][] image,int sr,int sc,int color) {
    int old=image[sr][sc];
    if(old==color)return image;
    Deque<int[]> st=new ArrayDeque<>();
    st.push(new int[] {
        sr,sc
    }
    );
    image[sr][sc]=color;
    while(!st.isEmpty()) {
        int[] x=st.pop();
        for(int[] d:new int[][] {
            {
                1,0
            }
            , {
                -1,0
            }
            , {
                0,1
            }
            , {
                0,-1
            }
        }
        ) {
            int r=x[0]+d[0],c=x[1]+d[1];
            if(r>=0&&r<image.length&&c>=0&&c<image[r].length&&image[r][c]==old) {
                image[r][c]=color;
                st.push(new int[] {
                    r,c
                }
                );
            }
        }
    }
    return image;
}
```

**Explanation / dry run:** Starting at (0,0), adjacent 1s recolor to 2; isolated 0 stays.

**Complexity of this implementation:** O(RC) time and O(RC) stack, mutates input.

**Edge cases and common mistakes:** Check empty inputs, disconnected parts, repeated data, null constraints, overflow and mutable input. For trie-related exercises explicitly distinguish a simple reference implementation from a true trie-optimized approach.

**JUnit verification:** `assertTrue(Arrays.deepEquals(flood(new int[][]{{1,1},{1,0}},0,0,2),new int[][]{{2,2},{2,0}}));`

**Interview follow-up:** Why must old==new return immediately?

---

