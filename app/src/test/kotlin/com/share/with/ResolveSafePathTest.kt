package com.share.with

import com.share.with.server.ServerManager
import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class ResolveSafePathTest {
    private lateinit var root: File
    private lateinit var outside: File

    @BeforeTest
    fun setUp() {
        val base = createTempDirectory("sharewith-test").toFile()
        root = File(base, "shared").apply { mkdirs() }
        File(root, "sub").mkdirs()
        File(root, "sub/a.txt").writeText("a")
        outside = File(base, "secret.txt").apply { writeText("secret") }
    }

    @AfterTest
    fun tearDown() {
        root.parentFile.deleteRecursively()
    }

    @Test
    fun emptySubPathReturnsRoot() {
        assertEquals(root, ServerManager.resolveSafePath(root, null, "1.1.1.1"))
        assertEquals(root, ServerManager.resolveSafePath(root, "", "1.1.1.1"))
    }

    @Test
    fun childPathIsResolved() {
        val resolved = ServerManager.resolveSafePath(root, "sub/a.txt", "1.1.1.1")
        assertNotNull(resolved)
        assertEquals(File(root, "sub/a.txt").canonicalFile, resolved)
    }

    @Test
    fun parentTraversalIsRejected() {
        assertNull(ServerManager.resolveSafePath(root, "../secret.txt", "1.1.1.1"))
        assertNull(ServerManager.resolveSafePath(root, "sub/../../secret.txt", "1.1.1.1"))
    }

    @Test
    fun absolutePathsAreRejected() {
        assertNull(ServerManager.resolveSafePath(root, outside.absolutePath, "1.1.1.1"))
        assertNull(ServerManager.resolveSafePath(root, "\\windows\\system32", "1.1.1.1"))
    }

    @Test
    fun symlinkEscapeIsRejected() {
        val link = File(root, "link")
        try {
            java.nio.file.Files.createSymbolicLink(link.toPath(), outside.toPath())
        } catch (e: Exception) {
            return // symlinks not supported here
        }
        assertNull(ServerManager.resolveSafePath(root, "link", "1.1.1.1"))
    }

    @Test
    fun siblingWithSharedPrefixIsRejected() {
        val sibling = File(root.parentFile, "shared-evil").apply { mkdirs() }
        File(sibling, "x.txt").writeText("x")
        val link = File(root, "evil")
        try {
            java.nio.file.Files.createSymbolicLink(link.toPath(), sibling.toPath())
        } catch (e: Exception) {
            return
        }
        assertNull(ServerManager.resolveSafePath(root, "evil/x.txt", "1.1.1.1"))
    }
}
