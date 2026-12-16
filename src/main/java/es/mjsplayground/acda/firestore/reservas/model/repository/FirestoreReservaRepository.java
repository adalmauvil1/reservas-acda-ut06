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
    // TODO 2d: HECHO construir la consulta con los filtros y ordenar en Firestore.
      Query consulta = reservas;
      if (espacio != null && !espacio.isBlank()){
        consulta  = consulta.whereEqualTo("espacio", espacio);
      }
      if (fecha != null && !fecha.isBlank()){
        consulta = consulta.whereEqualTo("fecha", fecha);
      }
      if (minimo != null){
        consulta = consulta.whereGreaterThanOrEqualTo("asistentes", minimo);
      }

      if (minimo != null) {
        consulta = consulta.orderBy("asistentes").orderBy(FieldPath.documentId());
      } else {
        consulta = consulta.orderBy(FieldPath.documentId());
      }

      List<QueryDocumentSnapshot> documentos = esperar(consulta.get()).getDocuments();
      List<Reserva> resultado = new ArrayList<>();
      for (QueryDocumentSnapshot documento : documentos) {
        resultado.add(mapear(documento));
      }
      return resultado;

  }

  public Reserva actualizar(String id, Reserva r) {
    // TODO 2c: HECHO actualizar un documento existente sin cambiar su ID.
    if (r.id() != null && !Objects.equals(r.id(), id)) {
      throw new IllegalArgumentException("No se puede modificar el id de la reserva");
    }

    DocumentReference reference = reservas.document(id);
    esperar(reference.set(r));

    DocumentSnapshot documentSnapshot = esperar(reference.get());
    return mapear(documentSnapshot);
  }

  public void eliminar(String id) {
    // TODO 2c: HECHO esperar la eliminación del documento.
    DocumentReference referencia = reservas.document(id);
    esperar(referencia.delete());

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
    // TODO 2a: HECHO convertir un snapshot comprobando tipos, identidad y causas.
    if (d == null || !d.exists()){
      throw new UnsupportedOperationException("No existe el snapshot");
    }
    try {

      String id = d.getId();
      String espacio = d.getString("espacio");
      if (espacio == null || espacio.isBlank()){
        throw new UnsupportedOperationException("Falta el campo espacio");
      }
      String fecha = d.getString("fecha");
      if (fecha == null || fecha.isBlank()){
        throw new UnsupportedOperationException("Falta la fecha por añadir");
      }
      String responsable = d.getString("responsable");
      if (responsable == null || responsable.isBlank()){
        throw new UnsupportedOperationException("Falta el campo responsable");
      }
      String estado = d.getString("estado");
      if (estado == null || estado.isBlank()){
        throw new UnsupportedOperationException("Falta el campo estado");
      }

      int inicio = Math.toIntExact(d.getLong("inicio"));
      int fin = Math.toIntExact(d.getLong("fin"));

      int asistentes = Math.toIntExact(d.getLong("asistentes"));
      List<String> equipo = (List<String>) d.get("equipo");

      Map<String, String> detalles = (Map<String, String>) Objects.requireNonNull(d.getData()).get("detalles");
      String motivoCancelacion = d.getString("motivoCancelacion");

      return new Reserva(id, espacio, fecha, inicio, fin, responsable, asistentes, equipo,detalles , estado, motivoCancelacion);
    } catch (Exception e) {
        throw new IllegalStateException(e);
    }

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
