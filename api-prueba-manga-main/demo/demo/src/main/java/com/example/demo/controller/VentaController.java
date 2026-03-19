package com.example.demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;

@RestController
@RequestMapping("/api/venta")
@CrossOrigin("*")

public class VentaController {

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @PostMapping("/{id}/{cantidad}")
    @CircuitBreaker(name = "ventas", fallbackMethod = "fallbackVenta")
    @Retry(name = "ventas")
    public String grabarVenta(@PathVariable Long id, @PathVariable int cantidad) {
        String mensaje = id + ":" + cantidad;
        kafkaTemplate.send("venta", mensaje);
        return "Venta Generada";
    }

    public String fallbackVenta(Long id, int cantidad, Exception e) {
    System.out.println("Fallback venta activado: Kafka no disponible");

    return "No se pudo procesar la venta en este momento";
    }

}
