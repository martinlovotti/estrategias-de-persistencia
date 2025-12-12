package ar.edu.unq.epersgeist.modelo;

import lombok.*;

@Data
@Getter @Setter @NoArgsConstructor @ToString
public class ConexionPsionica {

    private Long id;
    private Ubicacion destino;
    private Long costoMana;

    public ConexionPsionica(Ubicacion ubicacion, Long costoMana) {
        if (costoMana < 0 || costoMana > 100) {
            throw new IllegalArgumentException("El costo de maná debe estar entre 0 y 100.");
        }
        this.destino = ubicacion;
        this.costoMana = costoMana;
    }
}
