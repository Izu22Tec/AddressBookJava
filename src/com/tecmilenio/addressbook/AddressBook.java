package com.tecmilenio.addressbook;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/**
 * AddressBook: Agenda telefónica simple respaldada por un archivo CSV.
 * 
 * - Estructura en memoria: HashMap<String, String> donde:
 *   clave   = número telefónico
 *   valor   = nombre del contacto
 *
 * - Persistencia: archivo de texto plano CSV con formato:
 *     numero,nombre
 *
 * - Métodos requeridos:
 *   load(Path), save(Path), list(), create(String, String), delete(String)
 *
 * - Extras:
 *   update(String, String), searchByName(String), exportSorted(Path)
 */
public class AddressBook {

    private final Map<String, String> contacts = new HashMap<>();

    /** Carga contactos desde un archivo CSV. Crea el archivo si no existe. */
    public void load(Path csvPath) {
        try {
            if (Files.notExists(csvPath)) {
                // Crear archivo vacío
                Files.createDirectories(csvPath.getParent());
                Files.createFile(csvPath);
                return;
            }
            List<String> lines = Files.readAllLines(csvPath, StandardCharsets.UTF_8);
            contacts.clear();
            for (String ln : lines) {
                if (ln == null) continue;
                String line = ln.trim();
                if (line.isEmpty()) continue;
                String[] pair = parseCsvLine(line);
                if (pair.length >= 2) {
                    String number = pair[0].trim();
                    String name = pair[1].trim();
                    if (!number.isEmpty()) {
                        contacts.put(number, name);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error al cargar archivo: " + e.getMessage());
        }
    }

    /** Guarda los contactos actuales en un archivo CSV. */
    public void save(Path csvPath) {
        try {
            Files.createDirectories(csvPath.getParent());
            List<String> out = new ArrayList<>();
            for (Map.Entry<String, String> e : contacts.entrySet()) {
                out.add(toCsvLine(e.getKey(), e.getValue()));
            }
            Files.write(csvPath, out, StandardCharsets.UTF_8, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.CREATE);
        } catch (IOException e) {
            System.err.println("Error al guardar archivo: " + e.getMessage());
        }
    }

    /** Muestra los contactos en consola. */
    public void list() {
        if (contacts.isEmpty()) {
            System.out.println("Contactos: (vacío)");
            return;
        }
        System.out.println("Contactos:");
        // Mostrar ordenados por número para una salida estable
        contacts.keySet().stream().sorted().forEach(num -> {
            System.out.println(num + " : " + contacts.get(num));
        });
    }

    /** Crea un contacto nuevo. Retorna true si se agregó; false si ya existe. */
    public boolean create(String number, String name) {
        if (number == null || number.trim().isEmpty()) {
            System.out.println("El número no puede estar vacío.");
            return false;
        }
        if (name == null || name.trim().isEmpty()) {
            System.out.println("El nombre no puede estar vacío.");
            return false;
        }
        if (contacts.containsKey(number)) {
            System.out.println("Ya existe un contacto con ese número.");
            return false;
        }
        contacts.put(number.trim(), name.trim());
        return true;
    }

    /** Elimina un contacto por número. Retorna true si existía. */
    public boolean delete(String number) {
        if (contacts.remove(number) != null) {
            return true;
        }
        System.out.println("No existe un contacto con ese número.");
        return false;
    }

    // === Extras (opcionales) ===

    /** Actualiza el nombre asociado a un número existente. */
    public boolean update(String number, String newName) {
        if (!contacts.containsKey(number)) {
            System.out.println("No existe un contacto con ese número.");
            return false;
        }
        contacts.put(number, newName);
        return true;
    }

    /** Busca por nombre (contiene, sin sensibilidad a mayúsculas). */
    public Map<String, String> searchByName(String query) {
        Map<String, String> result = new LinkedHashMap<>();
        if (query == null) return result;
        String q = query.toLowerCase(Locale.ROOT);
        contacts.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(e -> {
                    if (e.getValue() != null && e.getValue().toLowerCase(Locale.ROOT).contains(q)) {
                        result.put(e.getKey(), e.getValue());
                    }
                });
        return result;
    }

    /** Exporta los contactos ordenados por nombre a otro CSV. */
    public void exportSorted(Path outCsv) {
        try {
            List<Map.Entry<String, String>> list = new ArrayList<>(contacts.entrySet());
            list.sort(Comparator.comparing(Map.Entry::getValue, Comparator.nullsLast(String::compareToIgnoreCase)));
            List<String> out = new ArrayList<>();
            for (Map.Entry<String, String> e : list) {
                out.add(toCsvLine(e.getKey(), e.getValue()));
            }
            Files.write(outCsv, out, StandardCharsets.UTF_8, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.CREATE);
            System.out.println("Exportado a: " + outCsv.toAbsolutePath());
        } catch (IOException e) {
            System.err.println("Error al exportar: " + e.getMessage());
        }
    }

    // === Utilidades CSV (mínimas pero robustas) ===

    /** Serializa a CSV escapando comillas y delimitando cuando hay coma. */
    private String toCsvLine(String number, String name) {
        return escapeCsv(number) + "," + escapeCsv(name);
    }

    /** Parsea una línea CSV con dos columnas (número, nombre). */
    private String[] parseCsvLine(String line) {
        // Soportar nombre entre comillas que puede contener comas
        // Buscamos la primera coma real (no dentro de comillas)
        boolean inQuotes = false;
        StringBuilder first = new StringBuilder();
        StringBuilder second = new StringBuilder();
        StringBuilder current = first;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                inQuotes = !inQuotes; // alterna (dobles comillas se manejan luego)
                // Mantener comilla para procesar escapes
                current.append(c);
            } else if (c == ',' && !inQuotes && current == first) {
                // Cambiamos al segundo campo al encontrar la primera coma fuera de comillas
                current = second;
            } else {
                current.append(c);
            }
        }
        return new String[]{unescapeCsv(first.toString()), unescapeCsv(second.toString())};
    }

    private String escapeCsv(String s) {
        if (s == null) return "";
        boolean needsQuotes = s.contains(",") || s.contains("\"") || s.contains("\n") || s.contains("\r");
        String v = s.replace("\"", "\"\"");
        return needsQuotes ? "\"" + v + "\"" : v;
    }

    private String unescapeCsv(String s) {
        if (s == null) return "";
        String t = s.trim();
        if (t.startsWith("\"") && t.endsWith("\"") && t.length() >= 2) {
            t = t.substring(1, t.length() - 1).replace("\"\"", "\"");
        }
        return t;
    }
}
