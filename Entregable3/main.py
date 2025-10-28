from ejemplo import cargar_datos_ejemplo
from gestor import GestorFutbol


def main():
    gestor = GestorFutbol()
    cargar_datos_ejemplo(gestor)

    while True:
        mostrar_menu()
        opcion = input("\nSeleccione una opción: ").strip()
        if opcion == "0":
            print("\n¡Hasta luego!")
            break
        elif opcion == "1":
            carga_por_consola(gestor)
        elif opcion == "2":
            carga_de_archivo(gestor)
        elif opcion == "3":
            tabla_de_pocisiones(gestor)
        elif opcion == "4":
            tabla_goleadores(gestor)
        elif opcion == "5":
            resultados_de_partidos(gestor)
        elif opcion == "6":
            equipos_registrados(gestor)
        else:
            print("\n✗ Opción no válida")


def equipos_registrados(gestor):
    print("\n--- EQUIPOS REGISTRADOS ---")
    if gestor.equipos:
        for codigo, equipo in gestor.equipos.items():
            print(f"\n{equipo.nombre} ({codigo})")
            print(f"Jugadores: {len(equipo.jugadores)}")
            for jugador in sorted(equipo.jugadores, key=lambda j: j.numero):
                print(f"  {jugador}")
    else:
        print("No hay equipos registrados")


def resultados_de_partidos(gestor):
    print("\n--- RESULTADOS DE PARTIDOS ---")
    if gestor.partidos:
        for partido in gestor.partidos:
            print(f"\nPartido #{partido.id}")
            print(f"Fecha: {partido.fecha}")
            print(f"{partido.local} {partido.goles_local()} - {partido.goles_visitante()} {partido.visitante}")
            if partido.formacion_local:
                print(f"Formaciones: {partido.formacion_local} vs {partido.formacion_visitante}")

            if partido.goles:
                print("\nGoles:")
                for gol in partido.goles:
                    equipo = gestor.obtener_equipo(gol.equipo)
                    autor = equipo.obtener_jugador(gol.autor) if equipo else None
                    if autor:
                        asist = ""
                        if gol.asistente:
                            asistente = equipo.obtener_jugador(gol.asistente)
                            if asistente:
                                asist = f" (Asist: {asistente.nombre})"
                        print(f"  {gol.minuto}' - {autor.nombre} ({gol.equipo}){asist}")

            if partido.tarjetas:
                print("\nTarjetas:")
                for tarjeta in partido.tarjetas:
                    equipo = gestor.obtener_equipo(tarjeta.equipo)
                    jugador = equipo.obtener_jugador(tarjeta.jugador) if equipo else None
                    if jugador:
                        print(f"  {tarjeta.minuto}' - {jugador.nombre} ({tarjeta.color.upper()})")

            if partido.cambios:
                print("\nCambios:")
                for cambio in partido.cambios:
                    equipo = gestor.obtener_equipo(cambio.equipo)
                    if equipo:
                        sale = equipo.obtener_jugador(cambio.sale)
                        entra = equipo.obtener_jugador(cambio.entra)
                        if sale and entra:
                            print(f"  {cambio.minuto}' - Sale {sale.nombre}, entra {entra.nombre}")
            print("-" * 60)
    else:
        print("No hay partidos registrados")


def tabla_goleadores(gestor):
    print("\n--- TABLA DE GOLEADORES ---")
    tabla = gestor.tabla_goleadores()
    if tabla:
        print(f"\n{'Pos':<4} {'Jugador':<25} {'Equipo':<20} {'Goles':<6}")
        print("-" * 60)
        for i, (nombre, equipo, goles) in enumerate(tabla, 1):
            print(f"{i:<4} {nombre:<25} {equipo:<20} {goles:<6}")
    else:
        print("No hay goles registrados")


def tabla_de_pocisiones(gestor):
    print("\n--- TABLA DE POSICIONES ---")
    tabla = gestor.tabla_posiciones()
    if tabla:
        print(f"\n{'Pos':<4} {'Equipo':<20} {'PJ':<4} {'Pts':<4} {'GF':<4} {'GC':<4} {'Dif':<4}")
        print("-" * 60)
        for i, (nombre, codigo, pj, pts, gf, gc, dif) in enumerate(tabla, 1):
            print(f"{i:<4} {nombre:<20} {pj:<4} {pts:<4} {gf:<4} {gc:<4} {dif:+4}")
    else:
        print("No hay partidos registrados")


def carga_de_archivo(gestor):
    print("\n--- CARGA DESDE ARCHIVO ---")
    archivo = input("Ingrese la ruta del archivo: ").strip()
    try:
        with open(archivo, 'r', encoding='utf-8') as f:
            contenido = f.read()
        gestor.parsear_comandos(contenido)
        print("\n✓ Partidos cargados exitosamente desde archivo")
    except FileNotFoundError:
        print(f"\n✗ Archivo '{archivo}' no encontrado")
    except Exception as e:
        print(f"\n✗ Error: {e}")


def carga_por_consola(gestor):
    print("\n--- CARGA DE PARTIDO CON COMANDOS ---")
    print("Ingrese los comandos (termine con una línea vacía):")
    print("Ejemplo:")
    print_ejemplos()
    lineas = []
    while True:
        linea = input()
        if not linea:
            break
        lineas.append(linea)
    if lineas:
        try:
            texto = "\n".join(lineas)
            gestor.parsear_comandos(texto)
            print("\n✓ Partido cargado exitosamente")
        except Exception as e:
            print(f"\n✗ Error: {e}")


def print_ejemplos():
    print("FECHA: 28/10/2024")
    print("LOCAL: RMA")
    print("VISITANTE: BAR")
    print("FORMACION_LOCAL: 4-3-3")
    print("FORMACION_VISITANTE: 4-3-3")
    print("TITULARES RMA: 1,2,3,4,5,7,8,9,10,11,15")
    print("BANCO RMA: 6,12,13,14")
    print("TITULARES BAR: 1,2,3,4,5,6,8,9,11,14,16")
    print("BANCO BAR: 7,10,13,15")
    print("GOL RMA, 12, 7")
    print("GOL BAR, 25, 9, 8")
    print("TARJETA RMA, 35, 4, AMARILLA")
    print("CAMBIO BAR, 65, 14, 7\n\n")

def mostrar_menu():
    print("\n" + "=" * 50)
    print("SISTEMA DE GESTIÓN DE PARTIDOS DE FÚTBOL")
    print("=" * 50)
    print("1. Carga de partidos con comandos")
    print("2. Carga de partidos desde archivo")
    print("3. Ver tabla de posiciones")
    print("4. Ver tabla de goleadores")
    print("5. Listar resultados de todos los partidos")
    print("6. Ver equipos registrados")
    print("0. Salir")
    print("=" * 50)


if __name__ == "__main__":
    main()
