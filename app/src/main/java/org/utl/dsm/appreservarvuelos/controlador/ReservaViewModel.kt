package org.utl.dsm.appreservarvuelos.controlador

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.JsonSyntaxException
import kotlinx.coroutines.Dispatchers // Importante para el hilo secundario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext // Importante para cambiar de contexto
import org.utl.dsm.appreservarvuelos.modelo.RetrofitClient
import retrofit2.HttpException
import java.io.IOException
import Reserva
import android.util.Patterns

class ReservaViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState

    private val _qrState = MutableStateFlow<QrState>(QrState.Idle)
    val qrState: StateFlow<QrState> = _qrState

    // 1. OBTENER REGISTROS (GET)
    fun cargarReservas() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            try {
                // Cambiamos a Dispatchers.IO para no bloquear la UI
                val respuesta = withContext(Dispatchers.IO) {
                    RetrofitClient.instance.obtenerReservas()
                }
                _uiState.value = UiState.Success(respuesta)
            } catch (e: Exception) {
                _uiState.value = UiState.Error(handleException(e))
            }
        }
    }

    // 2. AGREGAR REGISTROS (POST)
    fun agregarReserva(reserva: Reserva, onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    RetrofitClient.instance.agregarReserva(reserva)
                }
                cargarReservas()
                onSuccess()
            } catch (e: Exception) {
                _uiState.value = UiState.Error("Error al registrar: ${e.message}")
            }
        }
    }

    // 3. MODIFICAR REGISTROS (PUT)
    fun actualizarReserva(id: Int, reserva: Reserva, onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    RetrofitClient.instance.actualizarReserva(id, reserva)
                }
                cargarReservas()
                onSuccess()
            } catch (e: Exception) {
                _uiState.value = UiState.Error("Error al actualizar: ${e.message}")
            }
        }
    }

    // 4. ELIMINAR REGISTROS (DELETE)
    fun eliminarReserva(id: Int) {
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    RetrofitClient.instance.eliminarReserva(id)
                }
                cargarReservas()
            } catch (e: Exception) {
                _uiState.value = UiState.Error("Error al eliminar: ${e.message}")
            }
        }
    }

    // 5. OBTENER QR (GET - Imagen)
    fun obtenerQr(id: Int) {
        viewModelScope.launch {
            _qrState.value = QrState.Loading
            try {
                val bitmap = withContext(Dispatchers.IO) {
                    val response = RetrofitClient.instance.obtenerQr(id)
                    if (response.isSuccessful && response.body() != null) {
                        val bytes = response.body()!!.bytes()
                        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                    } else null
                }

                if (bitmap != null) {
                    _qrState.value = QrState.Success(bitmap)
                } else {
                    _qrState.value = QrState.Error("No se pudo obtener el QR")
                }
            } catch (e: Exception) {
                _qrState.value = QrState.Error("Error de conexión: ${e.localizedMessage}")
            }
        }
    }

    // Función auxiliar para limpiar estados QR
    fun resetQrState() { _qrState.value = QrState.Idle }

    private fun handleException(e: Exception): String = when (e) {
        is IOException -> "Error de red. Verifica IP: 10.0.2.2 y tu servidor."
        is HttpException -> "Error del servidor (${e.code()})."
        is JsonSyntaxException -> "Error de formato de datos."
        else -> e.localizedMessage ?: "Error desconocido"
    }

    sealed class UiState {
        object Loading : UiState()
        data class Success(val data: List<Reserva>) : UiState()
        data class Error(val message: String) : UiState()
    }

    sealed class QrState {
        object Idle : QrState()
        object Loading : QrState()
        data class Success(val bitmap: Bitmap) : QrState()
        data class Error(val message: String) : QrState()
    }

    fun validarDatos(
        p: String, e: String, o: String, d: String, ae: String, asie: String,
        onError: (String, String?) -> Unit
    ): Boolean {
        var esValido = true

        // Validaciones
        if (p.isBlank()) { onError("p", "El pasajero es obligatorio"); esValido = false }

        if (!Patterns.EMAIL_ADDRESS.matcher(e).matches()) {
            onError("e", "Formato de correo inválido"); esValido = false
        }

        if (o.isBlank()) { onError("o", "Selecciona un origen"); esValido = false }
        if (d.isBlank()) { onError("d", "Selecciona un destino"); esValido = false }
        if (ae.isBlank()) { onError("ae", "Selecciona una aerolínea"); esValido = false }
        if (asie.isBlank()) { onError("asie", "El asiento es obligatorio"); esValido = false }

        return esValido
    }
}