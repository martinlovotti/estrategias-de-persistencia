package ar.edu.unq.epersgeist.controller.dto.medium;

import ar.edu.unq.epersgeist.modelo.Medium;

public record ActualizarMediumDTO(String nombre,
                                  Integer manaMax,
                                  Integer mana) {

    public Medium aModelo(Medium medium) {
        medium.setNombre(this.nombre);
        medium.setManaMax(this.manaMax);
        medium.setMana(this.mana);
        return medium;
    }

}
