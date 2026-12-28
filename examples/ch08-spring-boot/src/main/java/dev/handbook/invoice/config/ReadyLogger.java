package dev.handbook.invoice.config;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
@Component
public class ReadyLogger {
  @EventListener(ApplicationReadyEvent.class)
  void ready(){System.out.println("ApplicationReadyEvent received");}
}