package com.share.with

import com.share.with.server.ServerManager
import com.share.with.server.WebTemplates
import com.share.with.state.AppState
import com.share.with.state.SecurityMode
import com.share.with.state.SharedItem
import io.ktor.client.request.forms.submitForm
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.statement.bodyAsBytes
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.Parameters
import io.ktor.server.testing.ApplicationTestBuilder
import io.ktor.server.testing.testApplication
import java.io.ByteArrayInputStream
import java.io.File
import java.util.UUID
import java.util.zip.ZipInputStream
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/** HTTP tests against the same route module installed by the production Netty server. */
class ServerRoutesTest {
    private lateinit var root: File
    private val assets = listOf(File("src/main/assets"), File("app/src/main/assets")).first { it.exists() }
    private val res = listOf(File("src/main/res"), File("app/src/main/res")).first { it.exists() }

    @BeforeTest
    fun setup() {
        root = createTempDirectory("sharewith-http").toFile()
        File(root, "hello.txt").writeText("hello from the real route")
        AppState.sharedItems.clear()
        AppState.clearActiveAndPending()
        AppState.blockedIps.clear()
        AppState.isHttpsActive = false
        AppState.securityMode = SecurityMode.NONE
        ServerManager.clearSecurityState()
        WebTemplates.loadTemplates { File(assets, it).readText() }
        AppState.sharedItems.add(SharedItem("test-root", "Test folder", root.path, 0L, true))
    }

    @AfterTest
    fun cleanup() {
        AppState.sharedItems.clear()
        AppState.clearActiveAndPending()
        AppState.blockedIps.clear()
        AppState.securityMode = SecurityMode.NONE
        ServerManager.clearSecurityState()
        root.deleteRecursively()
    }

    private fun strings(header: String?): WebTemplates.WebStrings {
        val language = WebTemplates.pickLanguage(header, "en")
        val folder = when (language) { "en" -> "values"; "he" -> "values-iw"; else -> "values-$language" }
        val nodes = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(File(res, "$folder/strings.xml")).getElementsByTagName("string")
        val text = (0 until nodes.length).associate { nodes.item(it).attributes.getNamedItem("name").nodeValue to nodes.item(it).textContent }
        val names = R.string::class.java.fields.associate { it.getInt(null) to it.name }
        return object : WebTemplates.WebStrings {
            override val language = language
            override fun get(id: Int, vararg args: Any): String {
                val value = text[names[id]] ?: error("Missing string $id")
                return if (args.isEmpty()) value else String.format(value, *args)
            }
        }
    }

    private fun ApplicationTestBuilder.routes() {
        application { ServerManager.install(this, ::strings) }
    }

    private fun csrf(html: String): String = assertNotNull(Regex("name=\"csrf_token\" value=\"([^\"]+)\"").find(html)).groupValues[1]

    @Test
    fun servesRealTemplatesAndSecurityHeaders() = testApplication {
        routes()
        val response = client.get("/")
        assertEquals(HttpStatusCode.OK, response.status)
        assertTrue(response.bodyAsText().contains("Test folder"))
        assertEquals("nosniff", response.headers["X-Content-Type-Options"])
        assertEquals("DENY", response.headers["X-Frame-Options"])
        assertTrue(response.headers["Content-Security-Policy"].orEmpty().contains("default-src 'self'"))
        assertTrue(client.get("/style.css").bodyAsText().contains("--primary"))
    }

    @Test
    fun passwordLoginRequiresCsrfAndSetsHttpOnlyCookie() = testApplication {
        AppState.securityMode = SecurityMode.PASSWORD
        val http = createClient { followRedirects = false }
        routes()
        val forbidden = http.submitForm("/login", Parameters.build { append("password", AppState.password) })
        assertEquals(HttpStatusCode.Forbidden, forbidden.status)
        val token = csrf(http.get("/").bodyAsText())
        val login = http.submitForm("/login", Parameters.build { append("password", AppState.password); append("csrf_token", token) })
        assertEquals(HttpStatusCode.Found, login.status)
        val cookie = assertNotNull(login.headers[HttpHeaders.SetCookie])
        assertTrue(cookie.contains("HttpOnly", ignoreCase = true))
        assertTrue(cookie.contains("SameSite=Lax", ignoreCase = true))
        val session = cookie.substringBefore(';')
        assertTrue(http.get("/") { header(HttpHeaders.Cookie, session) }.bodyAsText().contains("Test folder"))
        assertEquals(HttpStatusCode.Forbidden, http.get("/download?id=test-root").status)
        val replay = http.submitForm("/login", Parameters.build { append("password", AppState.password); append("csrf_token", token) })
        assertEquals(HttpStatusCode.Forbidden, replay.status)
    }

