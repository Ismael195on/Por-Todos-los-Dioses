package com.example.todoslosdioses.data.cloudinary

import io.ktor.client.HttpClient
import io.ktor.client.request.forms.formData
import io.ktor.client.request.forms.submitFormWithBinaryData
import io.ktor.client.statement.bodyAsText
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

class CloudinaryUploader(
    private val client: HttpClient
) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun uploadImage(imageBytes: ByteArray, fileName: String = "upload.jpg"): String {
        val response = client.submitFormWithBinaryData(
            url = CloudinaryConfig.uploadUrl,
            formData = formData {
                append("upload_preset", CloudinaryConfig.UPLOAD_PRESET)
                if (CloudinaryConfig.FOLDER.isNotBlank()) {
                    append("folder", CloudinaryConfig.FOLDER)
                }
                append(
                    key = "file",
                    value = imageBytes,
                    headers = Headers.build {
                        append(HttpHeaders.ContentType, "image/jpeg")
                        append(HttpHeaders.ContentDisposition, "filename=\"$fileName\"")
                    }
                )
            }
        )

        val body = response.bodyAsText()
        if (response.status.value !in 200..299) {
            throw IllegalStateException("Error al subir a Cloudinary (${response.status.value}): $body")
        }

        val secureUrl = json.parseToJsonElement(body).jsonObject["secure_url"]?.jsonPrimitive?.content
        return secureUrl ?: throw IllegalStateException("Cloudinary no devolvió secure_url: $body")
    }

    fun close() {
        client.close()
    }
}