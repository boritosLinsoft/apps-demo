package org;
/*import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import io.micrometer.core.instrument.Tags;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import org.apache.commons.lang3.time.StopWatch;
import java.util.concurrent.atomic.AtomicInteger;

@Path("/orders")
@ApplicationScoped
public class OrderResource {

    private final MeterRegistry registry;

    private Counter orderCounter;
    private Timer orderTimer;
    private AtomicInteger activeUsers;
    private final StopWatch stopWatch = new StopWatch();

    @Inject
    public OrderResource(MeterRegistry registry) {
        this.registry = registry;
    }

    @PostConstruct
    public void initMeters() {

        // Gauge : utilisateurs actifs
        activeUsers = registry.gauge("active_users", new AtomicInteger(0));

        // Gauge : temps depuis le dernier GET /orders/create
        registry.gauge(
            "timeSinceLastCreateOrder",
            Tags.of("description", "Time since the last call to GET /orders/create"),
            stopWatch,
            sw -> sw.getTime() / 1000.0  // exposé en secondes
        );

        // Démarrer le chrono dès le départ
        stopWatch.start();

         // Counter : nombre total de commandes créées
        orderCounter = registry.counter("orders_total");

        // Timer : durée de traitement d'une commande
        orderTimer = registry.timer("order_processing_time");
    }

    @GET
    @Path("/create")
    public String createOrder() {
         // Restart du chrono pour Gauge
        stopWatch.reset();
        stopWatch.start();

        // Simuler utilisateur actif
        activeUsers.incrementAndGet(); 


        // Counter
        orderCounter.increment();

        // Timer : simuler traitement d'une commande
        orderTimer.record(() -> {
            try {
                Thread.sleep(500); // 500ms
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

       

        return "Order created!";
    }

    @GET
    @Path("/logout")
    public String logoutUser() {
        activeUsers.decrementAndGet();
        return "User logged out!";
    }
}*/

/*import org.eclipse.microprofile.metrics.annotation.Counted;
import org.eclipse.microprofile.metrics.annotation.Timed;
import org.eclipse.microprofile.metrics.annotation.Gauge;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import org.apache.commons.lang3.time.StopWatch;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.TimeUnit;

@Path("/orders")
@ApplicationScoped
public class OrderResource {

    private AtomicInteger activeUsers = new AtomicInteger(0);
    private final StopWatch stopWatch = new StopWatch();

    public OrderResource() {
        stopWatch.start(); // on démarre le chrono au lancement
    }

    // Counter : nombre total de commandes créées
    @GET
    @Path("/create")
    @Counted(name = "orders_total", description = "Total number of orders created")
    @Timed(name = "order_processing_time", description = "Time taken to process an order")
    public String createOrder() {
        try {
            Thread.sleep(500); // simuler un traitement de commande
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // reset chrono pour Gauge
        stopWatch.reset();
        stopWatch.start();

        // incrémenter utilisateurs actifs
        activeUsers.incrementAndGet();

        return "Order created!";
    }

    @GET
    @Path("/logout")
    public String logoutUser() {
        activeUsers.decrementAndGet();
        return "User logged out!";
    }

    // Gauge : utilisateurs actifs
    @Gauge(name = "active_users", unit = "count", description = "Number of active users")
    public int activeUsersGauge() {
        return activeUsers.get();
    }

    // Gauge : temps écoulé depuis le dernier GET /orders/create
    @Gauge(name = "timeSinceLastCreateOrder", unit = "seconds",
           description = "Time since the last call to GET /orders/create")
    public long timeSinceLastCreateOrder() {
        return TimeUnit.MILLISECONDS.toSeconds(stopWatch.getTime());
    }
}*/

import io.micrometer.core.annotation.Counted;
import io.micrometer.core.annotation.Timed;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Tags;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import org.apache.commons.lang3.time.StopWatch;

import java.util.concurrent.atomic.AtomicInteger;

@Path("/orders")
@ApplicationScoped
public class OrderResource {

    private final AtomicInteger activeUsers = new AtomicInteger(0);
    private final StopWatch stopWatch = new StopWatch();
    private final MeterRegistry registry;

    @Inject
    public OrderResource(MeterRegistry registry) {
        this.registry = registry;
    }

    @PostConstruct
    public void init() {
        // Démarrer le chrono au lancement
        stopWatch.start();

        // Gauge : utilisateurs actifs
        registry.gauge("active_users", Tags.empty(), activeUsers);

        // Gauge : temps depuis le dernier GET /orders/create
        registry.gauge(
            "timeSinceLastCreateOrder",
            Tags.of("description", "Time since the last call to GET /orders/create"),
            stopWatch,
            sw -> sw.getTime() / 1000.0 // exposé en secondes
        );
    }

    // Compte combien de fois la méthode est appelée
    // et mesure le temps d’exécution
    @GET
    @Path("/create")
    @Counted(value = "orders_total", description = "Total number of orders created")
    @Timed(value = "order_processing_time", description = "Time taken to process orders")
    public String createOrder() {
        try {
            Thread.sleep(500); // simuler traitement
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // reset chrono après chaque GET
        stopWatch.reset();
        stopWatch.start();

        // incrément utilisateurs actifs
        activeUsers.incrementAndGet();

        return "Order created!";
    }

    @GET
    @Path("/logout")
    public String logoutUser() {
        activeUsers.decrementAndGet();
        return "User logged out!";
    }
}


