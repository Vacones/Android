package com.example.vacones.data.remote

import com.google.gson.JsonParser
import retrofit2.HttpException

/** Mensaje `error` que manda el backend en el cuerpo de la respuesta, si lo hay. */
fun HttpException.serverMessage(): String? = runCatching {
    // Lee una copia del cuerpo para que se pueda consultar más de una vez.
    val source = response()?.errorBody()?.source() ?: return@runCatching null
    source.request(Long.MAX_VALUE)
    val body = source.buffer.clone().readUtf8()
    JsonParser.parseString(body).asJsonObject.get("error")?.asString
}.getOrNull()

/** El backend responde "Ruta no encontrada" cuando su versión aún no tiene ese endpoint. */
fun HttpException.isMissingRoute(): Boolean =
    code() == 404 && serverMessage() == "Ruta no encontrada"
