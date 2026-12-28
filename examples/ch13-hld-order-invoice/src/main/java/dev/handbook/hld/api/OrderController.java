package dev.handbook.hld.api;
import dev.handbook.hld.application.OrderApplicationService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/orders")
public class OrderController {
  private final OrderApplicationService service;
  public OrderController(OrderApplicationService service){this.service=service;}
  @PostMapping
  public ResponseEntity<OrderReceipt> accept(@Valid @RequestBody OrderRequest request){
    return ResponseEntity.accepted().body(service.accept(request));
  }
}