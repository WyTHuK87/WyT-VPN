package com.www.wythuk.viewmodel

import androidx.lifecycle.ViewModel
import com.dokar.sonner.ToastType
import com.wgtunnel.backend.state.BackendStatus
import com.www.wythuk.R
import com.www.wythuk.core.orchestration.TunnelCoordinator
import com.www.wythuk.domain.enums.TunnelMode
import com.www.wythuk.domain.model.GeneralSettings
import com.www.wythuk.domain.model.TunnelConfig
import com.www.wythuk.domain.repository.GeneralSettingRepository
import com.www.wythuk.domain.repository.GlobalEffectRepository
import com.www.wythuk.domain.repository.InstalledPackageRepository
import com.www.wythuk.domain.repository.TunnelRepository
import com.www.wythuk.domain.sideeffect.GlobalSideEffect
import com.www.wythuk.ui.screens.tunnels.splittunnel.state.SplitBehavior
import com.www.wythuk.ui.screens.tunnels.splittunnel.state.formatPackageNames
import com.www.wythuk.ui.screens.tunnels.splittunnel.state.parsePackageNames
import com.www.wythuk.ui.state.EditableConfig
import com.www.wythuk.ui.state.EditableInterface
import com.www.wythuk.ui.state.SplitAppListSummary
import com.www.wythuk.ui.state.SplitTunnelUiState
import com.www.wythuk.ui.state.splitAppListSummary
import com.www.wythuk.util.StringValue
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import org.orbitmvi.orbit.OrbitContainerHost
import org.orbitmvi.orbit.viewmodel.orbitContainer

