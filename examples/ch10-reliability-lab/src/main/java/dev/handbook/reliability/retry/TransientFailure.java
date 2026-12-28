package dev.handbook.reliability.retry;
public final class TransientFailure extends RuntimeException {
  public TransientFailure(String message){super(message);}
}