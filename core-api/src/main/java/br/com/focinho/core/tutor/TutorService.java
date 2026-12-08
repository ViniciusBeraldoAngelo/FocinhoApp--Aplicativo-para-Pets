package br.com.focinho.core.tutor;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.focinho.core.comum.RecursoNaoEncontradoException;
import br.com.focinho.core.comum.RegraNegocioException;
import br.com.focinho.core.comum.Telefone;
import br.com.focinho.core.loja.LojaService;

@Service
@Transactional
public class TutorService {

    private final TutorRepository tutores;
    private final PetRepository pets;
    private final LojaService lojas;

    public TutorService(TutorRepository tutores, PetRepository pets, LojaService lojas) {
        this.tutores = tutores;
        this.pets = pets;
        this.lojas = lojas;
    }

    public Tutor criar(UUID lojaId, TutorApi.CriarTutor pedido) {
        lojas.garantirQueExiste(lojaId);
        String telefone = Telefone.normalizar(pedido.telefone());
        if (tutores.existsByLojaIdAndTelefone(lojaId, telefone)) {
            throw new RegraNegocioException("Já existe um tutor com esse telefone nesta loja.");
        }
        String endereco = pedido.endereco() == null || pedido.endereco().isBlank() ? null : pedido.endereco().strip();
        return tutores.save(new Tutor(lojaId, pedido.nome().strip(), telefone, endereco));
    }

    @Transactional(readOnly = true)
    public List<Tutor> listar(UUID lojaId) {
        lojas.garantirQueExiste(lojaId);
        return tutores.findByLojaIdOrderByNome(lojaId);
    }

    /** O agente usa esta busca para reconhecer quem está mandando mensagem. */
    @Transactional(readOnly = true)
    public Optional<Tutor> buscarPorTelefone(UUID lojaId, String telefone) {
        lojas.garantirQueExiste(lojaId);
        return tutores.findByLojaIdAndTelefone(lojaId, Telefone.normalizar(telefone));
    }

    @Transactional(readOnly = true)
    public Tutor buscar(UUID lojaId, UUID tutorId) {
        return tutores.findByIdAndLojaId(tutorId, lojaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Tutor não encontrado."));
    }

    public Pet adicionarPet(UUID lojaId, UUID tutorId, TutorApi.CriarPet pedido) {
        Tutor tutor = buscar(lojaId, tutorId); // garante que o tutor é desta loja
        return pets.save(new Pet(lojaId, tutor.getId(), pedido.nome().strip(), pedido.especie(),
                pedido.porte(), vazioComoNulo(pedido.raca()), vazioComoNulo(pedido.observacoes())));
    }

    @Transactional(readOnly = true)
    public List<Pet> listarPets(UUID lojaId, UUID tutorId) {
        buscar(lojaId, tutorId);
        return pets.findByLojaIdAndTutorIdOrderByNome(lojaId, tutorId);
    }

    /** Pet de um tutor desta loja. Pet de outro tutor responde como inexistente (RN07). */
    @Transactional(readOnly = true)
    public Pet buscarPet(UUID lojaId, UUID tutorId, UUID petId) {
        return pets.findByIdAndLojaIdAndTutorId(petId, lojaId, tutorId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pet não encontrado para este tutor."));
    }

    private static String vazioComoNulo(String valor) {
        return valor == null || valor.isBlank() ? null : valor.strip();
    }
}
