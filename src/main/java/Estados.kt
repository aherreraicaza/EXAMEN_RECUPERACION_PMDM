package org.danielcastelao.dam

enum class Niveles(val valor: Int) {
    NIVEL_0(0), NIVEL_1(1), MOVIENDO(2), ERROR(-1)
}

enum class Botones { nivel_0, nivel_1, ninguno }

enum class Alarmas(val codigo: Int, val mensaje: String) {
    MECANICO(1, "Error 1: fallo mecanico"),
    SOFTWARE(2, "Error 2: fallo software"),
    NO_IDENTIFICADO(3, "Error 3: no identificado");

    companion object {
        fun desde(codigo: Int): Alarmas = entries.find { it.codigo == codigo } ?: NO_IDENTIFICADO
    }
}

data class Transicion(val destino: Estados, val nivelAlLlegar: Int? = null)

sealed class Estados {
    abstract fun onEnter()

    object Idle : Estados() {
        override fun onEnter() {
            if (nivel_actual != Niveles.NIVEL_0.valor && nivel_actual != Niveles.NIVEL_1.valor) {
                nivel_actual = Niveles.NIVEL_0.valor
            }
        }

        fun elegirDestino(pulsado: Botones): Transicion = when {
            nivel_actual == Niveles.NIVEL_0.valor && pulsado == Botones.nivel_1 -> Transicion(MovingUP)
            nivel_actual == Niveles.NIVEL_1.valor && pulsado == Botones.nivel_0 -> Transicion(MovingDOWN)
            else -> Transicion(Idle)
        }
    }

    object MovingUP : Estados() {
        override fun onEnter() {
            nivel_actual = Niveles.MOVIENDO.valor
        }

        fun terminarTrayecto(): Transicion = Transicion(Idle, Niveles.NIVEL_1.valor)
    }

    object MovingDOWN : Estados() {
        override fun onEnter() {
            nivel_actual = Niveles.MOVIENDO.valor
        }

        fun terminarTrayecto(): Transicion = Transicion(Idle, Niveles.NIVEL_0.valor)
    }

    object Error : Estados() {
        override fun onEnter() {
            nivel_actual = Niveles.ERROR.valor
        }

        fun mostrarMensaje(codigo: Int) {
            println(Alarmas.desde(codigo).mensaje)
        }
    }
}