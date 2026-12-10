package com.example.ucp2pam_0181.uicontroller

import com.example.ucp2pam_0181.R

interface DestinasiNavigasi {
    val route: String
    val titleRes: Int
}

object DestinasiLogin : DestinasiNavigasi {
    override val route = "login"
    override val titleRes = R.string.login_title
}

object DestinasiRegister : DestinasiNavigasi {
    override val route = "register"
    override val titleRes = R.string.register_title
}

object DestinasiHome : DestinasiNavigasi {
    override val route = "home"
    override val titleRes = R.string.home_title
}

object DestinasiKatalog : DestinasiNavigasi {
    override val route = "katalog"
    override val titleRes = R.string.katalog_title
}

object DestinasiTambahHewan : DestinasiNavigasi {
    override val route = "tambah_hewan"
    override val titleRes = R.string.tambah_hewan_title
}

object DestinasiDetailHewan : DestinasiNavigasi {
    override val route = "detail_hewan"
    override val titleRes = R.string.detail_hewan_title
    const val ID_HEWAN_ARG = "hewanId"
    val routeWithArgs = "$route/{$ID_HEWAN_ARG}"
}

object DestinasiEditHewan : DestinasiNavigasi {
    override val route = "edit_hewan"
    override val titleRes = R.string.edit_hewan_title
    const val ID_HEWAN_ARG = "hewanId"
    val routeWithArgs = "$route/{$ID_HEWAN_ARG}"
}