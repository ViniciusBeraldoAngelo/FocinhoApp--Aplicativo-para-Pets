package br.com.focinho.core.agenda;

/** Estados de um agendamento, os mesmos que o painel mostra (IHC01). */
public enum StatusAgendamento {
    /** Marcado, ainda sem confirmação do lembrete. Ocupa o horário. */
    RESERVADO,
    /** Tutor confirmou pelo lembrete (RF13). Ocupa o horário. */
    CONFIRMADO,
    /** Cancelado. Libera o horário. */
    CANCELADO,
    /** Atendimento realizado. */
    CONCLUIDO;

    public boolean ocupaHorario() {
        return this != CANCELADO;
    }
}
