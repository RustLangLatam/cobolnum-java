package io.github.rustlanglatam.cobolnum;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/**
 * The library outside a named module: its classes loaded on a plain classpath
 * (as a fat jar does) and its sources compiled without {@code module-info.java}.
 */
class ClasspathLoadingTest {

  /**
   * Loads every exception class in the unnamed module of a fresh loader. The
   * classes come from the jar named by the system property {@code cobolnum.jar}
   * when it is set, otherwise from wherever the library classes were loaded.
   */
  @Test
  void exceptionHierarchyLoadsInTheUnnamedModule() throws Exception {
    String jar = System.getProperty("cobolnum.jar");
    Path location = jar != null && !jar.isEmpty()
        ? Path.of(jar)
        : Path.of(CobolNumException.class.getProtectionDomain().getCodeSource().getLocation().toURI());
    List<String> names = exceptionClassNames(location);
    assertTrue(names.size() > 20, "found only " + names);

    try (URLClassLoader loader = new URLClassLoader(
        new URL[] {location.toUri().toURL()}, null)) {
      for (String name : names) {
        Class<?> c = Class.forName(name, true, loader);
        assertFalse(c.getModule().isNamed(), name + " loaded in a named module");
        assertTrue(Throwable.class.isAssignableFrom(c), name);
      }
    }
  }

  /**
   * Compiles the library sources without {@code module-info.java}, as a
   * project that copies them into its own tree does. javac rejects a sealed
   * class in the unnamed module that permits a subclass in another package.
   */
  @Test
  void sourcesCompileInTheUnnamedModule() throws Exception {
    Path src = Path.of("src", "main", "java");
    List<String> args = new ArrayList<>();
    try (Stream<Path> files = Files.walk(src)) {
      files.filter(p -> p.toString().endsWith(".java"))
          .filter(p -> !p.getFileName().toString().equals("module-info.java"))
          .forEach(p -> args.add(p.toString()));
    }
    Path out = Files.createTempDirectory("cobolnum-unnamed");
    Path argFile = out.resolve("sources.txt");
    Files.write(argFile, args);
    Path javac = Path.of(System.getProperty("java.home"), "bin", "javac");
    Process p = new ProcessBuilder(javac.toString(), "--release", "17", "-nowarn",
            "-d", out.resolve("classes").toString(), "@" + argFile)
        .redirectErrorStream(true)
        .start();
    String log = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
    assertEquals(0, p.waitFor(), log);
  }

  private static List<String> exceptionClassNames(Path location) throws IOException {
    List<String> entries = new ArrayList<>();
    if (Files.isDirectory(location)) {
      try (Stream<Path> files = Files.walk(location)) {
        files.forEach(p -> entries.add(location.relativize(p).toString().replace('\\', '/')));
      }
    } else {
      try (JarFile jf = new JarFile(location.toFile())) {
        jf.stream().map(JarEntry::getName).forEach(entries::add);
      }
    }
    List<String> names = new ArrayList<>();
    for (String e : entries) {
      if (e.startsWith("io/github/rustlanglatam/cobolnum/") && e.endsWith("Exception.class")) {
        names.add(e.substring(0, e.length() - ".class".length()).replace('/', '.'));
      }
    }
    return names;
  }
}
