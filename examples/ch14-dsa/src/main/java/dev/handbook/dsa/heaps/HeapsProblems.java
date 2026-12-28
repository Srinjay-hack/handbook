package dev.handbook.dsa.heaps;
import java.util.*;
import java.util.stream.*;
/** Java 17 algorithms, 8 numbered exercises. */
public final class HeapsProblems{
private HeapsProblems(){}
private static boolean medianCheck(){MedianFinder f=new MedianFinder();f.add(1);f.add(2);if(f.median()!=1.5)return false;f.add(3);return f.median()==2.0;}
// Q351: Kth largest element
public static int kthLargest(int[] a,int k){if(k<1||k>a.length)throw new IllegalArgumentException();PriorityQueue<Integer> pq=new PriorityQueue<>();for(int x:a){pq.add(x);if(pq.size()>k)pq.poll();}return pq.peek();}

// Q352: Top K frequent numbers
public static int[] topKFrequent(int[] a,int k){Map<Integer,Integer> f=new HashMap<>();for(int x:a)f.merge(x,1,Integer::sum);if(k<0||k>f.size())throw new IllegalArgumentException();PriorityQueue<int[]> pq=new PriorityQueue<>((x,y)->x[1]!=y[1]?Integer.compare(x[1],y[1]):Integer.compare(y[0],x[0]));for(var e:f.entrySet()){pq.add(new int[]{e.getKey(),e.getValue()});if(pq.size()>k)pq.poll();}int[] out=new int[k];for(int i=k-1;i>=0;i--)out[i]=pq.poll()[0];return out;}

// Q353: Merge K sorted arrays
public static List<Integer> mergeK(int[][] arrays){record Item(int value,int row,int col){}PriorityQueue<Item> pq=new PriorityQueue<>(Comparator.comparingInt(Item::value));for(int i=0;i<arrays.length;i++)if(arrays[i].length>0)pq.add(new Item(arrays[i][0],i,0));List<Integer> out=new ArrayList<>();while(!pq.isEmpty()){Item x=pq.poll();out.add(x.value());int next=x.col()+1;if(next<arrays[x.row()].length)pq.add(new Item(arrays[x.row()][next],x.row(),next));}return out;}

// Q354: Median from data stream
public static final class MedianFinder {private final PriorityQueue<Integer> low=new PriorityQueue<>(Comparator.reverseOrder()),high=new PriorityQueue<>();public void add(int x){low.add(x);high.add(low.poll());if(high.size()>low.size())low.add(high.poll());}public double median(){if(low.isEmpty())throw new NoSuchElementException();return low.size()==high.size()?((long)low.peek()+high.peek())/2.0:low.peek();}}

// Q355: K closest points to origin
public static int[][] closest(int[][] points,int k){if(k<0||k>points.length)throw new IllegalArgumentException();PriorityQueue<int[]> pq=new PriorityQueue<>((a,b)->Long.compare(dist(b),dist(a)));for(int[] p:points){pq.add(p.clone());if(pq.size()>k)pq.poll();}int[][] out=new int[k][];for(int i=k-1;i>=0;i--)out[i]=pq.poll();return out;}private static long dist(int[] p){return (long)p[0]*p[0]+(long)p[1]*p[1];}

// Q356: Connect ropes minimum cost
public static long ropes(int[] a){PriorityQueue<Long> pq=new PriorityQueue<>();for(int x:a){if(x<0)throw new IllegalArgumentException();pq.add((long)x);}long cost=0;while(pq.size()>1){long s=pq.poll()+pq.poll();cost+=s;pq.add(s);}return cost;}

// Q357: Last stone weight
public static int lastStone(int[] a){PriorityQueue<Integer> pq=new PriorityQueue<>(Comparator.reverseOrder());for(int x:a)pq.add(x);while(pq.size()>1){int x=pq.poll(),y=pq.poll();if(x!=y)pq.add(x-y);}return pq.isEmpty()?0:pq.poll();}

// Q358: Smallest range across K lists
public static int[] smallestRange(List<List<Integer>> lists){if(lists.isEmpty())throw new IllegalArgumentException();record I(int val,int row,int col){}PriorityQueue<I> pq=new PriorityQueue<>(Comparator.comparingInt(I::val));int max=Integer.MIN_VALUE;for(int i=0;i<lists.size();i++){if(lists.get(i).isEmpty())throw new IllegalArgumentException();int v=lists.get(i).get(0);pq.add(new I(v,i,0));max=Math.max(max,v);}int[] best={0,0};long width=Long.MAX_VALUE;while(true){I lo=pq.poll();long diff=(long)max-lo.val();if(diff<width){width=diff;best=new int[]{lo.val(),max};}int next=lo.col()+1;if(next>=lists.get(lo.row()).size())break;int nv=lists.get(lo.row()).get(next);max=Math.max(max,nv);pq.add(new I(nv,lo.row(),next));}return best;}
}
