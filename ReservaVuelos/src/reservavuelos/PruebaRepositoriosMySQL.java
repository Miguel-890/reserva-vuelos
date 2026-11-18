package reservavuelos;

import java.time.LocalDateTime;
import modelo.TamanoAvion;
import modelo.Vuelo;
import repositorio.RepositorioVueloMySQL;

public class PruebaRepositoriosMySQL {

    public static void main(String[] args) {
        // 1. Primer repositorio: inserta un vuelo real en MySQL
        RepositorioVueloMySQL repo1 = new RepositorioVueloMySQL();
        System.out.println("Vuelos iniciales en BD: " + repo1.listar().size());

        Vuelo v1 = new Vuelo(
                "Lima",
                "Cusco",
                LocalDateTime.now().plusDays(5),
                TamanoAvion.values()[0],
                250.00
        );
        repo1.agregar(v1);
        System.out.println("1) Guardado en MySQL -> " + v1.getCodigoVuelo()
                + " | Asientos generados: " + v1.getAsientos().size());

        // 2. Segundo repositorio: simula cerrar y volver a abrir el programa
        RepositorioVueloMySQL repo2 = new RepositorioVueloMySQL();
        System.out.println("2) Recargados desde MySQL -> " + repo2.listar().size() + " vuelo(s)");
        for (Vuelo v : repo2) {
            System.out.println("   - " + v.getCodigoVuelo() + ": " + v.getOrigen() + " -> " + v.getDestino()
                    + " | Asientos reconstruidos: " + v.getAsientos().size());
        }

        // 3. Prueba de contador static + eliminación en MySQL
        Vuelo v2 = new Vuelo(
                "Lima",
                "Arequipa",
                LocalDateTime.now().plusDays(7),
                TamanoAvion.values()[0],
                180.00
        );
        repo2.agregar(v2);
        System.out.println("3) Siguiente código correlativo generado -> " + v2.getCodigoVuelo());

        boolean eliminado = repo2.eliminar(v2);
        System.out.println("4) Eliminado " + v2.getCodigoVuelo() + " de MySQL: " + eliminado);
    }
}
