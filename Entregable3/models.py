from dataclasses import dataclass, field
from typing import List, Optional


@dataclass
class Jugador:
    numero: int
    nombre: str

    def __str__(self):
        return f"#{self.numero} {self.nombre}"


@dataclass
class Equipo:
    nombre: str
    codigo: str
    jugadores: List[Jugador] = field(default_factory=list)

    def agregar_jugador(self, numero: int, nombre: str):
        if any(j.numero == numero for j in self.jugadores):
            raise ValueError(f"El número {numero} ya está asignado en {self.nombre}")
        self.jugadores.append(Jugador(numero, nombre))

    def obtener_jugador(self, numero: int) -> Optional[Jugador]:
        return next((j for j in self.jugadores if j.numero == numero), None)

    def __str__(self):
        return f"{self.nombre} ({self.codigo})"


@dataclass
class Gol:
    equipo: str
    minuto: int
    autor: int
    asistente: Optional[int] = None


@dataclass
class Tarjeta:
    equipo: str
    minuto: int
    jugador: int
    color: str


@dataclass
class Cambio:
    equipo: str
    minuto: int
    sale: int
    entra: int


@dataclass
class Partido:
    id: int
    fecha: str
    local: str
    visitante: str
    formacion_local: str = ""
    formacion_visitante: str = ""
    titulares_local: List[int] = field(default_factory=list)
    titulares_visitante: List[int] = field(default_factory=list)
    banco_local: List[int] = field(default_factory=list)
    banco_visitante: List[int] = field(default_factory=list)
    goles: List[Gol] = field(default_factory=list)
    tarjetas: List[Tarjeta] = field(default_factory=list)
    cambios: List[Cambio] = field(default_factory=list)

    def goles_local(self) -> int:
        return sum(1 for g in self.goles if g.equipo == self.local)

    def goles_visitante(self) -> int:
        return sum(1 for g in self.goles if g.equipo == self.visitante)

    def ganador(self) -> Optional[str]:
        gl = self.goles_local()
        gv = self.goles_visitante()
        if gl > gv:
            return self.local
        elif gv > gl:
            return self.visitante
        return None

    def es_empate(self) -> bool:
        return self.ganador() is None

    def __str__(self):
        return f"{self.local} {self.goles_local()} - {self.goles_visitante()} {self.visitante} ({self.fecha})"