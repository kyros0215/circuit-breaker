package com.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class CircuitBreakerDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(CircuitBreakerDemoApplication.class, args);

        System.out.println("\n");
        System.out.println("╔════════════════════════════════════════════════════════════════╗");
        System.out.println("║   🚀 CIRCUIT BREAKER DEMO - INICIADO CORRECTAMENTE 🚀         ║");
        System.out.println("╚════════════════════════════════════════════════════════════════╝");
        System.out.println("📌 Endpoints disponibles:");
        System.out.println("   ✅ GET  http://localhost:8080/pagar      → Procesar pago");
        System.out.println("   ⚠️  GET  http://localhost:8080/fallar     → Toggle de errores");
        System.out.println("   📊 GET  http://localhost:8080/estado     → Ver estado del CB");
        System.out.println("   🏥 GET  http://localhost:8080/actuator/health → Health Check");
        System.out.println("\n💡 INSTRUCCIONES PARA LA DEMO:");
        System.out.println("   1. Llama a /pagar varias veces (debería funcionar ✅)");
        System.out.println("   2. Activa errores: GET /fallar");
        System.out.println("   3. Llama a /pagar 3-4 veces (verás fallos ❌)");
        System.out.println("   4. El Circuit Breaker se ABRIRÁ (🛡️ OPEN)");
        System.out.println("   5. Espera 10 segundos...");
        System.out.println("   6. Desactiva errores: GET /fallar");
        System.out.println("   7. Llama a /pagar → verás transición a HALF_OPEN → CLOSED");
        System.out.println("════════════════════════════════════════════════════════════════\n");
    }
}