package dev.handbook.dsa.heaps;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static dev.handbook.dsa.heaps.HeapsProblems.*;
class HeapsProblemsTest{
@Test void q351(){assertTrue(kthLargest(new int[]{3,2,1,5,6,4},2)==5,"Kth largest element");}
@Test void q352(){assertTrue(Arrays.equals(topKFrequent(new int[]{1,1,1,2,2,3},2),new int[]{1,2}),"Top K frequent numbers");}
@Test void q353(){assertTrue(mergeK(new int[][]{{1,4},{1,3,5},{2}}).equals(List.of(1,1,2,3,4,5)),"Merge K sorted arrays");}
@Test void q354(){assertTrue(medianCheck(),"Median from data stream");}
@Test void q355(){assertTrue(closest(new int[][]{{1,3},{-2,2}},1)[0][0]==-2,"K closest points to origin");}
@Test void q356(){assertTrue(ropes(new int[]{4,3,2,6})==29,"Connect ropes minimum cost");}
@Test void q357(){assertTrue(lastStone(new int[]{2,7,4,1,8,1})==1,"Last stone weight");}
@Test void q358(){assertTrue(Arrays.equals(smallestRange(List.of(List.of(4,10,15,24,26),List.of(0,9,12,20),List.of(5,18,22,30))),new int[]{20,24}),"Smallest range across K lists");}
}
