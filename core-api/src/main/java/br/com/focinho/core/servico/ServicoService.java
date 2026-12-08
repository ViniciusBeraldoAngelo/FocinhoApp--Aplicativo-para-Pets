package br.com.focinho.core.servico;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.focinho.core.comum.RecursoNaoEncontradoException;
import br.com.focinho.core.comum.RegraNegocioException;
import br.com.focinho.core.loja.LojaService;

@Service
@Transactional
public class ServicoService {

    private final ServicoRepository servicos;
    private final LojaService lojas;

    public ServicoService(ServicoRepository servicos, LojaService lojas) {
        this.servicos = servicos;
        this.lojas = lojas;
    }

    public Servico criar(UUID lojaId, ServicoApi.CriarServico pedido) {
        lojas.garantirQueExiste(lojaId);
        String nome = pedido.nome().strip();
        if (servicos.existsByLojaIdAndNomeIgnoreCase(lojaId, nome)) {
            throw new RegraNegocioException("Já existe um serviço chamado \"" + nome + "\".");
        }
        var precos = pedido.precos().stream().map(ServicoApi.Preco::paraDominio).toList();
        return servicos.save(new Servico(lojaId, nome, pedido.descricao(), precos));
    }

    @Transactional(readOnly = true)
    public List<Servico> listar(UUID lojaId, boolean apenasAtivos) {
        lojas.garantirQueExiste(lojaId);
        return apenasAtivos
                ? servicos.findByLojaIdAndAtivoTrueOrderByNome(lojaId)
                : servicos.findByLojaIdOrderByNome(lojaId);
    }

    @Transactional(readOnly = true)
    public Servico buscar(UUID lojaId, UUID servicoId) {
        return servicos.findByIdAndLojaId(servicoId, lojaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Serviço não encontrado."));
    }

    public Servico atualizar(UUID lojaId, UUID servicoId, ServicoApi.AtualizarServico pedido) {
        Servico servico = buscar(lojaId, servicoId);
        String nome = pedido.nome().strip();
        if (servicos.existsByLojaIdAndNomeIgnoreCaseAndIdNot(lojaId, nome, servicoId)) {
            throw new RegraNegocioException("Já existe um serviço chamado \"" + nome + "\".");
        }
        var precos = pedido.precos().stream().map(ServicoApi.Preco::paraDominio).toList();
        servico.atualizar(nome, pedido.descricao(), pedido.ativo(), precos);
        return servico;
    }
}