class SplitTunnelViewModel(
    private val tunnelRepository: TunnelRepository,
    private val packageRepository: InstalledPackageRepository,
    private val globalEffectRepository: GlobalEffectRepository,
    private val settingsRepository: GeneralSettingRepository,
    private val tunnelCoordinator: TunnelCoordinator,
    val tunnelId: Int,
) : OrbitContainerHost<SplitTunnelUiState, SplitTunnelUiState, Nothing>, ViewModel() {

    override val container =
        orbitContainer<SplitTunnelUiState, Nothing>(
            SplitTunnelUiState(),
            buildSettings = { repeatOnSubscribedStopTimeout = 5000L },
        ) {
            val packagesFlow = packageRepository.installedPackages

            val tunnelsFlow = tunnelRepository.userTunnelsFlow

            val currentTunnelFlow =
                tunnelRepository.flow.map { list -> list.firstOrNull { it.id == tunnelId } }

            // Seed the app sets once, inside reduce. Later emissions must not replace them.
            combine(
                    combine(packagesFlow, tunnelsFlow, currentTunnelFlow) {
                        packages,
                        tunnels,
                        tunnel ->
                        Triple(packages, tunnels, tunnel)
                    },
                    combine(settingsRepository.flow, tunnelRepository.globalTunnelFlow) {
                        settings,
                        global ->
                        settings to global
                    },
                    tunnelCoordinator.backendStatus,
                ) { lists, settingsAndGlobal, status ->
                    Triple(lists, settingsAndGlobal, status)
                }
                .collect { [lists, settingsAndGlobal, status] ->
                    val [settings, globalTunnel] = settingsAndGlobal
                    reduce {
                        val [packages, tunnels, incoming] = lists
                        val tunnel = incoming ?: state.tunnel
                        val restart = needsRestart(tunnel, tunnels, settings, status)
                        val override = globalOverrideSummary(tunnel, settings, globalTunnel)
                        // Global split tunneling replaces both hop lists
                        val multihopApplies =
                            tunnel != null &&
                                !tunnel.isGlobalConfig &&
                                settings.tunnelMode == TunnelMode.VPN &&
                                !(settings.isGlobalSplitTunnelEnabled && globalTunnel != null)
                        val multihopEntry =
                            tunnel
                                ?.entryTunnelId
                                ?.takeIf { multihopApplies }
                                ?.let { id -> tunnels.firstOrNull { it.id == id } }
                        val entryFor =
                            if (multihopApplies) {
                                tunnels.filter { it.entryTunnelId == tunnel.id }.map { it.name }
                            } else {
                                emptyList()
                            }
                        if (!state.initialized && incoming != null) {
                            val config = incoming.getConfig()
                            val included = config.`interface`.allIncludedApps.toSet()
                            val excluded = config.`interface`.allExcludedApps.toSet()
                            state.copy(
                                initialized = true,
                                installedPackages = packages,
                                tunnels = tunnels.map { it.toSummary() },
                                tunnel = incoming,
                                isLoading = packages.isEmpty(),
                                activeBehavior = SplitBehavior.INCLUDE,
                                includedPackages = included,
                                excludedPackages = excluded,
                                needsRestart = restart,
                                globalOverride = override,
                                multihopEntry = multihopEntry,
                                entryFor = entryFor,
                            )
                        } else {
                            state.copy(
                                installedPackages = packages,
                                tunnels = tunnels.map { it.toSummary() },
                                tunnel = tunnel,
                                isLoading = packages.isEmpty() || !state.initialized,
                                needsRestart = restart,
                                globalOverride = override,
                                multihopEntry = multihopEntry,
                                entryFor = entryFor,
                            )
                        }
                    }
                }
        }

    private fun globalOverrideSummary(
        tunnel: TunnelConfig?,
        settings: GeneralSettings,
        global: TunnelConfig?,
    ): SplitAppListSummary? {
        if (tunnel == null || tunnel.isGlobalConfig) return null
        if (!settings.isGlobalSplitTunnelEnabled || global == null) return null
        val iface = global.getConfig().`interface`
        return splitAppListSummary(
            includedCount = iface.allIncludedApps.size,
            excludedCount = iface.allExcludedApps.size,
            emptyMeansAllTunneled = true,
        )
    }

    private fun needsRestart(
        tunnel: TunnelConfig?,
        tunnels: List<TunnelConfig>,
        settings: GeneralSettings,
        status: BackendStatus,
    ): Boolean {
        if (tunnel == null || settings.tunnelMode != TunnelMode.VPN) return false
        val activeIds = status.activeTunnels.keys
        // Only when this save changes the list a running VPN will use.
        return if (tunnel.isGlobalConfig) {
            settings.isGlobalSplitTunnelEnabled && activeIds.isNotEmpty()
        } else {
            !settings.isGlobalSplitTunnelEnabled &&
                (tunnel.id in activeIds ||
                    runningExitsOf(tunnel.id, tunnels, activeIds).isNotEmpty())
        }
    }

    // Running multihop tunnels that use this one as their entry, and so its bypassed apps
    private fun runningExitsOf(id: Int, tunnels: List<TunnelConfig>, activeIds: Set<Int>) =
        tunnels.filter { (val id1 = id, val entryTunnelId) ->
            entryTunnelId == id && id1 in activeIds
        }

    suspend fun postSideEffect(globalSideEffect: GlobalSideEffect) {
        globalEffectRepository.post(globalSideEffect)
    }

    fun save(restart: Boolean = false) = intent {
        (val tunnel1 = tunnel, val activeBehavior, val includedPackages, val excludedPackages) =
            state
        val tunnel = tunnel1 ?: return@intent
        val config = tunnel.getConfig()
        val editableConfig = EditableConfig.from(config)
        val editableInterface = EditableInterface.from(config.`interface`)
        val [included, excluded] =
            when (activeBehavior) {
                SplitBehavior.ALL -> emptySet<String>() to emptySet()
                SplitBehavior.INCLUDE -> includedPackages to emptySet()
                SplitBehavior.EXCLUDE -> emptySet<String>() to excludedPackages
            }
        val updatedInterface =
            editableInterface.copy(
                includedApplications = included,
                excludedApplications = excluded,
            )
        val updatedProxyConfig = editableConfig.copy(`interface` = updatedInterface)
        val updatedConfig = updatedProxyConfig.buildConfig()
        val updatedTunnel =
            tunnel.copy(quickConfig = updatedConfig.withName(tunnel.name).asQuickString())
        tunnelRepository.save(updatedTunnel)
        if (restart) {
            if (updatedTunnel.isGlobalConfig) {
                tunnelCoordinator.restartActiveTunnels()
            } else {
                val activeIds = tunnelCoordinator.backendStatus.value.activeTunnels.keys
                if (updatedTunnel.id in activeIds) {
                    tunnelCoordinator.stopTunnel(updatedTunnel.id)
                    tunnelCoordinator.startTunnel(updatedTunnel)
                }
                runningExitsOf(updatedTunnel.id, tunnelRepository.getAll(), activeIds).forEach {
                    tunnelCoordinator.stopTunnel(it.id)
                    tunnelCoordinator.startTunnel(it)
                }
            }
        }
        postSideEffect(
            GlobalSideEffect.Snackbar(
                StringValue.StringResource(R.string.config_changes_saved),
                ToastType.Success,
            ),
        )
        postSideEffect(GlobalSideEffect.PopBackStack)
    }

    fun togglePackage(pkg: String, enabled: Boolean) = intent {
        reduce {
            when (state.activeBehavior) {
                SplitBehavior.ALL -> state
                SplitBehavior.INCLUDE -> {
                    val updated =
                        state.includedPackages.toMutableSet().apply {
                            if (enabled) add(pkg) else remove(pkg)
                        }
                    state.copy(includedPackages = updated)
                }
                SplitBehavior.EXCLUDE -> {
                    val updated =
                        state.excludedPackages.toMutableSet().apply {
                            if (enabled) add(pkg) else remove(pkg)
                        }
                    state.copy(excludedPackages = updated)
                }
            }
        }
    }

    fun copyAppList(copy: (String) -> Unit) = intent {
        val packages = state.selectedPackages()
        if (packages.isEmpty()) return@intent
        copy(formatPackageNames(packages))
        postSideEffect(
            GlobalSideEffect.Snackbar(
                StringValue.PluralResource(R.plurals.apps_copied, packages.size, packages.size),
                ToastType.Success,
            ),
        )
    }

    fun pasteAppList(text: String?) = intent {
        if (state.activeBehavior == SplitBehavior.ALL) return@intent
        val pasted = parsePackageNames(text.orEmpty())
        if (pasted.isEmpty()) {
            postSideEffect(
                GlobalSideEffect.Snackbar(
                    StringValue.StringResource(R.string.no_app_ids_in_clipboard),
                    ToastType.Warning,
                ),
            )
            return@intent
        }
        val installed = state.installedPackages.mapTo(HashSet()) { it.packageName }
        // Android rejects a VPN app list with apps that aren't installed
        val [found, missing] = pasted.partition { it in installed }
        reduce {
            when (state.activeBehavior) {
                SplitBehavior.ALL -> state
                SplitBehavior.INCLUDE ->
                    state.copy(includedPackages = state.includedPackages + found)
                SplitBehavior.EXCLUDE ->
                    state.copy(excludedPackages = state.excludedPackages + found)
            }
        }
        val message =
            if (missing.isEmpty()) {
                StringValue.PluralResource(R.plurals.apps_pasted, found.size, found.size)
            } else {
                StringValue.PluralResource(
                    R.plurals.apps_pasted_some_missing,
                    found.size,
                    found.size,
                    missing.size,
                )
            }
        postSideEffect(
            GlobalSideEffect.Snackbar(
                message,
                if (found.isEmpty()) ToastType.Warning else ToastType.Success,
            ),
        )
    }

    fun applyCopySource(sourceId: Int) = intent {
        val tunnel = tunnelRepository.getById(sourceId) ?: return@intent

        val config = tunnel.getConfig()
        val included = config.`interface`.allIncludedApps.toSet()
        val excluded = config.`interface`.allExcludedApps.toSet()
        reduce {
            state.copy(
                activeBehavior = SplitBehavior.INCLUDE,
                includedPackages = included,
                excludedPackages = excluded,
            )
        }
    }
}
