package br.com.focinho.core.profissional;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.focinho.core.comum.RecursoNaoEncontradoException;
import br.com.focinho.core.loja.LojaService;

@Service
@Transactional
public class ProfissionalService {

    private final ProfissionalRepository profissionais;
    private final LojaService lojas;

    public ProfissionalService(ProfissionalRepository profissionais, LojaService lojas) {
        this.profissionais = profissionais;
        this.lojas = lojas;
    }

    public Profissional criar(UUID lojaId, ProfissionalApi.CriarProfissional pedido) {
        lojas.garantirQueExiste(lojaId);
        return profissionais.save(new Profissional(lojaId, pedido.nome().strip()));
    }

    @Transactional(readOnly = true)
    public List<Profissional> listar(UUID lojaId, boolean apenasAtivos) {
        lojas.garantirQueExiste(lojaId);
        return apenasAtivos
                ? profissionais.findByLojaIdAndAtivoTrueOrderByNome(lojaId)
                : profissionais.findByLojaIdOrderByNome(lojaId);
    }

    public Profissional atualizar(UUID lojaId, UUID profissionalId, ProfissionalApi.AtualizarProfissional pedido) {
        Profissional profissional = buscar(lojaId, profissionalId);
        profissional.atualizar(pedido.nome().strip(), pedido.ativo());
        return profissional;
    }

    @Transactional(readOnly = true)
    public Profissional buscar(UUID lojaId, UUID profissionalId) {
        return profissionais.findByIdAndLojaId(profissionalId, lojaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Profissional não encontrado."));
    }
}
