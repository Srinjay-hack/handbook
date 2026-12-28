package dev.handbook.dsa.graphs;
import java.util.*;
import java.util.stream.*;
/** Java 17 algorithms, 8 numbered exercises. */
public final class GraphsProblems{
private GraphsProblems(){}
private static List<List<Integer>> graph(int n,int[][] edges,boolean directed){List<List<Integer>> g=new ArrayList<>();for(int i=0;i<n;i++)g.add(new ArrayList<>());for(int[] e:edges){g.get(e[0]).add(e[1]);if(!directed)g.get(e[1]).add(e[0]);}return g;}
// Q367: BFS shortest path unweighted
public static int bfsDistance(int n,int[][] edges,int source,int dest){List<List<Integer>> g=graph(n,edges,false);int[] dist=new int[n];Arrays.fill(dist,-1);Queue<Integer> q=new ArrayDeque<>();q.add(source);dist[source]=0;while(!q.isEmpty()){int u=q.remove();if(u==dest)return dist[u];for(int v:g.get(u))if(dist[v]==-1){dist[v]=dist[u]+1;q.add(v);}}return -1;}

// Q368: DFS count components
public static int components(int n,int[][] edges){List<List<Integer>> g=graph(n,edges,false);boolean[] seen=new boolean[n];int count=0;for(int i=0;i<n;i++)if(!seen[i]){count++;Deque<Integer> st=new ArrayDeque<>();st.push(i);seen[i]=true;while(!st.isEmpty()){int u=st.pop();for(int v:g.get(u))if(!seen[v]){seen[v]=true;st.push(v);}}}return count;}

// Q369: Course schedule topological order possible
public static boolean canFinish(int n,int[][] prerequisites){int[][] e=new int[prerequisites.length][2];for(int i=0;i<e.length;i++){e[i][0]=prerequisites[i][1];e[i][1]=prerequisites[i][0];}List<List<Integer>> g=graph(n,e,true);int[] indeg=new int[n];for(int[] edge:e)indeg[edge[1]]++;Queue<Integer> q=new ArrayDeque<>();for(int i=0;i<n;i++)if(indeg[i]==0)q.add(i);int visited=0;while(!q.isEmpty()){int u=q.remove();visited++;for(int v:g.get(u))if(--indeg[v]==0)q.add(v);}return visited==n;}

// Q370: Bipartite graph
public static boolean bipartite(int n,int[][] edges){List<List<Integer>> g=graph(n,edges,false);int[] color=new int[n];for(int i=0;i<n;i++)if(color[i]==0){Queue<Integer> q=new ArrayDeque<>();q.add(i);color[i]=1;while(!q.isEmpty()){int u=q.remove();for(int v:g.get(u)){if(color[v]==color[u])return false;if(color[v]==0){color[v]=-color[u];q.add(v);}}}}return true;}

// Q371: Dijkstra shortest distance
public static long dijkstra(int n,int[][] edges,int src,int dest){List<List<int[]>> g=new ArrayList<>();for(int i=0;i<n;i++)g.add(new ArrayList<>());for(int[] e:edges){if(e[2]<0)throw new IllegalArgumentException();g.get(e[0]).add(new int[]{e[1],e[2]});}long[] dist=new long[n];Arrays.fill(dist,Long.MAX_VALUE);dist[src]=0;PriorityQueue<long[]> pq=new PriorityQueue<>(Comparator.comparingLong(x->x[0]));pq.add(new long[]{0,src});while(!pq.isEmpty()){long[] x=pq.poll();int u=(int)x[1];if(x[0]!=dist[u])continue;for(int[] edge:g.get(u)){int v=edge[0];long nd=x[0]+edge[1];if(nd<dist[v]){dist[v]=nd;pq.add(new long[]{nd,v});}}}return dist[dest]==Long.MAX_VALUE?-1:dist[dest];}

// Q372: Union-find cycle undirected
public static boolean unionCycle(int n,int[][] edges){int[] parent=new int[n],size=new int[n];for(int i=0;i<n;i++){parent[i]=i;size[i]=1;}for(int[] e:edges){int a=find(parent,e[0]),b=find(parent,e[1]);if(a==b)return true;if(size[a]<size[b]){int t=a;a=b;b=t;}parent[b]=a;size[a]+=size[b];}return false;}private static int find(int[] p,int x){while(x!=p[x]){p[x]=p[p[x]];x=p[x];}return x;}

// Q373: Number of islands
public static int islands(char[][] grid){int n=grid.length,count=0;for(int i=0;i<n;i++)for(int j=0;j<grid[i].length;j++)if(grid[i][j]=='1'){count++;Deque<int[]> q=new ArrayDeque<>();q.push(new int[]{i,j});grid[i][j]='0';while(!q.isEmpty()){int[] p=q.pop();for(int[] d:new int[][]{{1,0},{-1,0},{0,1},{0,-1}}){int r=p[0]+d[0],c=p[1]+d[1];if(r>=0&&r<n&&c>=0&&c<grid[r].length&&grid[r][c]=='1'){grid[r][c]='0';q.push(new int[]{r,c});}}}}return count;}

// Q374: Flood fill
public static int[][] flood(int[][] image,int sr,int sc,int color){int old=image[sr][sc];if(old==color)return image;Deque<int[]> st=new ArrayDeque<>();st.push(new int[]{sr,sc});image[sr][sc]=color;while(!st.isEmpty()){int[] x=st.pop();for(int[] d:new int[][]{{1,0},{-1,0},{0,1},{0,-1}}){int r=x[0]+d[0],c=x[1]+d[1];if(r>=0&&r<image.length&&c>=0&&c<image[r].length&&image[r][c]==old){image[r][c]=color;st.push(new int[]{r,c});}}}return image;}
}
