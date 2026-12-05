package com.example.data

import android.content.Context
import com.example.model.VirtualFileItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class PcFileSystemRepository(context: Context) {

    private val rootDir: File = File(context.filesDir, "HyperDeskPC")

    init {
        ensureSeededWorkspace()
    }

    private fun ensureSeededWorkspace() {
        if (!rootDir.exists()) {
            rootDir.mkdirs()
        }
        val defaultFolders = listOf("Desktop", "Documents", "Downloads", "Pictures", "Projects")
        defaultFolders.forEach { folder ->
            File(rootDir, folder).mkdirs()
        }

        val welcomeFile = File(rootDir, "Desktop/Welcome.txt")
        if (!welcomeFile.exists()) {
            welcomeFile.writeText(
                """
                Welcome to HyperDesk PC Launcher v1.0
                =====================================
                
                Tips to master your Android PC Workspace:
                - Drag any window title bar to move it freely across your desktop.
                - Use the Snap Left / Snap Right / Maximize buttons in the title bar.
                - Customize wallpapers, accent colors, taskbar alignment, and icon sizes in Control Panel.
                - Open HyperShell Terminal and try commands like: neofetch, ls, mkdir, apps, help.
                - Open App Manager to pin your favorite Android apps directly to the Desktop or Taskbar.
                """.trimIndent()
            )
        }

        val guideFile = File(rootDir, "Documents/Shortcuts_Guide.md")
        if (!guideFile.exists()) {
            guideFile.writeText(
                """
                # HyperDesk Command & Workspace Guide
                
                ## Built-in PC Suite
                1. **This PC**: Manage folders, create documents, inspect storage.
                2. **HyperShell Terminal**: Unix-inspired command shell synced with this filesystem.
                3. **Task Manager**: Real-time Android RAM, Storage, Battery, and running window control.
                4. **Notepad**: Edit `.txt`, `.md`, and `.kt` files directly on your PC drive.
                5. **HyperWeb Browser**: Browse web docs and quick developer bookmarks.
                6. **App Manager**: Pin, launch, inspect, and organize installed Android apps.
                """.trimIndent()
            )
        }

        val notesFile = File(rootDir, "Documents/System_Notes.txt")
        if (!notesFile.exists()) {
            notesFile.writeText("HyperDesk Kernel: Android Desktop Shell v1.0\nStatus: Ready\n")
        }
    }

    private fun resolveSafe(relativePath: String): File {
        val cleaned = relativePath.trim().trimStart('/')
        val target = if (cleaned.isEmpty()) rootDir else File(rootDir, cleaned)
        val rootCanonical = rootDir.canonicalPath
        val targetCanonical = target.canonicalPath
        return if (targetCanonical == rootCanonical || targetCanonical.startsWith("$rootCanonical${File.separator}")) {
            target
        } else {
            rootDir
        }
    }

    suspend fun listDirectory(relativePath: String): List<VirtualFileItem> = withContext(Dispatchers.IO) {
        val dir = resolveSafe(relativePath)
        if (!dir.exists() || !dir.isDirectory) return@withContext emptyList()
        val rootPath = rootDir.canonicalPath
        (dir.listFiles()?.toList() ?: emptyList())
            .map { file ->
                val rel = file.canonicalPath.removePrefix(rootPath).trimStart(File.separatorChar).replace(File.separatorChar, '/')
                VirtualFileItem(
                    name = file.name,
                    relativePath = rel,
                    isDirectory = file.isDirectory,
                    sizeBytes = if (file.isDirectory) (file.listFiles()?.size?.toLong() ?: 0L) else file.length(),
                    lastModifiedMillis = file.lastModified(),
                    extension = if (file.isDirectory) "" else file.extension.lowercase()
                )
            }
            .sortedWith(compareByDescending<VirtualFileItem> { it.isDirectory }.thenBy { it.name.lowercase() })
    }

    suspend fun createFolder(parentRelativePath: String, folderName: String): Boolean = withContext(Dispatchers.IO) {
        val safeName = folderName.trim().replace("/", "_").replace("\\", "_")
        if (safeName.isEmpty()) return@withContext false
        val parent = resolveSafe(parentRelativePath)
        if (!parent.exists() || !parent.isDirectory) return@withContext false
        val newDir = File(parent, safeName)
        if (newDir.exists()) return@withContext false
        newDir.mkdirs()
    }

    suspend fun writeFile(relativePath: String, content: String): Boolean = withContext(Dispatchers.IO) {
        val file = resolveSafe(relativePath)
        if (file == rootDir) return@withContext false
        file.parentFile?.mkdirs()
        runCatching {
            file.writeText(content)
            true
        }.getOrDefault(false)
    }

    suspend fun readFile(relativePath: String): String = withContext(Dispatchers.IO) {
        val file = resolveSafe(relativePath)
        if (!file.exists() || file.isDirectory) "" else runCatching { file.readText() }.getOrDefault("")
    }

    suspend fun deleteItem(relativePath: String): Boolean = withContext(Dispatchers.IO) {
        val file = resolveSafe(relativePath)
        if (file == rootDir || !file.exists()) return@withContext false
        file.deleteRecursively()
    }

    suspend fun renameItem(relativePath: String, newName: String): Boolean = withContext(Dispatchers.IO) {
        val safeName = newName.trim().replace("/", "_").replace("\\", "_")
        if (safeName.isEmpty()) return@withContext false
        val file = resolveSafe(relativePath)
        if (file == rootDir || !file.exists()) return@withContext false
        val dest = File(file.parentFile, safeName)
        if (dest.exists()) return@withContext false
        file.renameTo(dest)
    }

    fun exists(relativePath: String): Boolean = resolveSafe(relativePath).exists()
    fun isDirectory(relativePath: String): Boolean = resolveSafe(relativePath).isDirectory
}
