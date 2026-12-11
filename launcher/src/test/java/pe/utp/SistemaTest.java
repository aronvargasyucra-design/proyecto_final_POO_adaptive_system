package pe.utp;

import java.nio.file.*;
import java.util.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

/** Pruebas del sistema real. Cada caso usa una base aislada. */
class SistemaTest {
    @TempDir Path tmp;
    Configuracion cfg;
    PluginManager gestor;
    Documento corto = new Documento("x","Sol mar");
    Path raiz = Path.of("..");
    @BeforeEach void preparar() throws Exception {
        cfg = Configuracion.leer(raiz.resolve("config.json"));
        gestor = new PluginManager(cfg.plugins());
    }
    RegistroRepository db() throws Exception {
        return new RegistroRepository("jdbc:h2:file:"+tmp.resolve("prueba").toAbsolutePath(),
                                      raiz.resolve("db/schema.sql"));
    }
    AdaptiveMonitor monitor() { return new AdaptiveMonitor(gestor,10,500); }
    AdaptiveMonitor sim(long ms) {
        var t = Arrays.stream(new long[]{0,ms,0,1}).iterator();
        return new AdaptiveMonitor(gestor,10,500,()->t.nextLong()*1_000_000);
    }
    @Test void unicode() {
        var d = new Documento("ñ","á🌞");
        assertEquals(6,d.bytes());
        assertEquals(2,d.caracteres());
    }
    @Test void invalido() {
        assertThrows(IllegalArgumentException.class,()->new Documento("a",null));
        assertThrows(IllegalArgumentException.class,()->new Documento("a","   "));
        assertThrows(IllegalArgumentException.class,()->new Documento("","x"));
    }
    @Test void rapido() {
        Registro r = monitor().procesar(corto);
        assertEquals("Fast",r.plugin());
        assertTrue(r.resultado().contains("palabras = 2"));
    }
    @Test void umbralExacto() {
        assertEquals("Precise",monitor().procesar(new Documento("x","a".repeat(10))).plugin());
    }
    @Test void scalaReal() {
        var r = monitor().procesar(new Documento("x","Sol sol mar"));
        assertTrue(r.resultado().contains("sol (2)"));
        assertTrue(r.resultado().contains("Distintas = 2"));
    }
    @Test void empateLexico() {
        assertTrue(monitor().procesar(new Documento("x","tierra agua")).resultado().contains("agua (1)"));
    }
    @Test void latenciaIgual() {
        var m = sim(500);
        m.procesar(corto);
        assertEquals("Fast",m.procesar(corto).plugin());
    }
    @Test void latenciaAlta() {
        var m = sim(501);
        m.procesar(corto);
        var r = m.procesar(new Documento("a","a\u0001b"));
        assertEquals("Safe",r.plugin());
        assertTrue(r.resultado().endsWith("= 1"));
        assertEquals(501,r.previa());
    }
    @Test void prioridadTamano() {
        var m = sim(501);
        m.procesar(corto);
        assertEquals("Precise",m.procesar(new Documento("a","x".repeat(11))).plugin());
    }
    @Test void reflection() {
        assertEquals(Set.of("Fast","Safe","Precise"),gestor.disponibles());
        assertThrows(IllegalArgumentException.class,()->new PluginManager(List.of("pe.utp.Documento")));
        assertThrows(IllegalArgumentException.class,()->new PluginManager(List.of("pe.utp.NoExiste")));
        assertThrows(IllegalArgumentException.class,()->new PluginManager(List.of("otro.X")));
    }
    @Test void duplicado() {
        assertThrows(IllegalArgumentException.class,()->new PluginManager(List.of("pe.utp.FastProcessor","pe.utp.FastProcessor")));
    }
    @Test void incompatible() {
        var c = new Context(10,0,10,500);
        assertThrows(IllegalStateException.class,()->gestor.obtener("Fast",c));
        assertThrows(IllegalStateException.class,()->gestor.obtener("Otro",c));
    }
    @Test void umbralesInvalidos() {
        assertThrows(IllegalArgumentException.class,()->new AdaptiveMonitor(gestor,0,1));
        assertThrows(IllegalArgumentException.class,()->new Configuracion(10,0,"x",List.of()));
    }
    @Test void json() throws Exception {
        var p = tmp.resolve("otro.json");
        Files.writeString(p,"{\"limiteBytes\":15,\"limiteMs\":2,\"url\":\"jdbc:h2:file:./tmp\",\"plugins\":[]}");
        assertEquals(15,Configuracion.leer(p).limiteBytes());
    }
    @Test void archivo() throws Exception {
        assertTrue(Main.leer(raiz.resolve("ejemplos/extenso.txt")).bytes() >= 102400);
        assertThrows(IllegalArgumentException.class,()->Main.leer(Path.of("x.pdf")));
    }
    @Test void crudPersistente() throws Exception {
        long id;
        try (var repo = db()) {
            id = repo.guardar(monitor().procesar(corto));
            assertTrue(repo.anotar(id,"O'Brien"));
        }
        try (var repo = db()) {
            assertEquals("O'Brien",repo.listar().getFirst().nota());
            assertTrue(repo.eliminar(id));
            assertFalse(repo.eliminar(id));
            assertFalse(repo.anotar(id,"x"));
            assertTrue(repo.listar().isEmpty());
        }
    }
    @Test void demostracion() throws Exception {
        try (var repo = db()) {
            new Main(new Scanner("6\n0\n"),cfg,repo).menu();
            assertEquals(List.of("Fast","Safe","Precise"),
                repo.listar().reversed().stream().map(Registro::plugin).toList());
        }
    }
    @Test void consola() throws Exception {
        try (var repo = db()) {
            String pasos = "9\n1\na\nhola\n2\n../ejemplos/breve.txt\n4\n1\nnota\n3\n5\n2\nNO\n5\n2\nSI\n0\n";
            new Main(new Scanner(pasos),cfg,repo).menu();
            assertEquals(1,repo.listar().size());
            assertEquals("nota",repo.listar().getFirst().nota());
        }
    }

    @Test void cancelarYConservar() throws Exception {
        try (var repo = db()) {
            new Main(new Scanner("3\n1\na\nhola\n5\n1\nNO\n3\n0\n"),cfg,repo).menu();
            assertEquals("a",repo.listar().getFirst().nombre());
        }
    }
    @Test void entradaInvalidaNoInterrumpeSesion() throws Exception {
        try (var repo = db()) {
            new Main(new Scanner("1\nfallo\n   \n1\ncorrecto\ntexto\n0\n"),cfg,repo).menu();
            assertEquals(1,repo.listar().size());
            assertEquals("correcto",repo.listar().getFirst().nombre());
        }
    }
}
