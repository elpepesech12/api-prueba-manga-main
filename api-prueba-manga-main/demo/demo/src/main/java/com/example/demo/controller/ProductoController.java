package com.example.demo.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.model.Producto;
import com.example.demo.repository.ProductoRepository;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;

@RestController
@RequestMapping("/api/productos")
@CrossOrigin("*")
public class ProductoController {

    @Autowired
    private ProductoRepository repositorio;

    @Autowired
    private KafkaTemplate<String, Producto> kafkaTemplate;

    @GetMapping
    @CircuitBreaker(name = "productos", fallbackMethod = "fallbackListar")
    @Retry(name = "productos")
    public List<Producto> listar() {
        return repositorio.findAll();
    }

    @PostMapping
    @CircuitBreaker(name = "productos", fallbackMethod = "fallbackGrabar")
    @Retry(name = "productos")
    public Producto grabar(@RequestBody Producto p) {
        p.setId(null);
        Producto pro = repositorio.save(p);
        return pro;
    }

    public List<Producto> fallbackListar(Throwable e) {
        System.err.println("Error al listar: " + e.getMessage());
        // Lanza error HTTP 503 
        throw new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "El servicio de produc|tos no está disponible en este momento.");
    }

    public Producto fallbackGrabar(Producto pro, Throwable e) {
        System.err.println("Error al grabar, circuito abierto: " + e.getMessage());

        kafkaTemplate.send("productos-pendientes", pro);
        Producto errorPro = new Producto();
        errorPro.setId(-1L);
        errorPro.setNombre("Sistema temporalmente fuera de línea. Intente más tarde.");
        errorPro.setPrecio(0);
        errorPro.setStock(0);

        return errorPro;
    }

    @KafkaListener(topics = "productos-pendientes", groupId = "ecommerce-group")
    public void escuchar(Producto p) {
        repositorio.save(p);
    }

}
