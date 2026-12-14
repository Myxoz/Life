package com.myxoz.life.lifecore.settings

import android.app.Activity
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlin.time.Duration.Companion.milliseconds

class CompositionSettings(
    val settingsChecker: Permission.SettingsChecker,
    activity: Activity,
    serviceController: ServiceController
) {
    val localSettings = settingsChecker.store
    private val features = mutableMapOf<Feature, MutableStateFlow<Boolean>>()
    private val changeContext = Permission.SettingsChanger(
        settingsChecker.store,
        settingsChecker.context,
        settingsChecker.specificPermissionChecker,
        activity,
        serviceController
    )
    private val permissions = mutableMapOf<Permission, MutableStateFlow<Boolean>>()

    private val dependencies: Map<Permission, Set<Feature>> = Feature.entries
        .flatMap { feature -> feature.reliesOn.map { it to feature } }
        .groupingBy { it.first }
        .fold(emptySet()) { acc, (_, feature) -> acc + feature }

    fun has(feature: Feature): MutableStateFlow<Boolean> {
        val cachedFeature = features[feature]
        if(cachedFeature != null) return cachedFeature
        val stored = settingsChecker.store.get(feature.storedSetting.key, false)
        return features.getOrPut(feature) { MutableStateFlow(stored) }
    }

    fun has(permission: Permission): MutableStateFlow<Boolean> {
        val cachedPermission = permissions[permission]
        if(cachedPermission != null) return cachedPermission
        return permissions.getOrPut(permission) {
            MutableStateFlow(permission.check(settingsChecker))
        }
    }

    fun hasAssured(feature: Feature) =
        has(feature).value && feature.enabledAssured(settingsChecker)

    fun hasAssured(permission: Permission) = permission.check(settingsChecker)

    fun set(feature: Feature, newVal: Boolean) {
        has(feature).update { newVal }
        settingsChecker.store.put(feature.storedSetting.key, newVal)
        if(newVal) feature.onEnable?.invoke(changeContext) else feature.onDisable?.invoke(changeContext)
    }

    suspend fun set(permission: Permission, newVal: Boolean) {
        if(newVal) {
            permission.onEnable(changeContext)
        } else {
            permission.onDisable(changeContext)
            Feature.entries.forEach {
                if(permission in it.reliesOn) set(it, false)
            }
        }
        awaitForValue(permission, newVal) {
            has(permission).value = newVal
            permission.onEnabled?.invoke(changeContext)
        }
    }

    private fun getDependencies(permission: Permission) = dependencies[permission]

    fun permissionUnnecessary(permission: Permission): Flow<Boolean> {
        val deps = getDependencies(permission)
        if(deps.isNullOrEmpty()) return flowOf(true)
        return combine(deps.map { has(it) }) { featuresEnabled ->
            featuresEnabled.none { it }
        }
    }

    private suspend fun awaitForValue(permission: Permission, expect: Boolean, onSuccess: ()-> Unit){
        while (true) {
            if (permission.check(settingsChecker) == expect){
                onSuccess()
                break
            }
            delay(200.milliseconds)
        }
    }
}