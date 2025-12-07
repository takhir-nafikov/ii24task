package org.ufku

import io.github.cdimascio.dotenv.dotenv
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.InputStreamReader
import java.io.OutputStreamWriter


fun main(): kotlin.Unit = runBlocking {
    // ⭐ 1. Запускаем локальный MCP-сервер @z_ai/mcp-server
    val pb = ProcessBuilder("cmd.exe", "/c", "npx", "-y", "@z_ai/mcp-server")
    val env = pb.environment()
    env["Z_AI_API_KEY"] = dotenv().get("API_KEY")
    env["Z_AI_MODE"] = "ZAI"   // или ZHIPU

    pb.redirectErrorStream(true) // stderr → stdout, чтобы всё читать одним потоком
    val process = pb.start()

    val reader = BufferedReader(InputStreamReader(process.inputStream))
    val writer = BufferedWriter(OutputStreamWriter(process.outputStream))

    val json = Json { prettyPrint = false }

    // Удобный хелпер: отправить одну JSON-RPC команду
    fun sendMessage(obj: JsonObject) {
        val line = json.encodeToString(JsonObject.serializer(), obj)
        println("→ $line")
        writer.write(line)
        writer.newLine() // MCP ожидает "одна строка – один JSON"
        writer.flush()
    }

    // Удобный хелпер: прочитать одну строку ответа
    fun readMessage(): String? {
        val line = reader.readLine()
        if (line != null) {
            println("← $line")
        }
        return line
    }

    // ⭐ 3. Вызов инструмента analyze_image (или image_analysis)
    val imagePath = "F:\\Repos\\ii24task\\images\\{D19A778B-07D7-43CA-B318-EA420D82A288}.png"  // положи картинку рядом с jar/классами

    val callReq = buildJsonObject {
        put("jsonrpc", "2.0")
        put("id", 2)
        put("method", "tools/call")
        putJsonObject("params") {
            put("name", "analyze_image")
            putJsonObject("arguments") {
                // 🔴 ОБЯЗАТЕЛЬНО: image_source – строка
                // сюда ты кладёшь путь к файлу, data URL или URL, в зависимости от того,
                // как этот конкретный сервер ожидает источник изображения
                put("image_source", imagePath) // например "./demo.png" или "file:./demo.png"

                put(
                    "prompt",
                    "Опиши подробно, что находится на этой картинке, ответь верни на английском языке"
                )
            }
        }
    }

    sendMessage(callReq)

    // ⭐ 4. Читаем ответ от инструмента
    while (true) {
        val responseLine = readMessage()
        if (responseLine != null) {
            println("Tool result: $responseLine")
        }
        delay(100L)
    }
}