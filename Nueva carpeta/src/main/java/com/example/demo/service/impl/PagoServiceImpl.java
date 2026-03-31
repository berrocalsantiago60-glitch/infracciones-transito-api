package com.example.demo.service.impl;

import com.example.demo.model.*;
import com.example.demo.repository.*;
import com.example.demo.service.IPagoService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Service
public class PagoServiceImpl implements IPagoService {

    private final MultaRepository multaRepository;
    private final PagoRepository pagoRepository;

    public PagoServiceImpl(MultaRepository multaRepository, PagoRepository pagoRepository) {
        this.multaRepository = multaRepository;
        this.pagoRepository = pagoRepository;
    }

    @Override
    public Pago procesarPago(Long multaId) {

        Multa multa = multaRepository.findById(multaId).orElseThrow();

        if (multa.getEstado().equals("PAGADA")) {
            throw new RuntimeException("PagoYaRealizadoException");
        }

        LocalDate hoy = LocalDate.now();

        double descuento = 0;
        double recargo = 0;

        long dias = ChronoUnit.DAYS.between(multa.getFechaEmision(), hoy);

        if (dias <= 5) {
            descuento = multa.getMonto() * 0.20;
        }

        if (multa.getFechaVencimiento().isBefore(hoy)) {
            recargo = multa.getMonto() * 0.15;
        }

        double montoFinal = multa.getMonto() - descuento + recargo;

        Pago pago = new Pago();
        pago.setMulta(multa);
        pago.setFechaPago(hoy);
        pago.setDescuentoAplicado(descuento);
        pago.setRecargo(recargo);
        pago.setMontoPagado(montoFinal);

        multa.setEstado("PAGADA");

        multaRepository.save(multa);
        return pagoRepository.save(pago);
    }
}