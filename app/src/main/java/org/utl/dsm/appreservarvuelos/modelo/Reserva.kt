import com.google.gson.annotations.SerializedName

data class Reserva(
    @SerializedName("aerolinea") val aerolinea: String,
    @SerializedName("asiento") val asiento: String,
    @SerializedName("clase") val clase: String,
    @SerializedName("costo") val costo: Double? = 0.0,
    @SerializedName("destino") val destino: String,
    @SerializedName("email") val email: String,
    @SerializedName("estatus") val estatus: String? = "Confirmado",
    @SerializedName("fecha") val fecha: String,
    @SerializedName("hora") val hora: String,
    @SerializedName("id") val id: Int? = null,
    @SerializedName("origen") val origen: String,
    @SerializedName("pasajero") val pasajero: String
)