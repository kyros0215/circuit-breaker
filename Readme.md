# 🛡️ Circuit Breaker Demo - Resilience4j

Demostración práctica del patrón **Circuit Breaker** implementado con Spring Boot y Resilience4j. Simula un sistema de procesamiento de pagos que protege la aplicación ante fallos de servicios externos.

---

## 📋 ¿Qué es esta aplicación?

Esta aplicación demuestra cómo el patrón **Circuit Breaker** protege un sistema cuando un servicio externo falla, evitando el colapso completo de la aplicación y proporcionando respuestas alternativas (fallback).

### Escenario Simulado
- **Sistema**: Procesamiento de pagos de una tienda online
- **Servicio Externo**: Pasarela de pagos (banco, Stripe, PayPal)
- **Problema**: El servicio externo puede fallar temporalmente
- **Solución**: Circuit Breaker detecta los fallos y protege el sistema

---

## ✨ Características

- ✅ **Dashboard Web Interactivo**: Interfaz visual para controlar y monitorear el Circuit Breaker en tiempo real
- ✅ **Tres Estados Visuales**: CLOSED 🟢, OPEN 🔴, HALF_OPEN 🟡
- ✅ **Métricas en Tiempo Real**: Llamadas exitosas, fallidas, rechazadas y tasa de fallo
- ✅ **Toggle Manual de Errores**: Permite simular fallos del servicio externo
- ✅ **Auto-recuperación**: Transición automática entre estados
- ✅ **Logs Visuales**: Consola con eventos en tiempo real con código de colores
- ✅ **API REST**: Endpoints para control programático

---

## 🚀 Tecnologías Utilizadas

- **Java 17**
- **Spring Boot 3.2.0**
- **Resilience4j 2.1.0** (Circuit Breaker)
- **Maven** (Gestor de dependencias)
- **Thymeleaf** (Motor de plantillas para el dashboard)
- **Spring Boot Actuator** (Métricas y health checks)

---

## 📦 Requisitos Previos

Antes de ejecutar la aplicación, asegúrate de tener instalado:

