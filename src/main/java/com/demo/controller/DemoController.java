package com.demo.controller;

import com.demo.service.PaymentService;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@RestController
public class DemoController {

    private final PaymentService paymentService;
    private final CircuitBreakerRegistry circuitBreakerRegistry;
    private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");

    public DemoController(PaymentService paymentService,
                          CircuitBreakerRegistry circuitBreakerRegistry) {
        this.paymentService = paymentService;
        this.circuitBreakerRegistry = circuitBreakerRegistry;
    }

    /**
     * Endpoint principal: Procesa un pago
     * GET http://localhost:8080/pagar?monto=100.50
     */
    @GetMapping("/pagar")
    public ResponseEntity<Map<String, Object>> procesarPago(
            @RequestParam(defaultValue = "100.00") double monto) {

        String timestamp = LocalDateTime.now().format(timeFormatter);
        CircuitBreaker cb = circuitBreakerRegistry.circuitBreaker("paymentService");

        // Imprimir estado ANTES de la llamada
        System.out.println("\n" + "=".repeat(60));
        System.out.println("🎯 NUEVO REQUEST RECIBIDO EN /pagar");
        System.out.println("🕐 Timestamp: " + timestamp);
        System.out.println("🔍 Estado Circuit Breaker ANTES: " + cb.getState());
        System.out.println("📊 Métricas: " + cb.getMetrics());
        System.out.println("=".repeat(60));

        try {
            // Llamar al servicio (que tiene el @CircuitBreaker)
            String resultado = paymentService.procesarPago(monto);

            // Respuesta exitosa
            Map<String, Object> response = new HashMap<>();
            response.put("status", "success");
            response.put("mensaje", resultado);
            response.put("circuitBreakerState", cb.getState().toString());
            response.put("timestamp", timestamp);

            // Estado DESPUÉS de la llamada
            System.out.println("🔍 Estado Circuit Breaker DESPUÉS: " + cb.getState());
            System.out.println("=".repeat(60) + "\n");

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            // Si el fallback también falla (raro, pero posible)
            Map<String, Object> response = new HashMap<>();
            response.put("status", "error");
            response.put("mensaje", "Error crítico: " + e.getMessage());
            response.put("circuitBreakerState", cb.getState().toString());
            response.put("timestamp", timestamp);

            System.out.println("🔍 Estado Circuit Breaker DESPUÉS: " + cb.getState());
            System.out.println("=".repeat(60) + "\n");

            return ResponseEntity.status(503).body(response);
        }
    }

    /**
     * Endpoint de control: Activa/desactiva la simulación de fallos
     * GET http://localhost:8080/fallar
     *
     * Actúa como un TOGGLE: si está en false lo pone en true y viceversa
     */
    @GetMapping("/fallar")
    public ResponseEntity<Map<String, Object>> toggleFallo() {
        // Invertir el estado del toggle
        PaymentService.SIMULAR_FALLO = !PaymentService.SIMULAR_FALLO;

        String timestamp = LocalDateTime.now().format(timeFormatter);
        CircuitBreaker cb = circuitBreakerRegistry.circuitBreaker("paymentService");

        // Feedback visual en consola
        System.out.println("\n" + "═".repeat(60));
        if (PaymentService.SIMULAR_FALLO) {
            System.out.println("🔴 TOGGLE ACTIVADO: Ahora los pagos FALLARÁN");
            System.out.println("⚠️  Las próximas llamadas a /pagar lanzarán excepciones");
        } else {
            System.out.println("🟢 TOGGLE DESACTIVADO: Pagos funcionarán normalmente");
            System.out.println("✅ Las próximas llamadas a /pagar deberían ser exitosas");
        }
        System.out.println("🕐 Timestamp: " + timestamp);
        System.out.println("🔍 Estado actual del Circuit Breaker: " + cb.getState());
        System.out.println("═".repeat(60) + "\n");

        // Respuesta JSON
        Map<String, Object> response = new HashMap<>();
        response.put("simulandoFallo", PaymentService.SIMULAR_FALLO);
        response.put("mensaje", PaymentService.SIMULAR_FALLO ?
                "⚠️ Simulación de fallos ACTIVADA - Los pagos fallarán" :
                "✅ Simulación de fallos DESACTIVADA - Los pagos funcionarán");
        response.put("circuitBreakerState", cb.getState().toString());
        response.put("timestamp", timestamp);
        response.put("instrucciones", PaymentService.SIMULAR_FALLO ?
                "Ahora llama varias veces a GET /pagar para provocar la apertura del Circuit Breaker" :
                "El sistema volverá a funcionar normalmente");

        return ResponseEntity.ok(response);
    }

