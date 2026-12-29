package com.example.deltrash
import kotlin.system.exitProcess

// Работает в процессе Shizuku с правами adb shell
class UserService : IUserService.Stub() {
    override fun destroy() { exitProcess(0) }
    override fun exec(cmd: Array<String>): String {
        val p = ProcessBuilder(*cmd).redirectErrorStream(true).start()
        val out = p.inputStream.bufferedReader().readText()
        p.waitFor()
        return out.trim()
    }
}
