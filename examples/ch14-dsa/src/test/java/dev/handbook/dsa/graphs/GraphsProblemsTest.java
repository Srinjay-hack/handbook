package dev.handbook.dsa.graphs;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static dev.handbook.dsa.graphs.GraphsProblems.*;
class GraphsProblemsTest{
@Test void q367(){assertTrue(bfsDistance(4,new int[][]{{0,1},{1,2},{0,3}},0,2)==2,"BFS shortest path unweighted");}
@Test void q368(){assertTrue(components(5,new int[][]{{0,1},{1,2},{3,4}})==2,"DFS count components");}
@Test void q369(){assertTrue(canFinish(2,new int[][]{{1,0}}) && !canFinish(2,new int[][]{{1,0},{0,1}}),"Course schedule topological order possible");}
@Test void q370(){assertTrue(bipartite(4,new int[][]{{0,1},{1,2},{2,3},{3,0}}) && !bipartite(3,new int[][]{{0,1},{1,2},{2,0}}),"Bipartite graph");}
@Test void q371(){assertTrue(dijkstra(3,new int[][]{{0,1,5},{0,2,1},{2,1,1}},0,1)==2,"Dijkstra shortest distance");}
@Test void q372(){assertTrue(unionCycle(3,new int[][]{{0,1},{1,2},{2,0}}) && !unionCycle(3,new int[][]{{0,1},{1,2}}),"Union-find cycle undirected");}
@Test void q373(){assertTrue(islands(new char[][]{{'1','1','0'},{'0','1','0'},{'0','0','1'}})==2,"Number of islands");}
@Test void q374(){assertTrue(Arrays.deepEquals(flood(new int[][]{{1,1},{1,0}},0,0,2),new int[][]{{2,2},{2,0}}),"Flood fill");}
}
