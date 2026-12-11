package pe.utp

import scala.jdk.CollectionConverters.*
import java.util.Locale

/** Agrupa palabras sin distinguir mayúsculas y desempata por orden léxico. */
final class PreciseProcessor extends DocumentProcessor {
  override def id(): String = "Precise"
  override def supports(c: Context): Boolean = c.grande()
  override def execute(doc: Documento): Result[Analisis] = {
    val tokens = doc.palabras().asScala
    val frecuencias = tokens.groupMapReduce(_.toLowerCase(Locale.ROOT))(_ => 1)(_ + _)
    val (palabra, veces) = frecuencias.minBy { case (p, n) => (-n, p) }
    val detalle = s"Distintas = ${frecuencias.size}, más frecuente = ${palabra.take(48)} ($veces)"
    new Result(new Analisis(doc.caracteres(), tokens.size, detalle))
  }
}
