package com.example.secondService;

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
@RequestMapping("/api/calculate")
@RequiredArgsConstructor
public class CalculationController {

    private final Tracer tracer = GlobalOpenTelemetry.getTracer("service-b");

    @GetMapping
    public ResponseEntity<String> calculatePrice(@RequestParam String orderId) {
        Span span = tracer.spanBuilder("manual-calculation-processing")
                .setAttribute("order.id", orderId)
                .setAttribute("calculation.complexity", "high")
                .startSpan();

        try (Scope scope = span.makeCurrent()) {
            Thread.sleep(150 + new Random().nextInt(300)); // имитация тяжёлого расчёта
            span.addEvent("price_calculated");
            return ResponseEntity.ok("Price for order " + orderId + " = 12500 RUB");
        } catch (Exception e) {
            span.recordException(e);
            span.setStatus(StatusCode.ERROR);
            throw new RuntimeException("Calculation failed", e);
        } finally {
            span.end();
        }
    }
}