### Obligatorios:
- ☕ **Java JDK 17 o superior**
  - Verificar: `java -version`
  - Descargar: [Oracle JDK](https://www.oracle.com/java/technologies/downloads/) o [OpenJDK](https://adoptium.net/)

- 📦 **Maven 3.6 o superior**
  - Verificar: `mvn -version`
  - Descargar: [Apache Maven](https://maven.apache.org/download.cgi)

### Recomendados:
- 💻 **IDE**: IntelliJ IDEA, Eclipse o VS Code
- 🌐 **Navegador Web**: Chrome, Firefox, Edge (para el dashboard)
- 🔧 **Cliente HTTP** (opcional): Postman, Thunder Client o curl

---

## 🛠️ Instalación y Ejecución

### Método 1: Desde la Terminal

```bash
# 1. Clonar o descargar el proyecto
cd circuit-breaker-demo

# 2. Compilar el proyecto
mvn clean install

# 3. Ejecutar la aplicación
mvn spring-boot:run
```

### Método 2: Desde IntelliJ IDEA

1. Abrir el proyecto en IntelliJ
2. Esperar a que Maven descargue las dependencias
3. Localizar `CircuitBreakerDemoApplication.java`
4. Click derecho → **Run 'CircuitBreakerDemoApplication'**

### Método 3: Ejecutar el JAR

```bash
# 1. Compilar el JAR
mvn clean package

# 2. Ejecutar el JAR generado
java -jar target/circuit-breaker-demo-1.0.0.jar
```

---

## 🌐 Acceso a la Aplicación

Una vez iniciada la aplicación, verás en consola:

```
╔════════════════════════════════════════════════════════════════╗
║   🚀 CIRCUIT BREAKER DEMO - INICIADO CORRECTAMENTE 🚀         ║
╚════════════════════════════════════════════════════════════════╝
```

### Dashboard Web (Recomendado)
```
http://localhost:8080/
```
Interfaz visual completa con métricas, controles y logs en tiempo real.

### Endpoints de la API REST

| Endpoint | Método | Descripción |
|----------|--------|-------------|
| `/` | GET | Dashboard web interactivo |
| `/pagar` | GET | Procesar un pago (parámetro opcional: `monto`) |
| `/fallar` | GET | Toggle para activar/desactivar simulación de fallos |
| `/estado` | GET | Obtener el estado actual del Circuit Breaker |
| `/reset` | GET | Resetear el Circuit Breaker a estado CLOSED |
| `/actuator/health` | GET | Health check del sistema |
| `/actuator/circuitbreakers` | GET | Métricas detalladas del Circuit Breaker |

---

## 🎮 Guía de Uso

### Demostración del Circuit Breaker (5 minutos)

#### **Paso 1: Estado CLOSED (Sistema Saludable)**
1. Abre el dashboard: `http://localhost:8080/`
2. Observa el estado inicial: 🟢 **CLOSED**
3. Haz click en **"💳 Procesar Pago"** varias veces (5-6 clicks)
4. Observa los logs en verde indicando pagos exitosos
5. Métricas: Llamadas exitosas aumentan, tasa de fallo = 0%

#### **Paso 2: Provocar Fallos y Transición a OPEN**
1. Haz click en **"⚠️ Toggle Simulación de Fallos"**
2. Indicador cambia a: 🔴 **Simulación de Fallos: ACTIVADA**
3. Haz click en **"💳 Procesar Pago"** 3-4 veces
4. Observa logs en rojo indicando fallos
5. **¡El estado cambia automáticamente a 🔴 OPEN!**
6. Tasa de fallo supera el 50% configurado

#### **Paso 3: Estado OPEN (Protección Activa)**
1. Con el Circuit Breaker en OPEN, haz más clicks en **"Procesar Pago"**
2. Observa que las respuestas son **inmediatas** (sin esperar al servicio)
3. Los logs muestran: "🛡️ Circuit Breaker activado"
4. Contador de "Llamadas Rechazadas" aumenta
5. **Beneficio demostrado**: Fail-fast en lugar de timeout

#### **Paso 4: Auto-recuperación (HALF_OPEN → CLOSED)**
1. Espera **10 segundos** (tiempo configurado en `waitDurationInOpenState`)
2. Haz click en **"⚠️ Toggle Simulación de Fallos"** (desactivar errores)
3. Indicador cambia a: 🟢 **Simulación de Fallos: DESACTIVADA**
4. Haz click en **"💳 Procesar Pago"**
5. Observa la transición: 🟡 **HALF_OPEN** → 🟢 **CLOSED**
6. **Sistema recuperado automáticamente**

#### **Paso 5: Reset Manual (Opcional)**
- Si quieres volver a empezar la demo, haz click en **"🔧 Reset Circuit Breaker"**
- Esto resetea todas las métricas y vuelve al estado CLOSED

---

## ⚙️ Configuración del Circuit Breaker

La configuración se encuentra en `src/main/resources/application.yml`:

```yaml
resilience4j:
  circuitbreaker:
    instances:
      paymentService:
        slidingWindowSize: 5                    # Últimas 5 llamadas evaluadas
        failureRateThreshold: 50                # Se abre si 50% falla (3 de 5)
        waitDurationInOpenState: 10s            # Espera 10 seg antes de probar
        permittedNumberOfCallsInHalfOpenState: 3 # 3 llamadas de prueba
        minimumNumberOfCalls: 3                 # Mínimo 3 llamadas para evaluar
```

### Personalización
Puedes ajustar estos valores según tu caso de uso:
- **Sistemas críticos** (pagos, auth): `failureRateThreshold: 10-20%`
- **Sistemas tolerantes** (logs, analytics): `failureRateThreshold: 50-70%`
- **Recuperación rápida**: `waitDurationInOpenState: 5s`
- **Recuperación conservadora**: `waitDurationInOpenState: 30s`

---

## 📊 Estructura del Proyecto

```
circuit-breaker-demo/
├── src/
│   ├── main/
│   │   ├── java/com/demo/
│   │   │   ├── CircuitBreakerDemoApplication.java  # Clase principal
│   │   │   ├── controller/
│   │   │   │   ├── DemoController.java             # API REST endpoints
│   │   │   │   └── DashboardController.java        # Controlador del dashboard
│   │   │   └── service/
│   │   │       └── PaymentService.java             # Servicio con @CircuitBreaker
│   │   └── resources/
│   │       ├── application.yml                      # Configuración
│   │       └── templates/
│   │           └── dashboard.html                   # Dashboard web
│   └── test/
├── pom.xml                                          # Dependencias Maven
└── README.md                                        # Este archivo
```

---

## 🔍 Troubleshooting

### Problema: "Port 8080 already in use"
**Solución**: Cambia el puerto en `application.yml`:
```yaml
server:
  port: 8081
```

### Problema: Maven no descarga dependencias
**Solución**:
```bash
mvn clean install -U
```

### Problema: Dashboard muestra "Whitelabel Error Page"
**Solución**: Verifica que:
- La carpeta `templates` existe en `src/main/resources/`
- El archivo `dashboard.html` está dentro de `templates/`
- `DashboardController` tiene la anotación `@Controller` (no `@RestController`)

### Problema: El Circuit Breaker no cambia de estado
**Solución**: Verifica que hayas hecho al menos 3 llamadas (configuración `minimumNumberOfCalls`)

---

## 📚 Conceptos Demostrados

| Concepto | Descripción |
|----------|-------------|
| **Circuit Breaker** | Patrón de diseño para protección ante fallos |
| **Fail-Fast** | Respuesta inmediata en lugar de timeout |
| **Sliding Window** | Evaluación basada en últimas N llamadas |
| **Failure Rate Threshold** | Umbral de tasa de fallos para abrir el circuito |
| **Fallback** | Respuesta alternativa cuando el servicio falla |
| **Auto-recuperación** | Transición automática OPEN → HALF_OPEN → CLOSED |
| **Resiliencia** | Capacidad de funcionar en modo degradado |

---

## 🎓 Casos de Uso Reales

- **Netflix**: Protección de microservicios (creadores del patrón con Hystrix)
- **Amazon**: Protección de APIs en eventos de alta demanda (Prime Day, Black Friday)
- **Uber**: Protección de servicios de geolocalización y pagos
- **E-commerce**: Protección de pasarelas de pago y sistemas de envío

---

## 📖 Referencias

- [Resilience4j Documentation](https://resilience4j.readme.io/)
- [Spring Boot Reference](https://spring.io/projects/spring-boot)
- [Circuit Breaker Pattern - Martin Fowler](https://martinfowler.com/bliki/CircuitBreaker.html)
- [Netflix Hystrix (deprecated)](https://github.com/Netflix/Hystrix)

---

## 👥 Autor

**Proyecto de Demostración Universitaria**  
Patrón Circuit Breaker - Arquitectura de Microservicios

---

## 📄 Licencia

Este proyecto es de código abierto para fines educativos.

---

## 🎯 Resumen Rápido

```bash
# Clonar/descargar proyecto
cd circuit-breaker-demo

# Ejecutar
mvn spring-boot:run

# Abrir navegador
http://localhost:8080/

# Demostración:
1. Hacer 5 pagos exitosos (estado CLOSED)
2. Activar toggle de errores
3. Hacer 3-4 pagos fallidos (pasa a OPEN)
4. Observar rechazo inmediato de peticiones
5. Esperar 10 segundos
6. Desactivar errores y hacer un pago (vuelve a CLOSED)
```

---