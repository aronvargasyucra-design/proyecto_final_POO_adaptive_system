package com.tuuniversidad.launcher;

import com.tuuniversidad.domain.Documento;
import com.tuuniversidad.adaptive.core.AdaptiveMonitor;
import com.tuuniversidad.adaptive.core.PluginManager;
import com.tuuniversidad.plugin.api.DocumentProcessor;
import com.tuuniversidad.persistence.RegistroRepository;

import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== SISTEMA ADAPTATIVO DE DOCUMENTOS ===");

        // 1. Cargar los plugins
        PluginManager manager = new PluginManager();
        List<String> nombresClases = Arrays.asList(
                "com.tuuniversidad.plugins.java.FastProcessor",
                "com.tuuniversidad.plugins.java.SafeProcessor",
                "com.tuuniversidad.plugins.scala.PreciseProcessor"
        );
        List<DocumentProcessor> plugins = manager.cargarPlugins(nombresClases);
        AdaptiveMonitor monitor = new AdaptiveMonitor();
        RegistroRepository repo = new RegistroRepository();

        // 2. Pedir datos al usuario
        Scanner scanner = new Scanner(System.in);
        System.out.println("\nIngresa el nombre del documento:");
        String nombre = scanner.nextLine();

        System.out.println("Ingresa el contenido del documento");
        String contenido = scanner.nextLine();

        // 3. Crear el documento real con los datos del usuario
        Documento docUsuario = new Documento(nombre, contenido);
        
        System.out.println("\nProcesando tu documento...");
        System.out.println("Tamaño: " + docUsuario.getTamanoKB() + " KB");

        // 4. El sistema decide qué plugin usar
        probarEscenario(monitor, plugins, docUsuario, repo);
    }

    private static void probarEscenario(AdaptiveMonitor monitor, List<DocumentProcessor> plugins, Documento doc, RegistroRepository repo) {
        DocumentProcessor elegido = monitor.selectProcessor(doc, plugins);

        if (elegido == null) {
            System.out.println("Error: No se encontró un plugin adecuado.");
            return;
        }

        long inicio = System.currentTimeMillis();
        String resultado = elegido.process(doc);
        long fin = System.currentTimeMillis();
        long tiempo = fin - inicio;

        monitor.registrarTiempo(tiempo);

        System.out.println("Plugin elegido: " + elegido.id());
        System.out.println("Resultado: " + resultado);
        System.out.println("Tiempo: " + tiempo + " ms");

        if (repo != null) {
            repo.guardarRegistro(doc.getNombre(), elegido.id(), tiempo, resultado);
            System.out.println("[Base de Datos] Registro guardado exitosamente en H2.");
        }
    }
}