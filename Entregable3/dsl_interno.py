from models import Equipo


class EquipoBuilder:
    def __init__(self, gestor):
        self.gestor = gestor
        self.equipo_actual = None

    def equipo(self, nombre: str, codigo: str):
        if len(codigo) != 3:
            raise ValueError("El código del equipo debe tener exactamente 3 letras")
        self.equipo_actual = Equipo(nombre, codigo.upper())
        return self

    def jugador(self, numero: int, nombre: str):
        if self.equipo_actual is None:
            raise ValueError("Debe definir un equipo antes de agregar jugadores")
        self.equipo_actual.agregar_jugador(numero, nombre)
        return self

    def fin(self):
        if self.equipo_actual:
            self.gestor.agregar_equipo(self.equipo_actual)
        self.equipo_actual = None
        return self.gestor
