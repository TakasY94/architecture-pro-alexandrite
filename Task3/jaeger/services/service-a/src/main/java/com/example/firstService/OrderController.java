package com.example.firstService;

import io.opentelemetry.api.GlobalOpenTelemetry;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.StatusCode;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.context.Scope;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Random;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final CalculationClient calculationClient;
    private final Tracer tracer = GlobalOpenTelemetry.getTracer("service-a");

    @GetMapping("/create")
    public ResponseEntity<String> createOrder(@RequestParam String customerId) {
        Span span = tracer.spanBuilder("create-order-process")
                .setAttribute("customer.id", customerId)
                .setAttribute("order.source", "b2c")
                .startSpan();

        try (Scope scope = span.makeCurrent()) {
            String orderId = "ORD-" + new Random().nextInt(8);
            span.setAttribute("order.id", orderId);

            String result = calculationClient.calculatePrice(orderId);
            span.addEvent("order_submitted_to_calculation");

            return ResponseEntity.ok("Order " + orderId + " created and calculated: " + result);
        } catch (Exception e) {
            span.recordException(e);
            span.setStatus(StatusCode.ERROR);
            return ResponseEntity.status(500).body("Failed: " + e.getMessage());
        } finally {
            span.end();
        }
    }
}