package org.utl.dsm.appreservarvuelos.modelo

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import Reserva

interface ApiService {
    // Servicios de gestión de datos
    @GET("/reservas")
    suspend fun obtenerReservas(): List<Reserva>

    @POST("/reservas")
    suspend fun agregarReserva(@Body reserva: Reserva): Reserva

    @PUT("/reservas/{id}")
    suspend fun actualizarReserva(@Path("id") id: Int, @Body reserva: Reserva): Reserva

    @DELETE("/reservas/{id}")
    suspend fun eliminarReserva(@Path("id") id: Int): Response<Unit>

    // Nuevo servicio para obtener el QR
    // Como el servidor devuelve una imagen (bytes), usamos ResponseBody
    @GET("/reservas/qr/{id}")
    suspend fun obtenerQr(@Path("id") id: Int): Response<ResponseBody>
}