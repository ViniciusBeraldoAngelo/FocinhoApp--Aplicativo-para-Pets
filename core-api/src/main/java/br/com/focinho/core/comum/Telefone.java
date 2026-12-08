package br.com.focinho.core.comum;

/**
 * Normaliza telefones para o formato E.164 (+5562999990000), o mesmo que o WhatsApp entrega.
 * Assim "(62) 99999-0000" e "+55 62 99999-0000" viram o mesmo tutor.
 */
public final class Telefone {

    private Telefone() {
    }

    public static String normalizar(String bruto) {
        if (bruto == null || bruto.isBlank()) {
            throw new RegraNegocioException("Informe o telefone.");
        }
        String digitos = bruto.replaceAll("\\D", "");
        if (digitos.length() == 10 || digitos.length() == 11) {
            digitos = "55" + digitos; // número brasileiro com DDD, sem código do país
        }
        if (digitos.length() < 12 || digitos.length() > 15) {
            throw new RegraNegocioException("Telefone inválido. Use DDD + número, por exemplo (62) 99999-0000.");
        }
        return "+" + digitos;
    }
}
