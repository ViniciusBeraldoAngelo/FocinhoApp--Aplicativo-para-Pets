package br.com.focinho.core.loja;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.focinho.core.comum.RecursoNaoEncontradoException;

@Service
@Transactional
public class LojaService {

    private final LojaRepository lojas;

    public LojaService(LojaRepository lojas) {
        this.lojas = lojas;
    }

    public Loja criar(LojaApi.CriarLoja pedido) {
        return lojas.save(new Loja(pedido.nome().strip(), pedido.tipo()));
    }

    @Transactional(readOnly = true)
    public List<Loja> listar() {
        return lojas.findAll(Sort.by("nome"));
    }

    @Transactional(readOnly = true)
    public Loja buscar(UUID lojaId) {
        return lojas.findById(lojaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Loja não encontrada."));
    }

    /** Usado pelos outros módulos antes de qualquer operação dentro de uma loja. */
    @Transactional(readOnly = true)
    public void garantirQueExiste(UUID lojaId) {
        if (!lojas.existsById(lojaId)) {
            throw new RecursoNaoEncontradoException("Loja não encontrada.");
        }
    }

    public Loja atualizarConfiguracoes(UUID lojaId, LojaApi.Configuracoes pedido) {
        Loja loja = buscar(lojaId);
        loja.atualizarConfiguracoes(pedido.nome().strip(), pedido.antecedenciaMinimaMinutos(),
                pedido.janelaMaximaDias(), pedido.prazoCancelamentoHoras(),
                pedido.intervaloDeslocamentoMinutos(), pedido.nomeAtendenteVirtual().strip());
        return loja;
    }
}
