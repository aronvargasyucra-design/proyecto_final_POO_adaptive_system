package pe.utp;


import java.nio.file.*;
import java.util.*;
import java.io.*;
import java.sql.SQLException;
import java.util.Scanner; // <-- AGREGA ESTA

/** Consola interactiva. Los archivos de configuración se leen desde la raíz. */
public final class Main {
    private final Scanner in;
    private final Configuracion cfg;
    private final PluginManager gestor;
    private final AdaptiveMonitor monitor;
    private final RegistroRepository repo;

    public Main(Scanner in, Configuracion cfg, RegistroRepository repo) {
        this.in = in;
        this.cfg = cfg;
        this.repo = repo;
                
        gestor = new PluginManager(cfg.plugins());
        if (!gestor.disponibles().containsAll(Set.of("Fast", "Safe", "Precise")))
            throw new IllegalArgumentException("Faltan procesadores en config.json");
        monitor = new AdaptiveMonitor(gestor, cfg.limiteBytes(), cfg.limiteMs());
    }

    public static void main(String[] args) throws Exception {
        var cfg = Configuracion.leer(Path.of("config.json"));
        try (var db = new RegistroRepository(cfg.url(), Path.of("db/schema.sql"))) {
            new Main(new Scanner(System.in), cfg, db).menu();
        }
    }

    private String pedir(String etiqueta) {
        System.out.print(etiqueta + " > ");
        return in.nextLine();
    }

    private void guardar(Registro r) throws SQLException {
        long id = repo.guardar(r);
        System.out.printf("#%d  %s  |  %s  |  %d bytes  |  anterior %d ms  |  actual %d ms%n%s%n%s%n",
            id, r.nombre(), r.plugin(), r.bytes(), r.previa(), r.tiempo(), r.motivo(), r.resultado());
        System.out.printf("Regla aplicada: %s%n", regla(r));
    }

    /** Explica los umbrales vigentes al procesar, sin volver a seleccionar el plugin. */
    private String regla(Registro r) {
        String tamano = r.bytes() + " bytes";
        if ("Precise".equals(r.plugin()))
            return tamano + " >= " + cfg.limiteBytes() + " bytes (prioridad de tamaño)";
        return tamano + " < " + cfg.limiteBytes() + " bytes y " + r.previa()
            + ("Safe".equals(r.plugin()) ? " ms > " : " ms <= ") + cfg.limiteMs() + " ms";
    }

    private void historial() throws SQLException {
        var filas = repo.listar();
        if (filas.isEmpty()) System.out.println("Todavía no hay registros.");
        for (Registro r : filas) {
            System.out.printf("%n#%d | %s | %s | %s | %d bytes%n", r.id(), r.nombre(),
                r.plugin(), r.fecha(), r.bytes());
            System.out.printf("Anterior: %d ms | Actual: %d ms | %s%n%s%nNota: %s%n",
                r.previa(), r.tiempo(), r.motivo(), r.resultado(),
                r.nota().isBlank() ? "Sin nota" : r.nota());
        }
    }

    /** Sesión separada con duraciones controladas y registros identificados. */
    void demo() throws SQLException {
        System.out.println("DEMO | Reloj simulado. Los algoritmos y JDBC se ejecutan realmente.");
        var tiempos = Arrays.stream(new long[]{0, cfg.limiteMs() + 100, 0, 15, 0, 40}).iterator();
        var m = new AdaptiveMonitor(gestor, cfg.limiteBytes(), cfg.limiteMs(),
            () -> tiempos.nextLong() * 1_000_000);
        guardar(m.procesar(new Documento("DEMO-1", cfg.limiteBytes() > 20 ? "La clase lee" : "A")));
        guardar(m.procesar(new Documento("DEMO-2", cfg.limiteBytes() > 20 ? "Texto revisado" : "B")));
        guardar(m.procesar(new Documento("DEMO-3", "sol mar sol ".repeat(cfg.limiteBytes() / 12 + 1))));
    }

    static Documento leer(Path p) throws IOException {
        if (!p.toString().toLowerCase(Locale.ROOT).endsWith(".txt"))
            throw new IllegalArgumentException("Seleccione un archivo .txt UTF-8");
        return new Documento(p.getFileName().toString(), Files.readString(p));
    }

    void menu() {
        System.out.printf("DOCUMENTOS | %d bytes | %d ms | %s%n", cfg.limiteBytes(), cfg.limiteMs(), gestor.disponibles());
        while (true) {
            System.out.println("\n1 Texto   2 Archivo TXT   3 Historial   4 Anotar   5 Eliminar   6 Demo   0 Salir");
            if (!in.hasNextLine()) return;
            try {
                switch (in.nextLine().strip()) {
                    case "1" -> guardar(monitor.procesar(new Documento(pedir("Nombre"), pedir("Texto"))));
                    case "2" -> guardar(monitor.procesar(leer(Path.of(pedir("Ruta sin comillas")))));
                    case "3" -> historial();
                    case "4" -> System.out.println(repo.anotar(Long.valueOf(pedir("ID")), pedir("Nota"))
                        ? "Nota actualizada" : "ID inexistente");
                    case "5" -> {
                        long id = Long.parseLong(pedir("ID"));
                        if ("SI".equals(pedir("Escriba SI para confirmar")))
                            System.out.println(repo.eliminar(id) ? "Eliminado" : "ID inexistente");
                    }
                    case "6" -> demo();
                    case "0" -> { return; }
                    default -> System.out.println("Opción inválida");
                }
            } catch (NoSuchElementException e) { return; }
            catch (IOException | SQLException | IllegalArgumentException | IllegalStateException e) {
                System.err.println("Operación fallida. " + e.getMessage());
            }
        }
    }
}