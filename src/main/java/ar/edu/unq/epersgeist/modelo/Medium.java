package ar.edu.unq.epersgeist.modelo;

import ar.edu.unq.epersgeist.modelo.excepciones.ExpirituYaConectadoException;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;

public class Medium implements Serializable {

    private String nombre;
    private Integer manaMax;
    private Integer mana;
    private Set<Espiritu> espiritus = new HashSet<>();

    public Medium(String nombre, Integer manaMax, Integer mana) {
        this.nombre = nombre;
        this.manaMax = manaMax;
        this.mana = mana;
    }

    public void conectarseAEspiritu(Espiritu espiritu) {
        if(espiritus.contains(espiritu)) {
            throw new ExpirituYaConectadoException();
        }
        espiritus.add(espiritu);
    }

    public String getNombre() {
        return nombre;
    }

    public Integer getManaMax() {
        return manaMax;
    }

    public Integer getMana() {
        return mana;
    }

    public Set<Espiritu> getEspiritus() {
        return espiritus;
    }
}