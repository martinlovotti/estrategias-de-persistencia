package ar.edu.unq.epersgeist.modelo;

import ar.edu.unq.epersgeist.modelo.excepciones.EspirituNoEstaLibreException;
import ar.edu.unq.epersgeist.modelo.excepciones.EspirituNoPuedeSerInvocadoException;
import ar.edu.unq.epersgeist.modelo.excepciones.ExorcistaConDistintaUbicacionException;
import ar.edu.unq.epersgeist.modelo.excepciones.ExorcistaSinAngelesException;
import ar.edu.unq.epersgeist.modelo.util.GeneradorGlobal;
import lombok.*;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;


import java.util.List;

@Data @Getter @Setter @NoArgsConstructor @ToString
public class Medium {

    private Long id;
    private String nombre;
    private Integer mana;
    private Integer manaMax;
    private Ubicacion ubicacion;
    private GeoJsonPoint coordenada;

    public Medium(String nombre, Integer manaMax, Integer mana, Ubicacion ubicacion) {
        if (nombre == null || manaMax == null || mana == null || ubicacion == null || mana < 0 || manaMax < mana) {
            throw new IllegalArgumentException("campos invalidos");
        }
        this.nombre = nombre;
        this.manaMax = manaMax;
        this.mana = mana;
        this.ubicacion = ubicacion;
    }

    public Medium(String nombre, Integer manaMax, Integer mana, Ubicacion ubicacion, GeoJsonPoint coordenada) {
        if (nombre == null || manaMax == null || mana == null || ubicacion == null || mana < 0 || manaMax < mana) {
            throw new IllegalArgumentException("campos invalidos");
        }
        this.nombre = nombre;
        this.manaMax = manaMax;
        this.mana = mana;
        this.ubicacion = ubicacion;
        this.coordenada = coordenada;
    }

    public String getNombreUbicacion(){return ubicacion.getNombre();}

    public void recuperarMana(Integer cantidad) {
        if (mana + cantidad > manaMax) {
            mana = manaMax;
        } else {
            mana += cantidad;
        }
    }
  
    public void decrementarMana(Integer cantidad) {
        if (mana - cantidad < 0) {
            mana = 0;
        } else {
            mana -= cantidad;
        }
    }

    public void descansar(List<Espiritu> espiritus) {
        if (this.ubicacion.getTipo() == tipoUbicacion.CEMENTERIO) {
            recuperarMana((int)(this.ubicacion.getEnergia() * 0.5)); // 50%
        } else if (this.ubicacion.getTipo() == tipoUbicacion.SANTUARIO) {
            recuperarMana((int)(this.ubicacion.getEnergia() * 1.5)); // 150%
        }
        espiritus.forEach(Espiritu::descansar);
    }

    public void exorcizar(List<Espiritu> angeles, List<Espiritu> demonios) {
        if (angeles.isEmpty()) {throw new ExorcistaSinAngelesException();}

        String ubicacionAngeles = angeles.get(0).getUbicacion().getNombre();
        String ubicacionDemonios = demonios.get(0).getUbicacion().getNombre();
        if (!ubicacionAngeles.equals(ubicacionDemonios)) {
            throw new ExorcistaConDistintaUbicacionException();
        }

        int demoniosDisponibles = demonios.size();
        for (Espiritu angel : angeles) {
            if (demoniosDisponibles==0) break;
            Espiritu demonio = demonios.get(demonios.size() - demoniosDisponibles);
            int porcentajeAtaque = GeneradorGlobal.getRandom(10) + angel.getNivelDeConexion();
            if (porcentajeAtaque>100) porcentajeAtaque=100;
            int defensaDemonio = GeneradorGlobal.getRandom(100);
            if (porcentajeAtaque > defensaDemonio) {
                int danio = angel.getNivelDeConexion() / 2;
                demonio.reducirConexion(danio);
                if (demonio.getNivelDeConexion() == 0) {
                    demonio.liberarse();
                    demoniosDisponibles--;
                }
            } else {
                angel.reducirConexion(5);
                if (angel.getNivelDeConexion() == 0) {
                    angel.liberarse();
                }
            }
        }
    }

    public void invocar(Espiritu espiritu) {
        if(!espiritu.esLibre()){
            throw new EspirituNoEstaLibreException();
        }
        if (!puedeInvocarEspiritu(espiritu)) {
            throw new EspirituNoPuedeSerInvocadoException();
        }
        else if (getMana()>=10) {
            decrementarMana(10);
            espiritu.setUbicacion(getUbicacion());
            espiritu.setCoordenada(this.getCoordenada());
        }
    }

    public void mover(Ubicacion ubicacion, GeoJsonPoint punto, List<Espiritu> espiritus) {
        this.setUbicacion(ubicacion);
        this.setCoordenada(punto);
        espiritus.forEach(espiritu -> espiritu.mover(ubicacion, punto, this.getId()));
    }

    private boolean puedeInvocarEspiritu(Espiritu espiritu) {
        switch (this.getUbicacion().getTipo()) {
            case CEMENTERIO:
                return espiritu.getTipo() == tipoEspiritu.DEMONIACO;
            case SANTUARIO:
                return espiritu.getTipo() == tipoEspiritu.ANGELICAL;
            default:
                return false; // se puede agregar diferentes tipos de ubicacion a futuro
        }
    }
}
