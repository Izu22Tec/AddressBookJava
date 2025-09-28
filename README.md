# AddressBook (Java)

Agenda telefónica simple usando `HashMap<String, String>` y persistencia en CSV.

## Requisitos
- JDK 11+ (probado con JDK 24)
- IntelliJ IDEA o consola

## Estructura
```
AddressBookJava/
  ├─ data/
  │   └─ contacts.csv
  └─ src/com/tecmilenio/addressbook/
      ├─ AddressBook.java
      └─ Main.java
```

## Menú principal
- `list`   : Lista contactos (ordenados por número).
- `create` : Pide nombre y número; crea contacto.
- `delete` : Pide número y elimina contacto.
- `save`   : Guarda CSV en `data/contacts.csv`.
- `load`   : Recarga desde `data/contacts.csv`.
- **Extras**:
  - `update` : Actualiza nombre dado un número.
  - `search` : Busca por nombre (contiene).
  - `export` : Exporta ordenado por **nombre** a `data/contacts_sorted.csv`.
- `salir`  : Guarda y termina.

## Formato CSV
```
numero,nombre
8112345678,Juan Perez
+528122223333,"María ""Luz"", Gómez"
```

## Buenas prácticas implementadas
- Validación básica del número.
- Soporte de comillas y comas en nombres.
- Exportación ordenada por nombre para reportes.