    @Test
    fun fiveWrongPasswordsLockOutTheNextAttempt() = testApplication {
        AppState.securityMode = SecurityMode.PASSWORD
        routes()
        var token = csrf(client.get("/").bodyAsText())
        repeat(5) {
            val response = client.submitForm("/login", Parameters.build { append("password", "wrong-" + UUID.randomUUID()); append("csrf_token", token) })
            assertEquals(HttpStatusCode.OK, response.status)
            token = csrf(response.bodyAsText())
        }
        val locked = client.submitForm("/login", Parameters.build { append("password", AppState.password); append("csrf_token", token) })
        assertEquals(HttpStatusCode.TooManyRequests, locked.status)
        assertTrue(AppState.activeSessions.isEmpty())
    }

    @Test
    fun manualApprovalRequiresAnApprovedSession() = testApplication {
        AppState.securityMode = SecurityMode.MANUAL_APPROVAL
        routes()
        val http = createClient { followRedirects = false }
        val waiting = http.get("/")
        assertTrue(waiting.bodyAsText().contains("waitingContainer"))
        val pending = AppState.pendingApprovals.single()
        assertEquals(HttpStatusCode.Forbidden, http.get("/download?id=test-root").status)
        AppState.approvePending(pending.token)
        val approved = http.get("/approve-check?token=${pending.token}")
        assertTrue(approved.bodyAsText().contains("approved"))
        val cookie = assertNotNull(approved.headers[HttpHeaders.SetCookie]).substringBefore(';')
        assertTrue(http.get("/") { header(HttpHeaders.Cookie, cookie) }.bodyAsText().contains("Test folder"))
    }

    @Test
    fun blockedIpCannotReadFilesEvenWithoutAuthenticationMode() = testApplication {
        AppState.securityMode = SecurityMode.MANUAL_APPROVAL
        routes()
        client.get("/")
        val ip = AppState.pendingApprovals.single().ipAddress
        AppState.blockIp(ip)
        AppState.securityMode = SecurityMode.NONE
        assertFalse(client.get("/").bodyAsText().contains("Test folder"))
        assertEquals(HttpStatusCode.Forbidden, client.get("/download?id=test-root").status)
    }

    @Test
    fun downloadsActualFileAndZipAndDeniesTraversal() = testApplication {
        routes()
        assertEquals("hello from the real route", client.get("/download?id=test-root&subPath=hello.txt").bodyAsText())
        assertEquals(HttpStatusCode.Forbidden, client.get("/download?id=test-root&subPath=..%2Fsecret.txt").status)
        assertEquals(HttpStatusCode.NotFound, client.get("/download?id=not-shared").status)
        val archive = client.get("/download?id=test-root")
        assertEquals(HttpStatusCode.OK, archive.status)
        ZipInputStream(ByteArrayInputStream(archive.bodyAsBytes())).use { zip ->
            assertEquals("hello.txt", zip.nextEntry.name)
            assertEquals("hello from the real route", zip.readBytes().toString(Charsets.UTF_8))
        }
        val preview = client.get("/download?id=test-root&subPath=hello.txt&preview=true")
        assertTrue(preview.headers["Content-Security-Policy"].orEmpty().contains("sandbox"))
    }

    @Test
    fun clientLanguageControlsPageLanguageAndDirection() = testApplication {
        routes()
        val hebrew = client.get("/") { header("Accept-Language", "he-IL, en;q=0.8") }.bodyAsText()
        assertTrue(hebrew.contains("lang=\"he\" dir=\"rtl\""))
        val french = client.get("/") { header("Accept-Language", "fr-FR") }.bodyAsText()
        assertTrue(french.contains("lang=\"fr\" dir=\"ltr\""))
    }
}
