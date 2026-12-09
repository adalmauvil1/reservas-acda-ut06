package es.mjsplayground.acda.firestore.reservas.model.entity;

import com.google.cloud.firestore.DocumentReference;
import es.mjsplayground.acda.firestore.reservas.model.repository.FirestoreReservaRepository;
import es.mjsplayground.acda.firestore.reservas.model.service.ReservaService;

import java.util.*;

public record Reserva(
    String id,
    String espacio,
    String fecha,
    int inicio,
    int fin,
    String responsable,
    int asistentes,
    List<String> equipo,
    Map<String, String> detalles,
    String estado,
    String motivoCancelacion) {

  public Reserva conId(String nuevoId) {
    // TODO 2a: devolver una reserva con el ID recibido y el resto de datos intactos.
    if (nuevoId == null){
      throw new UnsupportedOperationException("Etapa pendiente: identidad documental");
    }
    return new Reserva(
            nuevoId,
            this.espacio,
            this.fecha,
            this.inicio,
            this.fin,
            this.responsable,
            this.asistentes,
            this.equipo,
            this.detalles,
            this.estado,
            this.motivoCancelacion
    );
  }
}
