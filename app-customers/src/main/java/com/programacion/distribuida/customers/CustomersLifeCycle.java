package com.programacion.distribuida.customers;

import io.quarkus.runtime.ShutdownEvent;
import io.quarkus.runtime.StartupEvent;
import io.vertx.core.Vertx;
import io.vertx.ext.consul.CheckOptions;
import io.vertx.ext.consul.ConsulClient;
import io.vertx.ext.consul.ConsulClientOptions;
import io.vertx.ext.consul.ServiceOptions;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.net.InetAddress;

@ApplicationScoped
public class CustomersLifeCycle {

    @Inject
    @ConfigProperty(name = "consul.host", defaultValue = "127.0.0.1")
    String consulHost;

    @Inject
    @ConfigProperty(name = "consul.port", defaultValue = "8500")
    Integer consulPort;

    @Inject
    @ConfigProperty(name = "quarkus.http.port", defaultValue = "8090")
    Integer appPort;

    @Inject
    @ConfigProperty(name = "app.name", defaultValue = "app-customers")
    String appName;

    private ConsulClient client;
    private String serviceId;

    public void init(@Observes StartupEvent event, Vertx vertx) {
        System.out.println("CustomersLifeCycle.init() called");

        try {
            InetAddress localHost = InetAddress.getLocalHost();
            String ipAddress = localHost.getHostAddress();
            String hostName = localHost.getHostName();

            this.serviceId = "%s-%s-%s:%d".formatted(appName, hostName, ipAddress, appPort);

            ConsulClientOptions options = new ConsulClientOptions()
                    .setHost(consulHost)
                    .setPort(consulPort);

            this.client = ConsulClient.create(vertx, options);

            var checkUrl = "http://%s:%d/q/health/live".formatted(ipAddress, appPort);

            CheckOptions checkOptions = new CheckOptions()
                    .setHttp(checkUrl)
                    .setInterval("10s")
                    .setDeregisterAfter("10s");

            ServiceOptions serviceOptions = new ServiceOptions()
                    .setId(serviceId)
                    .setName(appName)
                    .setAddress(ipAddress)
                    .setPort(appPort)
                    .setCheckOptions(checkOptions);

            client.registerService(serviceOptions)
                    .onSuccess(v ->
                            System.out.println("Service registered with Consul: " + serviceId))
                    .onFailure(err ->
                            System.err.println("Error registering service with Consul: " + err.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void destroy(@Observes ShutdownEvent event, Vertx vertx) {
        System.out.println("CustomersLifeCycle.destroy() called");
        if (client != null && serviceId != null) {
            client.deregisterService(serviceId)
                    .onSuccess(v ->
                            System.out.println("Service deregistered from Consul: " + serviceId))
                    .onFailure(err ->
                            System.err.println("Error deregistering service from Consul: " + err.getMessage()));
        }
    }
}
