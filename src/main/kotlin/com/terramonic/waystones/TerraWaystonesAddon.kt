package com.terramonic.waystones

import io.papermc.paper.plugin.entrypoint.LaunchEntryPointHandler
import xyz.xenondevs.nova.addon.Addon

object TerraWaystonesAddon : Addon() {

    @Suppress("UnstableApiUsage")
    private fun isPluginLoaded(name: String): Boolean =
        LaunchEntryPointHandler.INSTANCE.storage.asSequence()
            .flatMap { (_, storage) -> storage.registeredProviders }
            .any { it.meta.name.equals(name, ignoreCase = true) }

    val isMachinesInstalled: Boolean by lazy { isPluginLoaded("Machines") }
    val isSimpleUpgradesInstalled: Boolean by lazy { isPluginLoaded("Simple_Upgrades") }

}
