package com.gloam

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import java.io.File
import java.nio.file.Files
import java.nio.file.Path

object ModuleManager {
    private val modules = mutableMapOf<String, Module>()
    private val modulesByCategory = mutableMapOf<Category, MutableList<Module>>()

    private val gson = GsonBuilder().setPrettyPrinting().create()
    private var configFile: Path? = null

    fun registerModules(vararg modules: Module) {
        val configDir = net.fabricmc.loader.api.FabricLoader.getInstance().configDir
        configFile = configDir.resolve("gloam").resolve("gloam.json")
        java.nio.file.Files.createDirectories(configFile!!.parent!!)

        for (module in modules) {
            this.modules[module.name] = module
            modulesByCategory.getOrPut(module.category) { mutableListOf() }.add(module)
        }

        loadConfig()
    }

    fun getModule(name: String): Module? = modules[name]

    fun getModulesByCategory(category: Category): List<Module> =
        modulesByCategory[category] ?: emptyList()

    fun getAllModules(): List<Module> = modules.values.toList()

    private fun loadConfig() {
        configFile ?: return
        if (!java.nio.file.Files.exists(configFile!!)) return
        try {
            val json = java.nio.file.Files.readString(configFile!!)
            val obj = com.google.gson.JsonParser.parseString(json).asJsonObject
            for ((name, module) in modules) {
                val enabled = obj.get(name)?.asBoolean ?: false
                if (enabled && !module.enabled) module.enable()
                else if (!enabled && module.enabled) module.disable()
            }
        } catch (e: Exception) {
            com.gloam.utils.Logger.warn("[Gloam] Failed to load config", e)
        }
    }

    fun saveConfig() {
        configFile ?: return
        try {
            val obj = com.google.gson.JsonObject()
            for ((name, module) in modules) {
                obj.addProperty(name, module.enabled)
            }
            java.nio.file.Files.createDirectories(configFile!!.parent!!)
            java.nio.file.Files.writeString(configFile!!, gson.toJson(obj))
        } catch (e: Exception) {
            com.gloam.utils.Logger.warn("[Gloam] Failed to save config", e)
        }
    }
}
