package com.miller.rateioconta.model

data class Despesa(
    val id: Long,
    val valorCentavos: Long,
    val compartilhada: Boolean,
    val pessoa: String?
)
