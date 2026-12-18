package com.myxoz.life.lifecore.ldc

// Maybe move to core
data class Bank(val name: String, val plz: String, val ort: String, val bic: String) {
    fun format() = "$name · $ort, $plz · $bic"
}