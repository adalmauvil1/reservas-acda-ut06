package es.mjsplayground.acda.firestore.reservas.model.repository;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.*;
import com.google.protobuf.Api;
import es.mjsplayground.acda.firestore.reservas.model.entity.Reserva;
import java.util.*;
import java.util.concurrent.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.print.Doc;

@Repository
public class FirestoreReservaRepository {
  private final CollectionReference reservas;

  @Autowired
  public FirestoreReservaRepository(Firestore db) {
    this(db.collection("reservas"));
  }

  public FirestoreReservaRepository(CollectionReference reservas) {
    this.reservas = reservas;
  }

  public Reserva crear(Reserva r) {
    // TODO 2b: crear un documento, esperar y devolver su ID.
    DocumentReference nuevoDocumento = reservas.document();
    esperar(nuevoDocumento.create(r));
    return conId(r, nuevoDocumento.getId());
  }

  public Optional<Reserva> obtener(String id) {
    // TODO 2b: leer y distinguir ausencia de fallo técnico.
    DocumentReference ref = reservas.document(id);
    ApiFuture<DocumentSnapshot> obtener = ref.get();
    DocumentSnapshot documento = esperar(obtener);
    if (documento.exists()){
      Optional<Reserva> reserva = Optional.ofNullable(mapear(documento));
      return reserva;
    }else{
      throw new UnsupportedOperationException(
              "No se pudo conseguir la reserva");
    }
  }

  public List<Reserva> listar(String espacio, String fecha, Integer minimo) {
    if ((espacio == null || espacio.isBlank()) && (fecha == null || fecha.isBlank()) && minimo == null) {
      Query consulta = reservas.orderBy(FieldPath.documentId());
      List<QueryDocumentSnapshot> documentos = esperar(consulta.get()).getDocuments();
      List<Reserva> resultado = new ArrayList<>();
      for (QueryDocumentSnapshot documento : documentos) {
        resultado.add(mapear(documento));
      }
      return resultado;
    }
    // TODO 2d: construir la consulta con los filtros y ordenar en Firestore.
    throw new UnsupportedOperationException("Etapa pendiente: filtros de reservas");
  }

  public Reserva actualizar(String id, Reserva r) {
    // TODO 2c: actualizar un documento existente sin cambiar su ID.
    DocumentReference reference = reservas.document(id);
    esperar(reference.set(r));
    esperar(reference.update("id", id));

    Reserva reserva = mapear((DocumentSnapshot) reference.get());
    if (!Objects.equals(reserva.id(), id)){
      throw new UnsupportedOperationException("No se ha modificado el id");
    }
    return reserva;
  }

  public void eliminar(String id) {
    // TODO 2c: esperar la eliminación del documento.
    throw new UnsupportedOperationException(
        "Etapa pendiente: 2: completar operaciones Firestore y conversión documental");
  }

  public Map<String, Object> datos(Reserva r) {
    Map<String, Object> campos = new HashMap<>();
    campos.put("espacio", r.espacio());
    campos.put("fecha", r.fecha());
    campos.put("inicio", r.inicio());
    campos.put("fin", r.fin());
    campos.put("responsable", r.responsable());
    campos.put("asistentes", r.asistentes());
    campos.put("equipo", r.equipo());
    campos.put("detalles", r.detalles());
    campos.put("estado", r.estado());
    campos.put("motivoCancelacion", r.motivoCancelacion());
    return campos;
  }

  @SuppressWarnings("unchecked")
  public Reserva mapear(DocumentSnapshot d) {
    // TODO 2a: convertir un snapshot comprobando tipos, identidad y causas.
    throw new UnsupportedOperationException("Etapa pendiente: mapeo documental");
  }

  public Reserva conId(Reserva r, String id) {
    return r.conId(id);
  }

  protected <T> T esperar(com.google.api.core.ApiFuture<T> future) {
    try {
      return future.get(20, TimeUnit.SECONDS);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new PersistenciaException("Consulta interrumpida", e);
    } catch (ExecutionException | TimeoutException e) {
      throw new PersistenciaException("No se pudo acceder a Firestore", e);
    }
  }
}
