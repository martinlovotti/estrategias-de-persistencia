package ar.edu.unq.epersgeist.modelo.excepciones;

public class EspirituNoEstaLibreODiferenteUbicacion extends RuntimeException {
    public EspirituNoEstaLibreODiferenteUbicacion() {
        super("El Espiritu ya pertenece a un Medium o Están en distintas ubicaciones");
    }
}
