package com.example.demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import com.example.demo.repository.ProductoRepository;

@Service
public class ServicioKafka {
    @Autowired
    private ProductoRepository repository;

    @KafkaListener(topics = "venta", groupId = "inventory-group")
    // void es vacio
    public void descuento(String mensaje) {
        String[] datos = mensaje.split(":");
        Long id = Long.parseLong(datos[0]);
        int cantidad = Integer.parseInt(datos[1]);
        repository.findById(id).ifPresent(p -> {
            p.setStock(p.getStock() - cantidad); // esta es la operacion para cuando uno compra y se descuenta del stock
            repository.save(p);
            System.out.println("Actualizó...");
        });
    }
}
