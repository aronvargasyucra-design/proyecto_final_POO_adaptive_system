package com.tuuniversidad.plugins.scala

import com.tuuniversidad.domain.Documento
import com.tuuniversidad.plugin.api.DocumentProcessor

class PreciseProcessor extends DocumentProcessor {
  override def id(): String = "PreciseProcessor"

  override def supports(doc: Documento): Boolean = doc.getTamanoKB() >= 100

  override def process(doc: Documento): String = {
    // Lógica precisa: cuenta palabras (separadas por espacio)
    val palabras = doc.getContenido().split("\\s+").length
    s"Procesado preciso en Scala: $palabras palabras encontradas."
  }
}