package dev.handbook.design.music;

import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.function.*;

/** Q258: standalone, single-JVM learning model. */
public final class MusicDesign {
  private MusicDesign() {}

public static final class MusicPlayer {
    private final List<String> songs;
    private final Random random;
    private List<String> cycle=List.of();
    private int nextIndex;
    private final Deque<String> history=new ArrayDeque<>();
    public MusicPlayer(List<String> songs,long seed){
      if(songs.isEmpty())throw new IllegalArgumentException();
      this.songs=List.copyOf(songs);this.random=new Random(seed);
      refill();
    }
    private void refill(){var copy=new ArrayList<>(songs);
      for(int i=copy.size()-1;i>0;i--)Collections.swap(copy,i,random.nextInt(i+1));
      cycle=copy;nextIndex=0;
    }
    public synchronized String next(){
      if(nextIndex==cycle.size())refill();
      String track=cycle.get(nextIndex++);history.push(track);return track;
    }
    public synchronized Optional<String> previous(){
      if(history.size()<2)return Optional.empty();
      history.pop();return Optional.of(history.peek());
    }
  }
}
