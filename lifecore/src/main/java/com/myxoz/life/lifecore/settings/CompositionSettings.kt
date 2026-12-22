package com.myxoz.life.lifecore.settings

import android.app.Activity
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlin.time.Duration.Companion.milliseconds

class CompositionSettings(
    val settingsChecker: Permission.SettingsChecker,
    activity: Activity,
    serviceController: ServiceController
) {
    val localSettings = settingsChecker.store
    private val changeContext = Permission.SettingsChanger(
        settingsChecker.store,
        settingsChecker.context,
        settingsChecker.specificPermissionChecker,
        activity,
        serviceController
    )
    private val permissionFlows: Map<Permission, MutableStateFlow<Boolean>> = Permission.entries.associateWith {
        MutableStateFlow(it.check(settingsChecker))
    }

    private val featureFlows: Map<Feature, MutableStateFlow<Boolean>> = Feature.entries.associateWith {
        settingsChecker.store.getAsWritableMutableState(it.storedSetting.key, false)
    }

    private val permissionUnnecessaryFlows: Map<Permission, Flow<Boolean>> = Permission.entries.associateWith { permission ->
        val deps = Feature.entries.filter { permission in it.reliesOn }
        if(deps.isEmpty())
            flowOf(true)
        else
            combine(deps.map { has(it) }) { featuresEnabled ->
                featuresEnabled.none { it }
            }
    }

    private val featureEnableableFlows: Map<Feature, Flow<Boolean>> = Feature.entries.associateWith { feature ->
        val deps = feature.reliesOn
        if(deps.isEmpty())
            flowOf(true)
        else
            combine(deps.map { has(it) }) { permissionsEnabled ->
                permissionsEnabled.all { it }
            }
    }

    fun has(feature: Feature): StateFlow<Boolean> =
        featureFlows[feature] ?: error("Every feature should have a flow at initialization")

    fun hasAssured(feature: Feature) =
        has(feature).value && feature.enabledAssured(settingsChecker)

    fun set(feature: Feature, newVal: Boolean) {
        featureFlows[feature]?.value = newVal
        if(newVal) feature.onEnable?.invoke(changeContext) else feature.onDisable?.invoke(changeContext)
    }

    fun isEnableable(feature: Feature) =
        featureEnableableFlows[feature] ?: error("Every feature should hava an enablable initializiation")


    fun has(permission: Permission): StateFlow<Boolean> =
        permissionFlows[permission] ?: error("Every permission should have a flow at initialization")

    fun hasAssured(permission: Permission) =
        permission.check(settingsChecker)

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
            permissionFlows[permission]?.value = newVal
            permission.onEnabled?.invoke(changeContext)
        }
    }

    fun isUnnecessary(feature: Permission) =
        permissionUnnecessaryFlows[feature] ?: error("Every permission should hava an unnecessary initializiation")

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