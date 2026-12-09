package com.example.ternakku.ui.navigation

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HEWAN = "hewan"
    const val HEWAN_FORM = "hewan_form"

    /** id = 0 berarti tambah data baru, selain itu berarti edit. */
    fun hewanForm(id: Int = 0): String = "$HEWAN_FORM/$id"

    fun hewanFormPattern(): String = "$HEWAN_FORM/{id}"
}
