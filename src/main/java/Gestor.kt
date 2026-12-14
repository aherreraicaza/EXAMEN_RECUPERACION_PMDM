package org.danielcastelao.dam

var nivel_actual: Int = Niveles.NIVEL_0.valor
var estado_acual: Estados = Estados.Idle
var boton: Botones = Botones.ninguno
var llegada: Boolean = false
var alarma: Int = 0

fun gestor(): Int {
    val anterior = estado_acual
    val transicion = when (estado_acual) {
        is Estados.Idle -> {
            if (alarma > 0) Transicion(Estados.Error)
            else Estados.Idle.elegirDestino(boton)
        }
        is Estados.MovingUP -> {
            when {
                alarma > 0 -> Transicion(Estados.Error)
                llegada -> Estados.MovingUP.terminarTrayecto()
                else -> Transicion(Estados.MovingUP)
            }
        }
        is Estados.MovingDOWN -> {
            when {
                alarma > 0 -> Transicion(Estados.Error)
                llegada -> Estados.MovingDOWN.terminarTrayecto()
                else -> Transicion(Estados.MovingDOWN)
            }
        }
        is Estados.Error -> Transicion(Estados.Error)
    }

    boton = Botones.ninguno
    llegada = false

    transicion.nivelAlLlegar?.let { nivel_actual = it }
    estado_acual = transicion.destino
    if (estado_acual is Estados.Error && anterior !is Estados.Error) {
        Estados.Error.mostrarMensaje(alarma)
    }
    estado_acual.onEnter()
    return nivel_actual
}