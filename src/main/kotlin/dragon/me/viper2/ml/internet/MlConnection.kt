package dragon.me.viper2.ml.internet

import dragon.me.viper2.Viper2
import dragon.me.viper2.features.autoclicker.AutoClickerFeatures
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.headers
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.ContentType.Application.Json
import io.ktor.http.contentType
import io.ktor.http.headers
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

object MlConnection {

    private val client = HttpClient(CIO){
        install(ContentNegotiation) {
            json(
                Json {
                    ignoreUnknownKeys = true
                }
            )
        }
    }

    suspend fun sendAutoClickerRequest(feature: AutoClickerFeatures): PredictionResponse{

        val token = Viper2.Companion.plugin.config.getString("cloud-key")

        val url = Viper2.Companion.plugin.config.getString("cloud-url")

        return client.post("$url/api/predict"){
            contentType(ContentType.Application.Json)
            headers {
                append("Authorization", "Bearer $token")
            }

            setBody(PredictionRequest(

                model = "autoclicker",
                features = feature.toArray().toList()

            ))

        }.body()

    }

}