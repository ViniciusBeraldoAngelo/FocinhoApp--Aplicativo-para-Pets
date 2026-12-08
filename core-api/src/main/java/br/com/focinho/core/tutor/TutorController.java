package br.com.focinho.core.tutor;

import java.net.URI;
import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.focinho.core.tutor.TutorApi.CriarPet;
import br.com.focinho.core.tutor.TutorApi.CriarTutor;
import br.com.focinho.core.tutor.TutorApi.PetResposta;
import br.com.focinho.core.tutor.TutorApi.TutorResposta;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/lojas/{lojaId}/tutores")
public class TutorController {

    private final TutorService servico;

    public TutorController(TutorService servico) {
        this.servico = servico;
    }

    @PostMapping
    ResponseEntity<TutorResposta> criar(@PathVariable UUID lojaId, @Valid @RequestBody CriarTutor pedido) {
        Tutor tutor = servico.criar(lojaId, pedido);
        return ResponseEntity.created(URI.create("/api/lojas/" + lojaId + "/tutores/" + tutor.getId()))
                .body(TutorResposta.de(tutor));
    }

    /** Sem filtro, lista todos; com ?telefone=, devolve no máximo um tutor. */
    @GetMapping
    List<TutorResposta> listar(@PathVariable UUID lojaId, @RequestParam(required = false) String telefone) {
        if (telefone != null) {
            return servico.buscarPorTelefone(lojaId, telefone).map(TutorResposta::de).stream().toList();
        }
        return servico.listar(lojaId).stream().map(TutorResposta::de).toList();
    }

    @GetMapping("/{tutorId}")
    TutorResposta buscar(@PathVariable UUID lojaId, @PathVariable UUID tutorId) {
        return TutorResposta.de(servico.buscar(lojaId, tutorId));
    }

    @PostMapping("/{tutorId}/pets")
    ResponseEntity<PetResposta> adicionarPet(@PathVariable UUID lojaId, @PathVariable UUID tutorId,
            @Valid @RequestBody CriarPet pedido) {
        Pet pet = servico.adicionarPet(lojaId, tutorId, pedido);
        return ResponseEntity
                .created(URI.create("/api/lojas/" + lojaId + "/tutores/" + tutorId + "/pets/" + pet.getId()))
                .body(PetResposta.de(pet));
    }

    @GetMapping("/{tutorId}/pets")
    List<PetResposta> listarPets(@PathVariable UUID lojaId, @PathVariable UUID tutorId) {
        return servico.listarPets(lojaId, tutorId).stream().map(PetResposta::de).toList();
    }
}