    /**
     * Endpoint de diagnóstico: Muestra el estado actual del Circuit Breaker
     * GET http://localhost:8080/estado
     */
    @GetMapping("/estado")
    public ResponseEntity<Map<String, Object>> obtenerEstado() {
        CircuitBreaker cb = circuitBreakerRegistry.circuitBreaker("paymentService");
        String timestamp = LocalDateTime.now().format(timeFormatter);

        Map<String, Object> response = new HashMap<>();
        response.put("timestamp", timestamp);
        response.put("circuitBreakerName", cb.getName());
        response.put("state", cb.getState().toString());
        response.put("metrics", Map.of(
                "failureRate", cb.getMetrics().getFailureRate() + "%",
                "numberOfSuccessfulCalls", cb.getMetrics().getNumberOfSuccessfulCalls(),
                "numberOfFailedCalls", cb.getMetrics().getNumberOfFailedCalls(),
                "numberOfNotPermittedCalls", cb.getMetrics().getNumberOfNotPermittedCalls()
        ));
        response.put("config", Map.of(
                "slidingWindowSize", 5,
                "failureRateThreshold", "50%",
                "waitDurationInOpenState", "10 segundos"
        ));
        response.put("toggleFalloActivo", PaymentService.SIMULAR_FALLO);

        // Emoji según el estado
        String emoji = switch (cb.getState()) {
            case CLOSED -> "🟢";
            case OPEN -> "🔴";
            case HALF_OPEN -> "🟡";
            default -> "⚪";
        };

        response.put("estadoVisual", emoji + " " + cb.getState());

        // Imprimir en consola también
        System.out.println("\n📊 ESTADO DEL CIRCUIT BREAKER");
        System.out.println("━".repeat(50));
        System.out.println("Estado: " + emoji + " " + cb.getState());
        System.out.println("Tasa de fallos: " + cb.getMetrics().getFailureRate() + "%");
        System.out.println("Llamadas exitosas: " + cb.getMetrics().getNumberOfSuccessfulCalls());
        System.out.println("Llamadas fallidas: " + cb.getMetrics().getNumberOfFailedCalls());
        System.out.println("Llamadas rechazadas: " + cb.getMetrics().getNumberOfNotPermittedCalls());
        System.out.println("Toggle de fallo: " + (PaymentService.SIMULAR_FALLO ? "🔴 ACTIVO" : "🟢 INACTIVO"));
        System.out.println("━".repeat(50) + "\n");

        return ResponseEntity.ok(response);
    }

    /**
     * Endpoint adicional: Resetear manualmente el Circuit Breaker
     * GET http://localhost:8080/reset
     */
    @GetMapping("/reset")
    public ResponseEntity<Map<String, Object>> resetCircuitBreaker() {
        CircuitBreaker cb = circuitBreakerRegistry.circuitBreaker("paymentService");

        System.out.println("\n🔄 RESETEANDO CIRCUIT BREAKER...");
        cb.reset();
        PaymentService.SIMULAR_FALLO = false;
        System.out.println("✅ Circuit Breaker reseteado a estado CLOSED");
        System.out.println("✅ Toggle de fallos desactivado\n");

        Map<String, Object> response = new HashMap<>();
        response.put("mensaje", "Circuit Breaker reseteado correctamente");
        response.put("nuevoEstado", cb.getState().toString());
        response.put("toggleFallo", false);

        return ResponseEntity.ok(response);
    }
}