package com.eventtix.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class EnumsTest {

    @Test
    void statusPedidoTemExatamenteOsTresValoresDoDiagrama() {
        assertArrayEquals(
            new StatusPedido[] {
                StatusPedido.AGUARDANDO_PAGAMENTO,
                StatusPedido.APROVADO,
                StatusPedido.CANCELADO
            },
            StatusPedido.values());
    }

    @Test
    void modalidadePagamentoTemPixECredito() {
        assertArrayEquals(
            new ModalidadePagamento[] {
                ModalidadePagamento.PIX,
                ModalidadePagamento.CREDITO
            },
            ModalidadePagamento.values());
    }

    @Test
    void valueOfConverteTextoValido() {
        assertEquals(StatusPedido.APROVADO, StatusPedido.valueOf("APROVADO"));
        assertEquals(ModalidadePagamento.PIX, ModalidadePagamento.valueOf("PIX"));
    }

    @Test
    void valueOfRejeitaValorInexistente() {
        assertThrows(IllegalArgumentException.class, () -> StatusPedido.valueOf("PENDENTE"));
        assertThrows(IllegalArgumentException.class, () -> ModalidadePagamento.valueOf("BOLETO"));
    }

    @Test
    void valueOfEhSensivelAMaiusculas() {
        assertThrows(IllegalArgumentException.class, () -> StatusPedido.valueOf("aprovado"));
    }
}
