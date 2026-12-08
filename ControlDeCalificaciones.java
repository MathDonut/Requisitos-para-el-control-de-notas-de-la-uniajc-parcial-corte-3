package control.de.calificaciones;
import java.util.Scanner;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.FileReader;
import java.io.IOException;
import java.io.File;
import java.util.Locale;

public class ControlDeCalificaciones {
    // Creo un limite de estudiantes en el codigo
    static final int MAX_ESTUDIANTES = 100;
    // Creo una ruta del archivo donde los datos registrados se van guardando entre ejecuciones
    static final String RUTA_ARCHIVO = "C:\\Users\\Janus\\OneDrive\\Desktop\\estudiantes_uniajc1.txt";

    public static void main(String[] args) {

        // Creo el teclado para registrar a los estudiantes, Notas y promedio
        Scanner teclado = new Scanner(System.in);

        // Creo arreglos que se van a guardar en cada vector un maximo de 100 veces
        String[] codigos = new String[MAX_ESTUDIANTES];
        String[] docidentidad = new String[MAX_ESTUDIANTES];
        String[] nombre = new String[MAX_ESTUDIANTES];
        String[] apellidos = new String[MAX_ESTUDIANTES];
        int[] semestre = new int[MAX_ESTUDIANTES];
        double[] notacorte1 = new double[MAX_ESTUDIANTES];
        double[] notacorte2 = new double[MAX_ESTUDIANTES];
        double[] notacorte3 = new double[MAX_ESTUDIANTES];
        double[] promedio = new double[MAX_ESTUDIANTES];

        // Al iniciar hago que los datos de cada estudiante se vuelvan a cargar
        int totalestudiantes = cargarEstudiantes(
                docidentidad, nombre, apellidos, semestre, notacorte1, notacorte2, notacorte3,
                promedio);

        boolean salir = false;
        // Creo mi menu con un ciclo repetitivo while
        while (!salir) {
            System.out.println("\n=== SISTEMA DE CONTROL DE CALIFICACIONES - UNIAJC ===");
            System.out.println("Estudiantes cargados actualmente: " + totalestudiantes);
            System.out.println("1. Registrar estudiantes y notas");
            System.out.println("2. Mostrar listado de estudiantes registrados");
            System.out.println("3. Consultar notas por Ti o Cedula");
            System.out.println("4. Mostrar reportes academicos");
            System.out.println("5. Guardar y salir");
            System.out.println("Seleccione una opcion (1-5)");

            // Creo la variable donde se van a guardar las opciones seleccionadas del usuario
            int opcion = teclado.nextInt();
            teclado.nextLine();

            switch (opcion) {
                case 1:
                    if (totalestudiantes >= MAX_ESTUDIANTES) {
                        System.out.println("Capacidad maxima de estudiantes alcanzada(" + MAX_ESTUDIANTES + "Estudiantes). ");
                        break;
                    }
                    System.out.println("===REGISTRO DE ESTUDIANTES=== " + (totalestudiantes + 1));

                    String idIngresada;
                    do {
                        System.out.println("Ingrese la tarjeta de identidad o cedula: ");
                        idIngresada = teclado.nextLine().trim();

                        if (idIngresada.isEmpty()) {
                            System.out.println("Error: el documento no puede estar vacio.");
                        } else if (existeDocumento(idIngresada, docidentidad, totalestudiantes)) {
                            System.out.println("Error: ya existe un estudiante registrado con esa TI o Cedula.");
                            idIngresada = ""; // Fuerza a repetir el ciclo
                        }
                    } while (idIngresada.isEmpty());

                    docidentidad[totalestudiantes] = idIngresada;
                    codigos[totalestudiantes] = String.format(Locale.US, "EST-%03d", totalestudiantes + 1);

                    System.out.println("Ingrese el nombre: ");
                    nombre[totalestudiantes] = teclado.nextLine();

                    System.out.println("Ingrese los apellidos: ");
                    apellidos[totalestudiantes] = teclado.nextLine();

                    System.out.println("Ingrese la ubicacion semestral del estudiante: ");
                    semestre[totalestudiantes] = teclado.nextInt();
                    teclado.nextLine();

                    notacorte1[totalestudiantes] = validarnota(teclado, "Ingrese la nota del corte 1 (0.0 - 5.0): ");
                    notacorte2[totalestudiantes] = validarnota(teclado, "Ingrese la nota del corte 2 (0.0 - 5.0): ");
                    notacorte3[totalestudiantes] = validarnota(teclado, "Ingrese la nota del corte 3 (0.0 - 5.0): ");

                    promedio[totalestudiantes] = calcularpromedio(
                            notacorte1[totalestudiantes], notacorte2[totalestudiantes], notacorte3[totalestudiantes]
                    );

                    String estado = determinarEstado(promedio[totalestudiantes]);
                    System.out.println("Registro guardado (" + codigos[totalestudiantes] + "). Promedio: "
                            + promedio[totalestudiantes] + " -> " + estado);

                    totalestudiantes++;

                    guardarEstudiantes(
                            docidentidad, nombre, apellidos, semestre, notacorte1, notacorte2, notacorte3,
                            promedio, totalestudiantes);
                    break;
                case 2:
                    mostrarListado(
                            docidentidad, nombre, apellidos, semestre, notacorte1, notacorte2, notacorte3,
                            promedio, totalestudiantes);
                    break;

                case 3:
                    System.out.print("\n Ingrese la TI o Cedula a consultar: ");
                    String idBuscada = teclado.nextLine();
                    consultarporid(
                            idBuscada, docidentidad, nombre, apellidos, semestre, notacorte1, notacorte2, notacorte3,
                            promedio, totalestudiantes);
                    break;

                case 4:
                    mostrarReportes(docidentidad, nombre, apellidos, promedio, totalestudiantes);
                    break;

                case 5:
                    guardarEstudiantes(
                            docidentidad, nombre, apellidos, semestre, notacorte1, notacorte2, notacorte3, promedio,
                            totalestudiantes);
                    salir = true;
                    System.out.println("Datos guardados en:" + (RUTA_ARCHIVO));
                    System.out.println("Proceso finalizado");
                    break;
                default:
                    System.out.println("Opcion invalida, seleccione un numero del 1 al 5");
            }
        }
        teclado.close();
    }

