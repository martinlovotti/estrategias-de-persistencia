package ar.edu.unq.epersgeist.config;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import ar.edu.unq.epersgeist.modelo.excepciones.*;
import ar.edu.unq.epersgeist.persistencia.dao.excepciones.*;

@RestControllerAdvice
public class GlobalExceptionHandler {


    // Excepciones del modelo
    @ExceptionHandler({
            EspirituNoEstaLibreException.class,
            EspirituNoEstaLibreODiferenteUbicacion.class,
            EspirituNoPuedeSerInvocadoException.class,
            ExorcistaConDistintaUbicacionException.class,
            ExorcistaSinAngelesException.class,
            EspirituYaConectadoException.class,
            MediumSinManaSuficienteException.class,
            NivelDeConexionMaximoException.class
    })
    public ResponseEntity<String> handleBusinessExceptions(Exception e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
    }

    // Excepciones not found
    @ExceptionHandler({
            EspirituNoEncontradoException.class,
            EspirituInexistenteEnBDException.class,
            MediumInexistenteEnBDException.class,
            UbicacionInexistenteEnBDException.class,
            UbicacionesNoConectadasException.class
    })
    public ResponseEntity<String> handleNotFoundExceptions(Exception e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
    }

    // Excepciones de ya existenes en db
    @ExceptionHandler({
            EspirituYaExisteEnBDException.class,
            MediumYaExisteEnBDException.class,
            UbicacionYaExisteEnBDException.class
    })
    public ResponseEntity<String> handleDaoConflict(Exception e) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
    }

    // Validaciones y constraints
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<String> handleValidationExceptions(MethodArgumentNotValidException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body("Datos inválidos");
    }


    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<String> handleDataIntegrityViolation(DataIntegrityViolationException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body("violación de restricción en la base de datos");
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleIllegalArgument(IllegalArgumentException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
    }

    // Errores inesperados
    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleGenericException(Exception e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error interno inesperado");
    }
}

