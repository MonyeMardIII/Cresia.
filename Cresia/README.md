# Cresia – Gestión de clientes (Java Swing)

Aplicación de escritorio para una empresa de préstamos sin sucursal física.

## Estructura (arquitectura por capas / MVC)

```
Cresia/
├── src/
│   ├── app/Main.java                         # Punto de entrada
│   ├── controlador/AppController.java        # Conecta vistas, servicios y datos
│   ├── vista/LoginView.java                  # Ventana de login
│   ├── vista/MainView.java                   # Ventana con las 3 pestañas
│   ├── vista/DatePickerDialog.java           # Calendario para elegir fecha de nacimiento
│   ├── servicios/AuthService.java            # Valida Admin1 / Empresa1
│   ├── servicios/PrestamoService.java        # Promedio y aprobación (> 3.000.000)
│   ├── servicios/ValidacionService.java      # Validaciones del formulario
│   ├── repositorio/ClienteRepository.java    # Los 4 vectores
│   └── util/Estilos.java                     # Colores, fuentes y logo
└── README.md
```

## Credenciales

- Usuario: `Admin1`
- Contraseña: `Empresa1`

## Cómo ejecutarlo en Visual Studio Code

1. Instala el **JDK 17 o superior** (por ejemplo, Temurin 17 o 21).
2. En VS Code instala la extensión **Extension Pack for Java** (Microsoft).
3. Abre la carpeta `Cresia` con *Archivo → Abrir carpeta*.
4. Abre `src/app/Main.java` y pulsa **Run** (arriba del método `main`) o la tecla F5.

VS Code reconoce la carpeta `src` automáticamente como carpeta de código fuente.

### Desde la terminal (opcional)

```
javac -encoding UTF-8 -d out $(find src -name "*.java")   # Linux / Mac
java -cp out app.Main
```

En Windows (PowerShell):

```
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out app.Main
```

## Notas

- El video corporativo se configura en `AppController.URL_VIDEO`.
- Para solicitar un préstamo, primero registra y selecciona un cliente en la tabla. Solo clientes con promedio salarial superior a $3.000.000 pueden continuar y deben solicitar más de $1.000.000 COP.
- Los datos viven en memoria (4 vectores de 100 posiciones); al cerrar la app se pierden.
- Tipografías: títulos en serif (Georgia, Palatino o Cambria) y texto en sans (Segoe UI, Helvetica Neue o Calibri); Java usa la primera instalada en el sistema.
