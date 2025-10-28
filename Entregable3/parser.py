
from lark import Lark, Transformer, v_args

GRAMMAR = """
    start: comando+

    comando: fecha
           | equipo_local
           | equipo_visitante
           | formacion_local
           | formacion_visitante
           | titulares
           | banco
           | gol
           | tarjeta
           | cambio

    fecha: "FECHA" ":" FECHA_STR
    equipo_local: "LOCAL" ":" CODIGO
    equipo_visitante: "VISITANTE" ":" CODIGO
    formacion_local: "FORMACION_LOCAL" ":" FORMACION
    formacion_visitante: "FORMACION_VISITANTE" ":" FORMACION
    titulares: "TITULARES" CODIGO ":" numeros
    banco: "BANCO" CODIGO ":" numeros
    gol: "GOL" CODIGO "," NUMERO "," NUMERO ["," NUMERO]
    tarjeta: "TARJETA" CODIGO "," NUMERO "," NUMERO "," COLOR
    cambio: "CAMBIO" CODIGO "," NUMERO "," NUMERO "," NUMERO

    numeros: NUMERO ("," NUMERO)*

    FECHA_STR: /\d{2}\/\d{2}\/\d{4}/
    FORMACION: /\d+(-\d+)+/
    CODIGO: /[A-Z]{3}/
    NUMERO: /\d+/
    COLOR: "AMARILLA" | "ROJA"

    %import common.WS
    %ignore WS
    %ignore /\/\/.*/
    %ignore /\/\*[\s\S]*?\*\//
"""


@v_args(inline=True)
class PartidoTransformer(Transformer):
    def __init__(self, gestor):
        self.gestor = gestor
        self.partido_actual = None

    def start(self, *comandos):
        return comandos

    def fecha(self, fecha_str):
        # Finalizar partido anterior antes de crear uno nuevo
        if self.partido_actual and self._partido_completo():
            self.gestor.agregar_partido_desde_dict(self.partido_actual)

        self.partido_actual = {
            'fecha': str(fecha_str),
            'goles': [],
            'tarjetas': [],
            'cambios': []
        }
        return ('fecha', str(fecha_str))

    def equipo_local(self, codigo):
        if self.partido_actual:
            self.partido_actual['local'] = str(codigo)
        return ('local', str(codigo))

    def equipo_visitante(self, codigo):
        if self.partido_actual:
            self.partido_actual['visitante'] = str(codigo)
        return ('visitante', str(codigo))

    def formacion_local(self, formacion):
        if self.partido_actual:
            self.partido_actual['formacion_local'] = str(formacion)
        return ('formacion_local', str(formacion))

    def formacion_visitante(self, formacion):
        if self.partido_actual:
            self.partido_actual['formacion_visitante'] = str(formacion)
        return ('formacion_visitante', str(formacion))

    def titulares(self, codigo, numeros):
        if self.partido_actual:
            key = 'titulares_local' if str(codigo) == self.partido_actual.get('local') else 'titulares_visitante'
            self.partido_actual[key] = numeros
        return ('titulares', str(codigo), numeros)

    def banco(self, codigo, numeros):
        if self.partido_actual:
            key = 'banco_local' if str(codigo) == self.partido_actual.get('local') else 'banco_visitante'
            self.partido_actual[key] = numeros
        return ('banco', str(codigo), numeros)

    def numeros(self, *nums):
        return [int(str(n)) for n in nums]

    def gol(self, codigo, minuto, autor, asistente=None):
        gol_data = {
            'equipo': str(codigo),
            'minuto': int(str(minuto)),
            'autor': int(str(autor)),
            'asistente': int(str(asistente)) if asistente is not None else None
        }

        if self.partido_actual:
            self.partido_actual['goles'].append(gol_data)

        return ('gol', gol_data)

    def tarjeta(self, codigo, minuto, jugador, color):
        tarjeta_data = {
            'equipo': str(codigo),
            'minuto': int(str(minuto)),
            'jugador': int(str(jugador)),
            'color': str(color).lower()
        }
        if self.partido_actual:
            self.partido_actual['tarjetas'].append(tarjeta_data)

        return ('tarjeta', tarjeta_data)

    def cambio(self, codigo, minuto, sale, entra):
        cambio_data = {
            'equipo': str(codigo),
            'minuto': int(str(minuto)),
            'sale': int(str(sale)),
            'entra': int(str(entra))
        }
        if self.partido_actual:
            self.partido_actual['cambios'].append(cambio_data)

        return ('cambio', cambio_data)

    def _partido_completo(self):
        if not self.partido_actual:
            return False
        required = ['fecha', 'local', 'visitante', 'titulares_local', 'titulares_visitante']
        return all(key in self.partido_actual for key in required)


