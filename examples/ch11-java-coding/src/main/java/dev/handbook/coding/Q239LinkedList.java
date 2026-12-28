package dev.handbook.coding;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.*;
import java.util.stream.*;
/** Independent coding exercise Q239. */
public final class Q239LinkedList {
  private Q239LinkedList(){}
public static final class Linked<T> {
    private static final class Node<T>{T value;Node<T> next;Node(T v,Node<T> n){value=v;next=n;}}
    private Node<T> head;private int size;
    public int size(){return size;}
    public void insert(int index,T value){
      if(index<0||index>size)throw new IndexOutOfBoundsException(index);
      if(index==0)head=new Node<>(value,head);
      else{Node<T> previous=node(index-1);previous.next=new Node<>(value,previous.next);}
      size++;
    }
    public T delete(int index){
      if(index<0||index>=size)throw new IndexOutOfBoundsException(index);
      T deleted;
      if(index==0){deleted=head.value;head=head.next;}
      else{Node<T> prev=node(index-1);deleted=prev.next.value;prev.next=prev.next.next;}
      size--;return deleted;
    }
    public T get(int index){return node(index).value;}
    private Node<T> node(int i){
      if(i<0||i>=size)throw new IndexOutOfBoundsException(i);
      Node<T> n=head;while(i-->0)n=n.next;return n;
    }
  }
}
