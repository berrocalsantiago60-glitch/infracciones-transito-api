package com.example.demo.service;

import com.example.demo.model.Multa;
import com.example.demo.model.Pago;
import com.example.demo.repository.MultaRepository;
import com.example.demo.repository.PagoRepository;
import com.example.demo.service.impl.PagoServiceImpl;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import java.time.LocalDate;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PagoServiceTest {

    @Mock
    MultaRepository multaRepository;

    @Mock
    PagoRepository pagoRepository;

    @InjectMocks
    PagoServiceImpl pagoService;

    public PagoServiceTest() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testRecargo() {

        Multa multa = new Multa();
        multa.setId(1L);
        multa.setMonto(500.0);
        multa.setEstado("PENDIENTE");
        multa.setFechaEmision(LocalDate.now().minusDays(12));
        multa.setFechaVencimiento(LocalDate.now().minusDays(2));

        when(multaRepository.findById(1L)).thenReturn(Optional.of(multa));

        ArgumentCaptor<Pago> captor = ArgumentCaptor.forClass(Pago.class);

        pagoService.procesarPago(1L);

        verify(pagoRepository, times(1)).save(captor.capture());

        Pago pago = captor.getValue();

        assertEquals(75.0, pago.getRecargo());
        assertEquals(0.0, pago.getDescuentoAplicado());
        assertEquals(575.0, pago.getMontoPagado());
    }
}