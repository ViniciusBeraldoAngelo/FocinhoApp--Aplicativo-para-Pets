package br.com.focinho.core.comum;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class TelefoneTest {

    @ParameterizedTest
    @ValueSource(strings = { "(62) 99999-0000", "62999990000", "+55 62 99999-0000", "5562999990000" })
    void formatosDiferentesDoMesmoNumeroViramOMesmoTelefone(String bruto) {
        assertThat(Telefone.normalizar(bruto)).isEqualTo("+5562999990000");
    }

    @ParameterizedTest
    @ValueSource(strings = { "", "   ", "12345", "99999-0000" })
    void telefoneIncompletoEhRecusado(String bruto) {
        assertThatThrownBy(() -> Telefone.normalizar(bruto)).isInstanceOf(RegraNegocioException.class);
    }
}