    // Lee el archivo si existe y devuelve cuantos cargo
    public static int cargarEstudiantes(
            String[] docidentidad, String[] nombre, String[] apellidos, int[] semestre,
            double[] notacorte1, double[] notacorte2, double[] notacorte3, double[] promedio) {
        File archivo = new File(RUTA_ARCHIVO);
        if (!archivo.exists()) {
            System.out.println("No existe el archivo previo. Se iniciara con 0 estudiantes");
            return 0;
        }
        int cargados = 0;

        // Hago que el sistema lea el archivo txt para volver a cargar los datos usando BufferedReader y FileReader
        try (BufferedReader br = new BufferedReader(new FileReader(archivo))) {
            String linea;

            while ((linea = br.readLine()) != null && cargados < MAX_ESTUDIANTES) {
                if (linea.trim().isEmpty()) {
                    continue; // Esto hace que al leer el archivo ignore las lineas vacias
                }

                // Agrego el formato que debe leer el sistema linea por linea
                String[] datos = linea.split(";");
                if (datos.length == 8) {
                    docidentidad[cargados] = datos[0];
                    nombre[cargados] = datos[1];
                    apellidos[cargados] = datos[2];
                    semestre[cargados] = Integer.parseInt(datos[3]);
                    notacorte1[cargados] = Double.parseDouble(datos[4]);
                    notacorte2[cargados] = Double.parseDouble(datos[5]);
                    notacorte3[cargados] = Double.parseDouble(datos[6]);
                    promedio[cargados] = Double.parseDouble(datos[7]);
                    cargados++;
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Error al cargar datos del archivo: " + e.getMessage());
        }

        return cargados;
    }

    // Escribo a los estudiantes actuales al archivo txt
    public static void guardarEstudiantes(
            String[] docidentidad, String[] nombre, String[] apellidos, int[] semestre,
            double[] notacorte1, double[] notacorte2, double[] notacorte3, double[] promedio, int total) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(RUTA_ARCHIVO))) {
            for (int i = 0; i < total; i++) {
                String linea = String.format(Locale.US, "%s;%s;%s;%d;%.2f;%.2f;%.2f;%.2f",
                        docidentidad[i],
                        nombre[i],
                        apellidos[i],
                        semestre[i],
                        notacorte1[i],
                        notacorte2[i],
                        notacorte3[i],
                        promedio[i]
                );
                bw.write(linea);
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error al guardar el archivo TXT: " + e.getMessage());
        }
    }

    // Hago la validacion de que la nota ingresada este entre 0.0 y 5.0
    public static double validarnota(Scanner teclado, String mensaje) {
        double nota;
        do {
            System.out.print(mensaje);
            nota = teclado.nextDouble();
            teclado.nextLine();

            if (nota < 0.0 || nota > 5.0) {
                System.out.println("Error: la nota debe estar entre 0.0 y 5.0");
            }
        } while (nota < 0.0 || nota > 5.0);

        return nota;
    }

