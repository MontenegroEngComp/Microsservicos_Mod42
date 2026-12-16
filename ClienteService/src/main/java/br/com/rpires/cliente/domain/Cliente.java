package br.com.rpires.cliente.domain;

import org.hibernate.validator.constraints.br.CPF;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Document(collection = "cliente")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Cliente {

    // Aparece na resposta, mas é ignorado se vier na requisição.
    @Id
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String id;

    @NotBlank
    @Size(max = 50)
    private String nome;

    @NotBlank
    @CPF
    @Pattern(regexp = "\\d{11}", message = "deve ter 11 números, sem pontos")
    @Indexed(unique = true)
    private String cpf;

    @NotBlank
    @Email
    @Indexed(unique = true)
    private String email;

    @NotBlank
    @Pattern(regexp = "\\d{10,11}", message = "deve ter o DDD e o número, só com algarismos")
    private String telefone;

    @NotBlank
    @Size(max = 100)
    private String cidade;

    @NotBlank
    @Pattern(regexp = "[A-Z]{2}", message = "deve ter 2 letras maiúsculas, como SP")
    private String estado;
}
