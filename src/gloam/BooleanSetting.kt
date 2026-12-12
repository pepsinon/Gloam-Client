package com.gloam

class BooleanSetting(
    val name: String,
    var value: Boolean = false,
    val description: String = ""
) {
    fun toggle() { value = !value }
}