    // Calculo la nota final (promedio)
    public static double calcularpromedio(double n1, double n2, double n3) {
        return (n1 * 0.30) + (n2 * 0.30) + (n3 * 0.40);
    }

    // Determino si el estudiante esta aprobado o reprobado segun su nota
    public static String determinarEstado(double promedio) {
        if (promedio >= 3.0) {
            return "APROBADO";
        } else {
            return "REPROBADO";
        }
    }

    // Verifica si la TI o cedula ya existe en los registros actuales
    public static boolean existeDocumento(String idBuscada, String[] docidentidad, int total) {
        for (int i = 0; i < total; i++) {
            if (docidentidad[i].equalsIgnoreCase(idBuscada.trim())) {
                return true;
            }
        }
        return false;
    }

    // Mostrar la lista completa de estudiantes en la consola
    public static void mostrarListado(
            String[] docidentidad, String[] nombre, String[] apellidos,
            int[] semestre, double[] notacorte1, double[] notacorte2, double[] notacorte3,
            double[] promedio, int total) {

        if (total == 0) {
            System.out.println("\nNo hay estudiantes registrados");
            return;
        }
        System.out.println("\n ---LISTA DE ESTUDIANTES REGISTRADOS---");
        for (int i = 0; i < total; i++) {
            System.out.printf("[%d] TI/CC: %s | %s %s | Sem: %d | C1: %.2f | C2: %.2f | C3: %.2f | Prom: %.2f (%s)%n",
                    (i + 1),
                    docidentidad[i],
                    nombre[i],
                    apellidos[i],
                    semestre[i],
                    notacorte1[i],
                    notacorte2[i],
                    notacorte3[i],
                    promedio[i],
                    determinarEstado(promedio[i])
            );
        }
    }

    // Busqueda del estudiante por TI o cedula
    public static void consultarporid(
            String idbuscada, String[] docidentidad, String[] nombre, String[] apellidos,
            int[] semestre, double[] notacorte1, double[] notacorte2, double[] notacorte3,
            double[] promedio, int total) {

        for (int i = 0; i < total; i++) {
            if (docidentidad[i].equalsIgnoreCase(idbuscada)) {
                System.out.println("---Estudiante encotrando---");
                System.out.println("TI/CC:   " + docidentidad[i]);
                System.out.println("Nombre:  " + nombre[i] + " " + apellidos[i]);
                System.out.println("Ubicacion Semestral:  " + semestre[i]);
                System.out.printf("Corte 1:   %.2f%n", notacorte1[i]);
                System.out.printf("Corte 2:   %.2f%n", notacorte2[i]);
                System.out.printf("Corte 3:   %.2f%n", notacorte3[i]);
                System.out.printf("Promedio:  %.2f (%s)%n", promedio[i], determinarEstado(promedio[i]));
                return;
            }
        }
        System.out.println("No se encontro ningun estudiante con esta TI/CC: " + idbuscada);
    }

    // Calcular y mostrar los reportes
    public static void mostrarReportes(
            String[] docidentidad, String[] nombre, String[] apellidos,
            double[] promedio, int total) {

        if (total == 0) {
            System.out.println("\n No se encuentran los datos necesarios para generar el reporte");
            return;
        }
        int aprobados = 0;
        int reprobados = 0;
        int notaMayor = 0;
        int notaMenor = 0;

        for (int i = 0; i < total; i++) {
            if (promedio[i] >= 3.0) {
                aprobados++;
            } else {
                reprobados++;
            }
            if (promedio[i] > promedio[notaMayor]) {
                notaMayor = i;
            }
            if (promedio[i] < promedio[notaMenor]) {
                notaMenor = i;
            }
        }
        System.out.println("\n--- REPORTES ACADEMICOS ---");
        System.out.println("Total de estudiantes registrados:  " + total);
        System.out.println("Estudiantes aprobados (>=3.0):  " + aprobados);
        System.out.println("Estudiantes reprobados (< 3.0):  " + reprobados);
        System.out.printf("Mejor promedio: %.2f - %s %s (TI/CC: %s)%n",
                promedio[notaMayor], nombre[notaMayor], apellidos[notaMayor], docidentidad[notaMayor]);
        System.out.printf("Promedio mas bajo: %.2f - %s %s (TI/CC: %s)%n",
                promedio[notaMenor], nombre[notaMenor], apellidos[notaMenor], docidentidad[notaMenor]);
    }
}