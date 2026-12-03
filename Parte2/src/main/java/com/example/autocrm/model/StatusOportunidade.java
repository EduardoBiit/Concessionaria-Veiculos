package com.example.autocrm.model;
 public class StatusOportunidade {
     public enum Status { /* enum mantem uma ordem fixa de cronologia, não permitindo pular a ordem entre os outros. */
         NOVO_LEAD,
         CONTATO_REALIZADO,
         TEST_DRIVE,
         PROPOSTA_FINANCIAMENTO,
         GANHO,
         PERDIDO
     }
}




