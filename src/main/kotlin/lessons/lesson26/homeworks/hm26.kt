package lessons.lesson26.homeworks

import java.io.File

interface Encryptor {
    fun encrypt(content: String): String
}

interface FileProcessor {
    fun findFilesByExtension(extension: String, directory: File): List<File>
    fun encryptFiles(files: List<File>, encryptor: Encryptor)
    fun moveToBackup(files: List<File>, backupDir: File, base: File)
}

class EncryptorImpl(private val shift: Int = 3) : Encryptor {
    override fun encrypt(content: String): String =
        content.map { ch ->
            when (ch) {
                in 'a'..'z' -> 'a' + (ch - 'a' + shift) % 26
                in 'A'..'Z' -> 'A' + (ch - 'A' + shift) % 26
                else -> ch
            }
        }.joinToString("")
}

class FileProcessorImpl : FileProcessor {
    override fun findFilesByExtension(extension: String, directory: File): List<File> {
        if (!directory.exists()) return emptyList()
        return directory.walkTopDown()
            .filter { it.isFile && it.extension == extension }
            .toList()
    }

    override fun encryptFiles(files: List<File>, encryptor: Encryptor) {
        files.forEach { file ->
            File(file.path + ".enc").apply {
                writeText(encryptor.encrypt(file.readText()))
            }
        }
    }

    override fun moveToBackup(files: List<File>, backupDir: File, base: File) {
        files.forEach { file ->
            val target = backupDir.resolve(file.relativeTo(base))
            target.parentFile?.mkdirs()
            file.copyTo(target, overwrite = true)
            file.delete()
        }
    }
}

class EncryptionManager(
    private val processor: FileProcessor,
    private val encryptor: Encryptor
) {
    fun encryptFilesInDirectory(directory: File, backupDir: File, extension: String) {
        val files = processor.findFilesByExtension(extension, directory)
        processor.encryptFiles(files, encryptor)
        processor.moveToBackup(files, backupDir, directory)
    }
}

fun main() {

    println("=== Task 1: file with Hello, Kotlin! ===")
    File("workspace/task1/example.txt").apply {
        parentFile.mkdirs()
        writeText("Hello, Kotlin!")
    }.run {
        println("File exists: ${exists()}")
    }

    println("\n=== Task 2: directory and absolute path ===")
    File("workspace/task2/testDir").apply { mkdirs() }.run {
        println("Is directory: ${isDirectory}")
        println("Absolute path: ${absolutePath}")
    }

    println("\n=== Task 3: structure via resolve ===")
    val structure = File("workspace/task3/structure")
    structure.resolve("myDir").apply { mkdirs() }.run {
        resolve("subDir1").mkdirs()
        resolve("subDir2").mkdirs()
        println("myDir contents: ${list()?.joinToString()}")
    }

    println("\n=== Task 4: nested structure and deletion ===")
    val temp = File("workspace/task4/temp").apply { mkdirs() }
    temp.resolve("inner").apply {
        mkdirs()
        resolve("file1.txt").writeText("content 1")
        resolve("file2.txt").writeText("content 2")
    }
    temp.resolve("emptyDir").mkdirs()

    // Delete workspace/task4 recursively: deepest elements first
    File("workspace/task4").walkBottomUp()
        .sortedByDescending { it.path.length }
        .forEach { it.delete() }

    println("task4 exists after deletion: ${File("workspace/task4").exists()}")

    println("\n=== Task 5: config file and printing values ===")
    val config = File("workspace/task5/config/config.txt").apply {
        parentFile.mkdirs()
        writeText(
            """
            host=localhost
            port=8080
            user=admin
            timeout=30
            """.trimIndent()
        )
    }
    config.readLines().forEach { line ->
        line.substringAfter('=').also { println(it) }
    }

    println("\n=== Task 6: walking through workspace ===")
    val root = File("workspace")
    if (root.exists()) {
        println("--- Directories ---")
        root.walkTopDown().filter { it.isDirectory }.forEach { println(it.absolutePath) }
        println("--- Files ---")
        root.walkTopDown().filter { it.isFile }.forEach { println(it.absolutePath) }
    } else {
        println("The workspace directory has not been created yet.")
    }

    println("\n=== Task 7: readme.md ===")
    File("workspace/task7/docs").apply { mkdirs() }.run {
        val readme = resolve("readme.md")
        if (!readme.exists()) {
            readme.writeText("This is a README file.")
        }
        println("Content: ${readme.readText()}")
    }

    println("\n=== Task 8: copying with structure preserved ===")
    val data = File("workspace/task8/data").apply {
        listOf("1/4/prod/data14.mysql", "2/3/prod/data23.mysql", "5/2/prod/data52.mysql")
            .forEach {
                resolve(it).apply { parentFile.mkdirs() }.writeText("data")
            }
    }
    val backup = File("workspace/task8/backup").apply { mkdirs() }

    data.walkTopDown()
        .filter { it.isFile }
        .forEach { file ->
            val relative = file.relativeTo(data)
            val target = backup.resolve(relative)
            target.parentFile?.mkdirs()
            file.copyTo(target, overwrite = true)
            println("Copied: ${file.path} -> ${target.path}")
        }

    println("\n=== Encryptor: testing ===")
    val encWorkspace = File("workspace/enc").apply { mkdirs() }
    encWorkspace.resolve("sub1/secret.txt").apply { parentFile.mkdirs() }.writeText("Hello Kotlin!")
    encWorkspace.resolve("sub2/deep/note.txt").apply { parentFile.mkdirs() }.writeText("AbcXYZ")
    encWorkspace.resolve("readme.md").writeText("# Docs")
    encWorkspace.resolve("image.png").writeBytes(byteArrayOf(1, 2, 3))

    val manager = EncryptionManager(FileProcessorImpl(), EncryptorImpl(shift = 3))
    manager.encryptFilesInDirectory(
        directory = encWorkspace,
        backupDir = encWorkspace.resolve("backup"),
        extension = "txt"
    )
}
