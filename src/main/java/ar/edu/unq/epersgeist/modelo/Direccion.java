package ar.edu.unq.epersgeist.modelo;

import org.springframework.data.domain.Sort;

public enum Direccion {
    ASC(Sort.Direction.ASC),
    DESC(Sort.Direction.DESC);

    private final Sort.Direction springDirection;

    Direccion(Sort.Direction springDirection) {
        this.springDirection = springDirection;
    }

    public Sort.Direction toSpring() {
        return springDirection;
    }
}
