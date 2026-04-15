package uk.lozx.api

import com.sun.tools.jdeprscan.Main.call
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.Version
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import java.io.File

fun main() {
    embeddedServer(Netty, port = SERVER_PORT, host = SERVER_HOST, module = Application::module)
        .start(wait = true)
}
private val platform = getPlatform()
private val os = System.getProperty("os.name")

fun countFolders(path: String): Int {
    val directory = File(path).also { it.parentFile?.mkdirs() }
    return directory.listFiles { file -> file.isDirectory }?.size ?: 0
}
fun countFoldersRecursively(path: String): Int {
    return File(path).also { it.parentFile?.mkdirs() }
        .walkTopDown()
        .filter { it.isDirectory && it.absolutePath != path } // exclude root
        .count()
}
fun Application.module() {
    install(ShutDownUrl.ApplicationCallPlugin) {
        shutDownUrl = "/shutdown"
        exitCodeSupplier = { 0 }
    }
    routing {
        get("/") {
            call.respondText("no")
        }
        get("/status/{status}") {
            val status = call.parameters["status"] ?: "default"
            OK = status.toByte()
            call.respondText("Status set to: $status")
        }
        get("/status") {
            call.respondText("Current status: $OK")
        }
        get("/fun/sf/{text}/{path}/{file_name}/{key}") {
            val text = call.parameters["text"] ?: "default"
            val filename = call.parameters["file_name"] ?: "default"
            val path = call.parameters["path"] ?: "default"
            val key = call.parameters["key"] ?: "default"
            if (key == KEY.toString()) {
                File("/db/$key/$path", "$filename.txt").also {
                    it.parentFile?.mkdirs()
                    it.appendText("$text\n")
                }
                call.respondText("saved/added:- $text successfully")
            }
        }
        get("/fun/rf/{path}/{file_name}/{key}") {
            val filename = call.parameters["file_name"] ?: "default"
            val path = call.parameters["path"] ?: "default"
            val key = call.parameters["key"] ?: "default"
            if (key == KEY.toString()) {
                File("/db/$key/$path", "$filename.txt").also {
                    it.parentFile?.mkdirs()
                    val content = it.readText()
                    val separator = "—".repeat(40)
                    call.respondText("read/fetched:- $filename successfully\n$separator\n$content")
                }
            }
        }
        get("/fun/lf/{path}/{key}") {
            val path = call.parameters["path"] ?: "default"
            val key = call.parameters["key"] ?: "default"
            if (key == KEY.toString()) {
                val files = File("/db/$key/$path").listFiles()
                val separator = "—".repeat(40)
                val response = buildString {
                    appendLine("files in:- $path")
                    appendLine(separator)
                    files?.forEach { appendLine(it.name) }
                }
                call.respondText(response)
            }
        }
        get("/fun/lf/{key}") {
            val key = call.parameters["key"] ?: "default"
            if (key == KEY.toString()) {
                val files = File("/db/$key/").listFiles()
                val separator = "—".repeat(40)
                val response = buildString {
                    appendLine("folders in:- $key")
                    appendLine(separator)
                    files?.forEach { appendLine(it.name) }
                }
                call.respondText(response)
            }
        }
        get("/version") {
            call.respondText(VERSION)
        }
        get("/v") {
            call.respondText(VERSION)
        }
        get("/info/{page}") {
            val page = call.parameters["page"] ?: "default"
            val separator = "—".repeat(40)
            if (page == "all") {
                val info = buildString {
                    appendLine("Server info:")
                    appendLine(separator)
                    appendLine("Platform: ${platform.name}")
                    appendLine(separator)
                    appendLine("Status: $OK")
                    appendLine(separator)
                    appendLine("OS: $os")
                }
                call.respondText(info)
            } else if (page == "useless-info") {
                val info = buildString {
                    val count = countFolders("/db")
                    val count2 = countFoldersRecursively("/db")
                    appendLine("This is some useless info:")
                    appendLine(separator)
                    appendLine("Number of users: $count")
                    appendLine(separator)
                    appendLine("Number of folders: $count2")
                }
                call.respondText(info)
            } else {
                val info = buildString {
                    appendLine("info:")
                    appendLine(separator)
                    appendLine("Platform: ${platform.name}")
                    appendLine(separator)
                    appendLine("Status: $OK")
                }
                call.respondText(info)
            }
        }
        get("/info") {
            val separator = "—".repeat(40)
            val info = buildString {
                appendLine("info:")
                appendLine(separator)
                appendLine("Platform: ${platform.name}")
                appendLine(separator)
                appendLine("Status: $OK")
            }
            call.respondText(info)
        }
        get("/shutdown/{key}") {
            val key = call.parameters["key"] ?: "default"
            call.respondText("Shutting down...", status = HttpStatusCode.OK)
            println("shutdown")
            System.exit(0)
        }
    }
}
