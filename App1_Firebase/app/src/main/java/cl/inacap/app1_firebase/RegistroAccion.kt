package cl.inacap.app1_firebase

data class RegistroAccion(
    val fecha: String = "",
    val hora: String = "",
    val usuario: String = "",
    val rut: String = "",
    val accion: String = "",
    val temperatura: Double = 0.0
)