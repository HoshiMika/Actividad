import java.util.*;

// Clase que representa un vértice (oficina/sala) en el grafo
class Vertice {
    private String nombre;
    private int piso;
    private String tipo; // "oficina", "laboratorio", "sala_reunion", "salida"
    
    public Vertice(String nombre, int piso, String tipo) {
        this.nombre = nombre;
        this.piso = piso;
        this.tipo = tipo;
    }
    
    // Getters
    public String getNombre() { return nombre; }
    public int getPiso() { return piso; }
    public String getTipo() { return tipo; }
    
    @Override
    public String toString() {
        return nombre + " (Piso " + piso + " - " + tipo + ")";
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Vertice vertice = (Vertice) obj;
        return Objects.equals(nombre, vertice.nombre);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(nombre);
    }
}

// Clase que representa el grafo del edificio universitario
class GrafoEdificio {
    private Map<Vertice, List<Vertice>> listaAdyacencia;
    
    public GrafoEdificio() {
        this.listaAdyacencia = new HashMap<>();
    }
    
    // Método para añadir un vértice
    public void agregarVertice(Vertice v) {
        listaAdyacencia.putIfAbsent(v, new ArrayList<>());
    }
    
    // Método para añadir una arista (conexión bidireccional)
    public void agregarArista(Vertice v1, Vertice v2) {
        listaAdyacencia.get(v1).add(v2);
        listaAdyacencia.get(v2).add(v1);
    }
    
    // Método para obtener vértices adyacentes
    public List<Vertice> getVecinos(Vertice v) {
        return listaAdyacencia.getOrDefault(v, new ArrayList<>());
    }
    
    // BFS para encontrar el camino más corto desde un origen hasta la salida
    public List<Vertice> bfsCaminoMasCorto(Vertice origen, Vertice destino) {
        Map<Vertice, Vertice> padres = new HashMap<>();
        Queue<Vertice> cola = new LinkedList<>();
        Set<Vertice> visitados = new HashSet<>();
        
        cola.offer(origen);
        visitados.add(origen);
        padres.put(origen, null);
        
        while (!cola.isEmpty()) {
            Vertice actual = cola.poll();
            
            if (actual.equals(destino)) {
                return reconstruirCamino(padres, destino);
            }
            
            for (Vertice vecino : getVecinos(actual)) {
                if (!visitados.contains(vecino)) {
                    visitados.add(vecino);
                    padres.put(vecino, actual);
                    cola.offer(vecino);
                }
            }
        }
        
        return new ArrayList<>(); // No se encontró camino
    }
    
    // DFS para explorar todas las oficinas posibles sin repetir
    public List<Vertice> dfsRecorridoCompleto(Vertice inicio) {
        List<Vertice> recorrido = new ArrayList<>();
        Set<Vertice> visitados = new HashSet<>();
        dfsRecursivo(inicio, visitados, recorrido);
        return recorrido;
    }
    
    private void dfsRecursivo(Vertice actual, Set<Vertice> visitados, List<Vertice> recorrido) {
        visitados.add(actual);
        recorrido.add(actual);
        
        for (Vertice vecino : getVecinos(actual)) {
            if (!visitados.contains(vecino)) {
                dfsRecursivo(vecino, visitados, recorrido);
            }
        }
    }
    
    // Método auxiliar para reconstruir el camino desde BFS
    private List<Vertice> reconstruirCamino(Map<Vertice, Vertice> padres, Vertice destino) {
        List<Vertice> camino = new ArrayList<>();
        Vertice actual = destino;
        
        while (actual != null) {
            camino.add(actual);
            actual = padres.get(actual);
        }
        
        Collections.reverse(camino);
        return camino;
    }
    
    // Método para encontrar todas las salidas del edificio
    public List<Vertice> encontrarSalidas() {
        List<Vertice> salidas = new ArrayList<>();
        for (Vertice v : listaAdyacencia.keySet()) {
            if ("salida".equals(v.getTipo())) {
                salidas.add(v);
            }
        }
        return salidas;
    }
    
    // Método para mostrar el grafo
    public void mostrarGrafo() {
        System.out.println("=== ESTRUCTURA DEL EDIFICIO ===");
        for (Map.Entry<Vertice, List<Vertice>> entry : listaAdyacencia.entrySet()) {
            System.out.print(entry.getKey().getNombre() + " -> ");
            for (Vertice vecino : entry.getValue()) {
                System.out.print(vecino.getNombre() + " ");
            }
            System.out.println();
        }
    }
}

