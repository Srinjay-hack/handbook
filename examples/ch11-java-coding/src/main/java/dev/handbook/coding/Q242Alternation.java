package dev.handbook.coding;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.*;
import java.util.stream.*;
/** Independent coding exercise Q242. */
public final class Q242Alternation {
  private Q242Alternation(){}
public static List<Integer> alternating(int max) throws InterruptedException {
    if(max<0)throw new IllegalArgumentException();
    Object lock=new Object();int[] next={1};List<Integer> result=new ArrayList<>();
    Thread odd=new Thread(()->printParity(lock,next,result,max,1));
    Thread even=new Thread(()->printParity(lock,next,result,max,0));
    odd.start();even.start();odd.join();even.join();return result;
  }
  private static void printParity(Object lock,int[] next,List<Integer> out,int max,int parity){
    synchronized(lock){
      while(true){
        while(next[0]<=max&&next[0]%2!=parity)
          try{lock.wait();}catch(InterruptedException e){
            Thread.currentThread().interrupt();lock.notifyAll();return;
          }
        if(next[0]>max){lock.notifyAll();return;}
        out.add(next[0]++);lock.notifyAll();
      }
    }
  }
}
