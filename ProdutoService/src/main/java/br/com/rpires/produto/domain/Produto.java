package br.com.rpires.produto.domain;

import java.math.BigDecimal;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Document(collection = "produto")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Produto {

    public enum Status {
        ATIVO, INATIVO
    }

    @Id
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String id;

    @NotBlank
    @Pattern(regexp = "[A-Za-z0-9-]{2,10}", message = "deve ter de 2 a 10 letras, números ou hifens")
    @Indexed(unique = true)
    private String codigo;

    @NotBlank
    @Size(max = 50)
    private String nome;

    @NotBlank
    @Size(max = 50)
    private String descricao;

    @NotNull
    @Positive
    @Digits(integer = 10, fraction = 2, message = "deve ter até 10 algarismos e 2 casas decimais")
    private BigDecimal valor;

    // Definido pelo serviço, e não por quem chama.
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Status status;
}