// Clase principal con el menú de interacción
public class RedUniversitaria {
    public static void main(String[] args) {
        GrafoEdificio edificio = crearEdificioEjemplo();
        Scanner scanner = new Scanner(System.in);
        
        while (true) {
            System.out.println("\n=== SISTEMA DE RUTAS UNIVERSITARIAS ===");
            System.out.println("1. Mostrar estructura del edificio");
            System.out.println("2. Encontrar camino más corto a salida (BFS)");
            System.out.println("3. Explorar todas las oficinas (DFS)");
            System.out.println("4. Simulación de evacuación completa");
            System.out.println("5. Ruta de limpieza/entrega");
            System.out.println("6. Salir");
            System.out.print("Seleccione una opción: ");
            
            int opcion = scanner.nextInt();
            scanner.nextLine(); // Limpiar buffer
            
            switch (opcion) {
                case 1:
                    edificio.mostrarGrafo();
                    break;
                    
                case 2:
                    System.out.print("Ingrese el nombre de la oficina de origen: ");
                    String origen = scanner.nextLine();
                    Vertice verticeOrigen = buscarVertice(edificio, origen);
                    Vertice salida = edificio.encontrarSalidas().get(0);
                    
                    if (verticeOrigen != null) {
                        List<Vertice> camino = edificio.bfsCaminoMasCorto(verticeOrigen, salida);
                        System.out.println("Camino más corto a la salida:");
                        for (Vertice v : camino) {
                            System.out.println(" → " + v);
                        }
                    } else {
                        System.out.println("Oficina no encontrada");
                    }
                    break;
                    
                case 3:
                    System.out.print("Ingrese el nombre de la oficina de inicio: ");
                    String inicioDFS = scanner.nextLine();
                    Vertice verticeInicio = buscarVertice(edificio, inicioDFS);
                    
                    if (verticeInicio != null) {
                        List<Vertice> recorrido = edificio.dfsRecorridoCompleto(verticeInicio);
                        System.out.println("Recorrido completo DFS:");
                        for (Vertice v : recorrido) {
                            System.out.println(" → " + v);
                        }
                        System.out.println("Total de espacios visitados: " + recorrido.size());
                    }
                    break;
                    
                case 4:
                    simularEvacuacion(edificio);
                    break;
                    
                case 5:
                    simularRutaLimpieza(edificio);
                    break;
                    
                case 6:
                    System.out.println("¡Hasta luego!");
                    scanner.close();
                    return;
                    
                default:
                    System.out.println("Opción no válida");
            }
        }
    }
    
    // Método para crear el edificio de ejemplo
    private static GrafoEdificio crearEdificioEjemplo() {
        GrafoEdificio edificio = new GrafoEdificio();
        
        // Crear vértices (oficinas, laboratorios, etc.)
        Vertice salidaPrincipal = new Vertice("Salida Principal", 1, "salida");
        Vertice rectoria = new Vertice("Rectoría", 1, "oficina");
        Vertice secretaria = new Vertice("Secretaría", 1, "oficina");
        Vertice labComputo = new Vertice("Lab Computación", 2, "laboratorio");
        Vertice salaProfesores = new Vertice("Sala Profesores", 2, "sala_reunion");
        Vertice oficina1 = new Vertice("Oficina 201", 2, "oficina");
        Vertice oficina2 = new Vertice("Oficina 202", 2, "oficina");
        Vertice biblioteca = new Vertice("Biblioteca", 3, "oficina");
        Vertice labFisica = new Vertice("Lab Física", 3, "laboratorio");
        
        // Agregar vértices al grafo
        edificio.agregarVertice(salidaPrincipal);
        edificio.agregarVertice(rectoria);
        edificio.agregarVertice(secretaria);
        edificio.agregarVertice(labComputo);
        edificio.agregarVertice(salaProfesores);
        edificio.agregarVertice(oficina1);
        edificio.agregarVertice(oficina2);
        edificio.agregarVertice(biblioteca);
        edificio.agregarVertice(labFisica);
        
        // Crear conexiones (pasillos, escaleras, etc.)
        edificio.agregarArista(salidaPrincipal, rectoria);
        edificio.agregarArista(rectoria, secretaria);
        edificio.agregarArista(secretaria, labComputo); // Escalera
        edificio.agregarArista(labComputo, salaProfesores);
        edificio.agregarArista(salaProfesores, oficina1);
        edificio.agregarArista(oficina1, oficina2);
        edificio.agregarArista(labComputo, biblioteca); // Escalera
        edificio.agregarArista(biblioteca, labFisica);
        
        return edificio;
    }
    
    // Método auxiliar para buscar vértice por nombre
    private static Vertice buscarVertice(GrafoEdificio edificio, String nombre) {
        for (Vertice v : edificio.encontrarSalidas()) {
            if (v.getNombre().equalsIgnoreCase(nombre)) return v;
        }
        return null;
    }
    
    // Simulación de evacuación desde múltiples puntos
    private static void simularEvacuacion(GrafoEdificio edificio) {
        System.out.println("=== SIMULACIÓN DE EVACUACIÓN ===");
        Vertice salida = edificio.encontrarSalidas().get(0);
        
        // Simular desde varios puntos estratégicos
        String[] puntosEstrategicos = {"Rectoría", "Lab Computación", "Biblioteca", "Oficina 201"};
        
        for (String punto : puntosEstrategicos) {
            Vertice origen = buscarVertice(edificio, punto);
            if (origen != null) {
                List<Vertice> camino = edificio.bfsCaminoMasCorto(origen, salida);
                System.out.println("\nDesde " + punto + ":");
                System.out.println("Pasos: " + (camino.size() - 1));
                System.out.println("Ruta: " + camino);
            }
        }
    }
    
    // Simulación de ruta para limpieza/entrega
    private static void simularRutaLimpieza(GrafoEdificio edificio) {
        System.out.println("=== RUTA DE LIMPIEZA/ENTREGA ===");
        Vertice inicio = buscarVertice(edificio, "Secretaría");
        
        if (inicio != null) {
            List<Vertice> rutaLimpieza = edificio.dfsRecorridoCompleto(inicio);
            System.out.println("Ruta optimizada para visitar todos los espacios:");
            
            for (int i = 0; i < rutaLimpieza.size(); i++) {
                System.out.println((i + 1) + ". " + rutaLimpieza.get(i));
            }
            
            System.out.println("\nEstadísticas:");
            System.out.println("Total de espacios: " + rutaLimpieza.size());
            System.out.println("Espacios por piso:");
            Map<Integer, Integer> porPiso = new HashMap<>();
            for (Vertice v : rutaLimpieza) {
                porPiso.put(v.getPiso(), porPiso.getOrDefault(v.getPiso(), 0) + 1);
            }
            for (Map.Entry<Integer, Integer> entry : porPiso.entrySet()) {
                System.out.println("Piso " + entry.getKey() + ": " + entry.getValue() + " espacios");
            }
        }
    }
}