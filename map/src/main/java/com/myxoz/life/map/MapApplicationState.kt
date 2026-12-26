package com.myxoz.life.map

import android.annotation.SuppressLint
import android.content.Context
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mapbox.geojson.Point
import com.mapbox.maps.CameraOptions
import com.mapbox.maps.CameraState
import com.mapbox.maps.extension.compose.animation.viewport.MapViewportState
import com.myxoz.life.core.def
import com.myxoz.life.core.nullIfEmpty
import com.myxoz.life.lifecore.flows.subscribeToColdFlow
import com.myxoz.life.lifeui.navresultregistry.NavResultRegistry
import com.myxoz.life.map.MapDisplayState.EditingLocation.Companion.coordsToTuple
import com.myxoz.life.map.components.ThreeStateBottomSheetState
import com.myxoz.life.storage.api.syncables.LocationSyncable
import com.myxoz.life.storage.dbwrapper.state.KeyValueStore
import com.myxoz.life.storage.dbwrapper.state.KeyValueStore.StoreScope.Companion.edit
import com.myxoz.life.storage.interfaces.LocationInterface
import com.myxoz.life.storage.stored.MapStored
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.sin

class MapApplicationState(
    private val locationInterface: LocationInterface,
    private val localSettings: KeyValueStore,
    private val navResultRegistry: NavResultRegistry,
    @SuppressLint("StaticFieldLeak") private val context: Context
): ViewModel() {
    internal val sheetState = ThreeStateBottomSheetState(ThreeStateBottomSheetState.SheetValue.Partial)
    internal val allLocations = locationInterface.getAllLocations().map{
        it.map{ MapDisplayState.DisplayedLifeLocation(it) }
    }
        .subscribeToColdFlow(viewModelScope, listOf())

    private val stack = MutableStateFlow<List<MapDisplayState>>(listOf(MapDisplayState.SearchPage(null)))
    internal val state = stack.map(List<MapDisplayState>::last).subscribeToColdFlow(viewModelScope, MapDisplayState.SearchPage(null))
    internal fun popStack() {
        stack.update {
            if(it.size > 1) it.dropLast(1) else it
        }
    }
    val selectLocationCallback = navResultRegistry.consume<Long>()
    internal fun pushToStack(item: MapDisplayState) {
        if(item is MapDisplayState.DisplayedLifeLocation) selectLocationCallback?.callback(item.id)
        stack.update { it + item }
    }
    internal var keepUpdatedJob: Job? = null
    internal fun keepUpdatedIfNeeded(newStackItem: MapDisplayState){
        keepUpdatedJob?.cancel()
        if(newStackItem is MapNeedsUpdates) {
             keepUpdatedJob = viewModelScope.launch {
                newStackItem.keepUpdated(locationInterface)
            }
        }
    }
    internal fun updateLastStackItem(item: MapDisplayState){
        if(item is MapDisplayState.DisplayedLifeLocation) selectLocationCallback?.callback(item.id)
        stack.update {
            val isPopable = it.size > 1
            if(isPopable) it.toMutableList().apply { set(size-1, item) } else it
        }
    }

    internal val cameraOptions: MapViewportState by lazy {
        MapViewportState().apply {
            setCameraOptions {
                zoom(localSettings.get(MapStored.Zoom.key, 10.0))
                center(Point.fromLngLat(
                    localSettings.get(MapStored.MapCenterLong.key, 9.9872),
                    localSettings.get(MapStored.MapCenterLat.key, 53.5488)
                ))
                pitch(localSettings.get(MapStored.MapPitch.key, 10.0))
                bearing(localSettings.get(MapStored.MapPitch.key, 10.0))
            }
        }
    }
    internal fun saveCameraPosition(state: CameraState) {
        localSettings.edit {
            set(MapStored.Zoom.key, state.zoom)
            set(MapStored.MapCenterLong.key, state.center.longitude())
            set(MapStored.MapCenterLat.key, state.center.latitude())
            set(MapStored.MapPitch.key, state.pitch)
            set(MapStored.MapBearing.key, state.bearing)
        }
    }
    internal var pendingMapState: CameraOptions? = null
    fun focusLocation(location: LocationSyncable) {
        pushToStack(MapDisplayState.DisplayedLifeLocation(location))

        val targetMetersOnScreen = 2 * location.radiusM.takeIf { it != 0 }.def(10) / .002f
        val metersPerPixel = targetMetersOnScreen / getScreenWidthSynchronously()
        val lat = location.lat
        val longitude = location.longitude
        val zoom = ln(EARTH_R * cos(Math.toRadians(lat)) / metersPerPixel) / ln(2.0)
        println("Trying to focus: $lat, $longitude")
        val shouldCameraState = CameraOptions.Builder().apply {
            center(Point.fromLngLat(longitude, lat))
            zoom(zoom.coerceIn(0.0, 22.0))
            bearing(0.0)
            pitch(0.0)
        }.build()
        if(cameraOptions.cameraState != null)
            pendingMapState = shouldCameraState
        else
            cameraOptions.setCameraOptions(shouldCameraState)
    }

    internal suspend fun animateSelectLocation(location: LocationDisplayable, newComposition: Boolean = false) {
        val stackItem = location as? MapDisplayState.DisplayedLifeLocation ?: location as? MapDisplayState.ResolvedLocation
        if(stackItem != null) pushToStack(stackItem)

        val targetMetersOnScreen = 2 * location.radiusM.takeIf { it != 0 }.def(10) / .002f
        val metersPerPixel = targetMetersOnScreen / getScreenWidthSynchronously()
        val lat = location.lat ?: return
        val longitude = location.longitude  ?: return
        val zoom = ln(EARTH_R * cos(Math.toRadians(lat)) / metersPerPixel) / ln(2.0)
        snapshotFlow { cameraOptions.cameraState }
            .filterNotNull()
            .let { if(newComposition) it.drop(1) else it }
            .first()
        cameraOptions.flyTo(
            cameraOptions = CameraOptions.Builder()
                .center(Point.fromLngLat(longitude, lat))
                .zoom(zoom.coerceIn(0.0, 22.0))
                .bearing(0.0)
                .pitch(0.0)
                .build()
        )
    }
    internal fun getScreenWidthSynchronously(): Float =
        context.resources.displayMetrics.widthPixels.toFloat()
    internal suspend fun queryByCoordinate(lat: Double, long: Double, cached: List<LocationSyncable>?) =
        locationInterface.queryByCoordinate(lat, long, cached)
    internal suspend fun saveAndStage(location: LocationSyncable) = locationInterface.updateAndStage(location)
    internal suspend fun saveEdited(location: MapDisplayState.EditingLocation): String? {
        val cityCountryMix = location.cityCountryInput.split(",")
        if(cityCountryMix.size !in 1..2) return "Stadt, Land sollte genau ein Komma enthalten"
        val (coords, returnString) = coordsToTuple(location.coordsField)
        if(coords == null) return returnString
        val (lat, longitude) = coords
        val location = locationInterface.mergeLocation(
            location.basedOn,
            location.displayName.nullIfEmpty() ?: return "Gib einen Name ein",
            longitude,
            lat,
            location.radiusMField.toIntOrNull()?.takeIf { it != 0 } ?: return "Gib ein Zahl > 0 als Radius ein z.B. 10",
            location.ssid.nullIfEmpty(),
            location.streetField.nullIfEmpty(),
            location.numberField.nullIfEmpty(),
            if(cityCountryMix.size == 2) cityCountryMix[0].trim() else null,
            cityCountryMix[if(cityCountryMix.size == 1) 0 else 1].trim(),
        )
        popStack()
        saveAndStage(location)
        updateLastStackItem(MapDisplayState.DisplayedLifeLocation(location))
        return null
    }
    internal suspend fun clickedOn(point: Point) {
        val currentStackItem = state.value
        val asEditing = currentStackItem as? MapDisplayState.EditingLocation
        if(asEditing != null) return asEditing.handleMapClick(point.latitude(), point.longitude())
        val lifeLocation = queryByCoordinate(point.latitude(), point.longitude(), allLocations.value.map { it.location })
        val update = currentStackItem is MapDisplayState.PinNotResolved || currentStackItem is MapDisplayState.ResolvedLocation
        val newStackItem = if(lifeLocation != null)
            MapDisplayState.DisplayedLifeLocation(lifeLocation)
        else
            MapDisplayState.PinNotResolved(point.latitude(), point.longitude())
        if(update) updateLastStackItem(newStackItem) else pushToStack(newStackItem)
    }

    internal suspend fun loadSearchResults(query: String): List<MapDisplayState.ResolvedLocation>? {
        if(query.isBlank()) return null
        return MapBoxAPI.getLocationListFromAPIResponse(MapBoxAPI.forwardGeocode(context, query) ?: return null)
    }

    init {
        viewModelScope.launch {
            state.collect {
                keepUpdatedIfNeeded(it)
            }
        }
    }


    internal companion object {
        const val EARTH_R = 6_371_000.0 // meters
        fun circleRing(
            centerLon: Double,
            centerLat: Double,
            radiusM: Double,
            steps: Int = 20
        ): List<Point> {
            val fi1 = Math.toRadians(centerLat)
            val lamda1 = Math.toRadians(centerLon)
            val s = radiusM / EARTH_R

            val ring = ArrayList<Point>(steps + 1)

            for (i in 0 until steps) {
                val theta = 2.0 * Math.PI * i / steps // bearing in radians

                val sinfi2 = sin(fi1) * cos(s) +
                        cos(fi1) * sin(s) * cos(theta)
                val fi2 = asin(sinfi2)

                val y = sin(theta) * sin(s) * cos(fi1)
                val x = cos(s) - sin(fi1) * sin(fi2)
                val lambda2 = lamda1 + atan2(y, x)

                ring += Point.fromLngLat(Math.toDegrees(lambda2), Math.toDegrees(fi2))
            }

            ring += ring.first() // close ring
            return ring
        }
    }
}