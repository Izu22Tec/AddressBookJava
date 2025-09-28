package com.tecmilenio.addressbook;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.Scanner;

public class Main {

    private static final Scanner SC = new Scanner(System.in);

    public static void main(String[] args) {
        Path csv = Paths.get("data", "contacts.csv"); // archivo de persistencia
        AddressBook ab = new AddressBook();
        ab.load(csv);

        while (true) {
            System.out.println("\n=== AddressBook ===");
            System.out.println("1) list   - Listar contactos");
            System.out.println("2) create - Crear contacto");
            System.out.println("3) delete - Borrar contacto");
            System.out.println("4) save   - Guardar cambios");
            System.out.println("5) load   - Recargar desde archivo");
            System.out.println("Extras:");
            System.out.println("6) update - Actualizar nombre por número");
            System.out.println("7) search - Buscar por nombre");
            System.out.println("8) export - Exportar ordenado por nombre");
            System.out.println("9) salir  - Guardar y salir");
            System.out.print("Elige opción: ");

            String op = SC.nextLine().trim().toLowerCase();
            switch (op) {
                case "1":
                case "list":
                    ab.list();
                    break;
                case "2":
                case "create":
                    handleCreate(ab);
                    break;
                case "3":
                case "delete":
                    handleDelete(ab);
                    break;
                case "4":
                case "save":
                    ab.save(csv);
                    System.out.println("Guardado en " + csv.toString());
                    break;
                case "5":
                case "load":
                    ab.load(csv);
                    System.out.println("Archivo recargado desde " + csv.toString());
                    break;
                case "6":
                case "update":
                    handleUpdate(ab);
                    break;
                case "7":
                case "search":
                    handleSearch(ab);
                    break;
                case "8":
                case "export":
                    Path out = Paths.get("data", "contacts_sorted.csv");
                    ab.exportSorted(out);
                    break;
                case "9":
                case "salir":
                case "exit":
                case "quit":
                    ab.save(csv);
                    System.out.println("Cambios guardados. ¡Hasta pronto!");
                    return;
                default:
                    System.out.println("Opción no válida.");
            }
        }
    }

    private static void handleCreate(AddressBook ab) {
        System.out.print("Nombre: ");
        String name = SC.nextLine().trim();
        System.out.print("Número (solo dígitos + opcional '+' inicial): ");
        String number = SC.nextLine().trim();
        if (!isValidNumber(number)) {
            System.out.println("Número inválido. Ejemplos válidos: 8112345678, +528112345678");
            return;
        }
        if (ab.create(number, name)) {
            System.out.println("Contacto creado.");
        }
    }

    private static void handleDelete(AddressBook ab) {
        System.out.print("Número a borrar: ");
        String number = SC.nextLine().trim();
        if (ab.delete(number)) {
            System.out.println("Contacto eliminado.");
        }
    }

    private static void handleUpdate(AddressBook ab) {
        System.out.print("Número a actualizar: ");
        String number = SC.nextLine().trim();
        System.out.print("Nuevo nombre: ");
        String name = SC.nextLine().trim();
        if (ab.update(number, name)) {
            System.out.println("Contacto actualizado.");
        }
    }

    private static void handleSearch(AddressBook ab) {
        System.out.print("Buscar nombre que contenga: ");
        String q = SC.nextLine();
        Map<String, String> r = ab.searchByName(q);
        if (r.isEmpty()) {
            System.out.println("Sin resultados.");
        } else {
            System.out.println("Resultados:");
            r.forEach((num, nm) -> System.out.println(num + " : " + nm));
        }
    }

    private static boolean isValidNumber(String n) {
        if (n == null || n.isEmpty()) return false;
        if (n.startsWith("+")) {
            n = n.substring(1);
        }
        for (char c : n.toCharArray()) {
            if (!Character.isDigit(c)) return false;
        }
        return n.length() >= 7 && n.length() <= 15;
    }
}
