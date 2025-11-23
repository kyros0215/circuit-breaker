package com.demo.service;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

@Service
public class PaymentService {

    // Variable estática para controlar manualmente los fallos (TOGGLE para la demo)
    public static boolean SIMULAR_FALLO = false;

    private final Random random = new Random();
    private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");

    /**
     * Método principal que simula el procesamiento de un pago.
     * Anotado con @CircuitBreaker para aplicar el patrón.
     *
     * @param monto El monto a procesar
     * @return Mensaje de éxito
     * @throws RuntimeException Si el toggle de fallos está activo
     */
    @CircuitBreaker(name = "paymentService", fallbackMethod = "fallbackProcesarPago")
    public String procesarPago(double monto) {
        String timestamp = LocalDateTime.now().format(timeFormatter);

        System.out.println("\n┌─────────────────────────────────────────────────────────┐");
        System.out.println("│ ⚡ INTENTANDO PROCESAR PAGO                            │");
        System.out.println("│ 🕐 Hora: " + timestamp + "                                   │");
        System.out.println("│ 💰 Monto: $" + monto + "                                     │");
        System.out.println("└─────────────────────────────────────────────────────────┘");

        // Simular latencia de red (100-300ms)
        try {
            Thread.sleep(100 + random.nextInt(200));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Si el toggle está activo, lanzar excepción
        if (SIMULAR_FALLO) {
            System.out.println("❌ ERROR: El servicio de pagos está FALLANDO");
            System.out.println("🔴 Razón: Simulación manual de fallo activada");
            System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
            throw new RuntimeException("💥 Servicio de pagos no disponible (simulación de fallo)");
        }

        // Flujo exitoso
        String transactionId = "TXN-" + System.currentTimeMillis();
        System.out.println("✅ PAGO PROCESADO EXITOSAMENTE");
        System.out.println("🎫 ID Transacción: " + transactionId);
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");

        return "✅ Pago de $" + monto + " procesado correctamente. ID: " + transactionId;
    }

    /**
     * Método de fallback que se ejecuta cuando el Circuit Breaker está ABIERTO
     * o cuando el método principal lanza una excepción.
     *
     * IMPORTANTE: La firma debe coincidir con el método original + Exception al final
     */
    public String fallbackProcesarPago(double monto, Exception e) {
        String timestamp = LocalDateTime.now().format(timeFormatter);

        System.out.println("\n╔═════════════════════════════════════════════════════════╗");
        System.out.println("║ 🛡️  CIRCUIT BREAKER ACTIVADO - FALLBACK EJECUTADO     ║");
        System.out.println("╚═════════════════════════════════════════════════════════╝");
        System.out.println("🕐 Hora: " + timestamp);
        System.out.println("💰 Monto solicitado: $" + monto);
        System.out.println("⚠️  Tipo de excepción: " + e.getClass().getSimpleName());
        System.out.println("📝 Mensaje: " + e.getMessage());
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        System.out.println("🔄 RESPUESTA DEGRADADA: El pago se procesará más tarde");
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");

        return "🛡️ Servicio temporalmente no disponible. " +
                "Tu pago de $" + monto + " será procesado cuando el sistema se recupere. " +
                "Ticket de seguimiento: PENDING-" + System.currentTimeMillis();
    }

    /**
     * Método para verificar el estado actual del toggle
     */
    public boolean isSimulandoFallo() {
        return SIMULAR_FALLO;
    }
}