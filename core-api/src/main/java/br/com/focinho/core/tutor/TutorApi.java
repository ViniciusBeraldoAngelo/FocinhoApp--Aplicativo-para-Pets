package br.com.focinho.core.tutor;

import java.util.UUID;

import br.com.focinho.core.comum.Porte;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public final class TutorApi {

    private TutorApi() {
    }

    public record CriarTutor(
            @NotBlank(message = "Informe o nome do tutor.") @Size(max = 120) String nome,
            @NotBlank(message = "Informe o telefone.") String telefone,
            @Size(max = 300) String endereco) {
    }

    public record TutorResposta(UUID id, String nome, String telefone, String endereco) {

        static TutorResposta de(Tutor t) {
            return new TutorResposta(t.getId(), t.getNome(), t.getTelefone(), t.getEndereco());
        }
    }

    public record CriarPet(
            @NotBlank(message = "Informe o nome do pet.") @Size(max = 60) String nome,
            @NotNull(message = "Informe a espécie: CAO ou GATO.") Especie especie,
            @NotNull(message = "Informe o porte: PEQUENO, MEDIO, GRANDE ou GIGANTE.") Porte porte,
            @Size(max = 60) String raca,
            @Size(max = 500) String observacoes) {
    }

    public record PetResposta(UUID id, UUID tutorId, String nome, Especie especie, Porte porte, String raca,
            String observacoes) {

        static PetResposta de(Pet p) {
            return new PetResposta(p.getId(), p.getTutorId(), p.getNome(), p.getEspecie(), p.getPorte(),
                    p.getRaca(), p.getObservacoes());
        }
    }
}
