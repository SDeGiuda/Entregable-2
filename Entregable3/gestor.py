from typing import Dict, List, Optional

from lark import Lark

from models import Equipo, Partido, Gol, Tarjeta, Cambio
from parser import GRAMMAR, PartidoTransformer
from dsl_interno import EquipoBuilder






class GestorFutbol:
    def __init__(self):
        self.equipos: Dict[str, Equipo] = {}
        self.partidos: List[Partido] = []
        self.parser = (Lark(GRAMMAR, parser='lalr'))
        self.proximo_id = 1

    def agregar_equipo(self, equipo: Equipo):
        if equipo.codigo in self.equipos:
            raise ValueError(f"El equipo con código {equipo.codigo} ya existe")
        self.equipos[equipo.codigo] = equipo

    def obtener_equipo(self, codigo: str) -> Optional[Equipo]:
        return self.equipos.get(codigo.upper())

    def builder(self) -> EquipoBuilder:
        return EquipoBuilder(self)

    def parsear_comandos(self, texto: str):
        try:
            tree = self.parser.parse(texto)
            transformer = PartidoTransformer(self)
            transformer.transform(tree)

            # Finalizar partido pendiente si existe
            if transformer.partido_actual and transformer._partido_completo():
                self.agregar_partido_desde_dict(transformer.partido_actual)

        except Exception as e:
            raise ValueError(f"Error al parsear comandos: {e}")

    def agregar_partido_desde_dict(self, data: dict):
        self._validar_partido(data)

        partido = Partido(
            id=self.proximo_id,
            fecha=data['fecha'],
            local=data['local'],
            visitante=data['visitante'],
            formacion_local=data.get('formacion_local', ''),
            formacion_visitante=data.get('formacion_visitante', ''),
            titulares_local=data.get('titulares_local', []),
            titulares_visitante=data.get('titulares_visitante', []),
            banco_local=data.get('banco_local', []),
            banco_visitante=data.get('banco_visitante', [])
        )

        for gol_data in data.get('goles', []):
            partido.goles.append(Gol(**gol_data))

        for tarjeta_data in data.get('tarjetas', []):
            partido.tarjetas.append(Tarjeta(**tarjeta_data))

        for cambio_data in data.get('cambios', []):
            partido.cambios.append(Cambio(**cambio_data))

        self.partidos.append(partido)
        self.proximo_id += 1

    def tabla_posiciones(self) -> List[tuple]:
        puntos = {}
        partidos_jugados = {}
        goles_favor = {}
        goles_contra = {}

        for equipo_codigo in self.equipos.keys():
            puntos[equipo_codigo] = 0
            partidos_jugados[equipo_codigo] = 0
            goles_favor[equipo_codigo] = 0
            goles_contra[equipo_codigo] = 0

        for partido in self.partidos:
            partidos_jugados[partido.local] += 1
            partidos_jugados[partido.visitante] += 1

            gl = partido.goles_local()
            gv = partido.goles_visitante()

            goles_favor[partido.local] += gl
            goles_contra[partido.local] += gv
            goles_favor[partido.visitante] += gv
            goles_contra[partido.visitante] += gl

            ganador = partido.ganador()
            if ganador:
                puntos[ganador] += 3
            else:
                puntos[partido.local] += 1
                puntos[partido.visitante] += 1

        tabla = []
        for codigo, equipo in self.equipos.items():
            diferencia = goles_favor[codigo] - goles_contra[codigo]
            tabla.append((
                equipo.nombre,
                codigo,
                partidos_jugados[codigo],
                puntos[codigo],
                goles_favor[codigo],
                goles_contra[codigo],
                diferencia
            ))

        tabla.sort(key=lambda x: (-x[3], -x[6], -x[4]))
        return tabla

    def tabla_goleadores(self) -> List[tuple]:
        goleadores = {}

        for partido in self.partidos:
            for gol in partido.goles:
                equipo = self.obtener_equipo(gol.equipo)
                if equipo:
                    jugador = equipo.obtener_jugador(gol.autor)
                    if jugador:
                        key = (jugador.nombre, equipo.nombre)
                        goleadores[key] = goleadores.get(key, 0) + 1

        tabla = [(nombre, equipo, goles) for (nombre, equipo), goles in goleadores.items()]
        tabla.sort(key=lambda x: -x[2])
        return tabla

    def _validar_partido(self, data: dict):
        errores = []
        print("checking")
        # 1. Validar que los equipos existen
        local, visitante = self._validar_equipos(data, errores)

        equipo_local = self.obtener_equipo(local)
        equipo_visitante = self.obtener_equipo(visitante)

        # 2. Validar formaciones
        self._validar_formaciones(data, errores)

        # 3. Validar 11 titulares
        titulares_local = data.get('titulares_local', [])
        titulares_visitante = data.get('titulares_visitante', [])

        self.validar_titulares(equipo_local, equipo_visitante, errores, titulares_local, titulares_visitante)

        #4 validar bancos
        banco_local = data.get('banco_local', [])
        banco_visitante = data.get('banco_visitante', [])

        self.validar_jugadores_existen(banco_local, equipo_local, errores)
        self.validar_jugadores_existen(banco_visitante, equipo_visitante, errores)

        # 5. Validar que no hay duplicados entre titulares y banco
        self._validar_duplicados(banco_local, equipo_local, errores, titulares_local)
        self._validar_duplicados(banco_visitante, equipo_visitante, errores, titulares_visitante)

        # 6. Validar goles
        self._validar_goles(data, errores, local, visitante)

        # 7. Validar tarjetas
        self._validar_tarjetas(data, errores, local, visitante)

        # 8. Validar cambios
        self._validar_cambios(data, errores, local, visitante)

        if errores:
            raise ValueError("Errores de validación:\n" + "\n".join(f"  - {e}" for e in errores))

    def _validar_duplicados(self, banco_local, equipo_local, errores, titulares_local):
        duplicados_local = set(titulares_local) & set(banco_local)
        if duplicados_local:
            errores.append(f"Jugadores duplicados en {equipo_local.nombre}: {duplicados_local}")

    def _validar_cambios(self, data, errores, local, visitante):
        for cambio_data in data.get('cambios', []):
            equipo_cambio = cambio_data['equipo']

            if equipo_cambio not in [local, visitante]:
                errores.append(f"Cambio del equipo '{equipo_cambio}' que no está jugando (min {cambio_data['minuto']})")
                continue

            equipo = self.obtener_equipo(equipo_cambio)
            sale = cambio_data['sale']
            entra = cambio_data['entra']

            if not equipo.obtener_jugador(sale):
                errores.append(
                    f"Cambio: jugador #{sale} que sale no existe en {equipo.nombre} (min {cambio_data['minuto']})")

            if not equipo.obtener_jugador(entra):
                errores.append(
                    f"Cambio: jugador #{entra} que entra no existe en {equipo.nombre} (min {cambio_data['minuto']})")

    def _validar_tarjetas(self, data, errores, local, visitante):
        for tarjeta_data in data.get('tarjetas', []):
            equipo_tarjeta = tarjeta_data['equipo']

            if equipo_tarjeta not in [local, visitante]:
                errores.append(
                    f"Tarjeta del equipo '{equipo_tarjeta}' que no está jugando (min {tarjeta_data['minuto']})")
                continue

            equipo = self.obtener_equipo(equipo_tarjeta)
            jugador = tarjeta_data['jugador']

            if not equipo.obtener_jugador(jugador):
                errores.append(
                    f"Tarjeta a jugador #{jugador} que no existe en {equipo.nombre} (min {tarjeta_data['minuto']})")

    def _validar_goles(self, data, errores, local, visitante):
        for gol_data in data.get('goles', []):
            equipo_gol = gol_data['equipo']

            if equipo_gol not in [local, visitante]:
                errores.append(f"Gol del equipo '{equipo_gol}' que no está jugando (min {gol_data['minuto']})")
                continue

            equipo = self.obtener_equipo(equipo_gol)
            autor = gol_data['autor']

            if not equipo.obtener_jugador(autor):
                errores.append(f"Gol de jugador #{autor} que no existe en {equipo.nombre} (min {gol_data['minuto']})")

            if gol_data.get('asistente'):
                asistente = gol_data['asistente']
                if not equipo.obtener_jugador(asistente):
                    errores.append(
                        f"Asistencia de jugador #{asistente} que no existe en {equipo.nombre} (min {gol_data['minuto']})")

    def validar_jugadores_existen(self, jugadores, equipo, errores):
        for num in jugadores:
            if not equipo.obtener_jugador(num):
                errores.append(f"Jugador #{num} no existe en {equipo.nombre}")

    def validar_titulares(self, equipo_local, equipo_visitante, errores, titulares_local, titulares_visitante):
        if len(titulares_local) != 11:
            errores.append(f"El equipo local debe tener 11 titulares (tiene {len(titulares_local)})")
        if len(titulares_visitante) != 11:
            errores.append(f"El equipo visitante debe tener 11 titulares (tiene {len(titulares_visitante)})")

        self.validar_jugadores_existen(titulares_local, equipo_local, errores)
        self.validar_jugadores_existen(titulares_visitante, equipo_visitante, errores)

    def _validar_formaciones(self, data, errores):
        if data.get('formacion_local'):
            if not self._validar_formacion(data['formacion_local']):
                errores.append(f"La formación local '{data['formacion_local']}' no suma 10 jugadores")
        if data.get('formacion_visitante'):
            if not self._validar_formacion(data['formacion_visitante']):
                errores.append(f"La formación visitante '{data['formacion_visitante']}' no suma 10 jugadores")

    def _validar_equipos(self, data, errores):
        local = data.get('local')
        visitante = data.get('visitante')
        if not self.obtener_equipo(local):
            errores.append(f"El equipo local '{local}' no existe")
        if not self.obtener_equipo(visitante):
            errores.append(f"El equipo visitante '{visitante}' no existe")
        if errores:
            raise ValueError("\n".join(errores))
        return local, visitante

    def _validar_formacion(self, formacion: str) -> bool:
        try:
            numeros = [int(n) for n in formacion.split('-')]
            return sum(numeros) == 10
        except:
            return False
