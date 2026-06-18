package com.example

import android.annotation.SuppressLint
import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.BusRoute
import com.example.data.AppLanguage
import com.example.data.Translations
import com.example.ui.components.AppIcons
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.AppScreen
import com.example.viewmodel.TransitViewModel
import kotlinx.coroutines.launch
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.tileprovider.tilesource.OnlineTileSourceBase
import org.osmdroid.util.MapTileIndex
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainApp()
            }
        }
    }
}

@Composable
fun MainApp(viewModel: TransitViewModel = viewModel()) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val appLanguage by viewModel.appLanguage.collectAsState()
    val context = LocalContext.current

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            BottomNavBar(
                currentScreen = currentScreen,
                onTabSelected = { screen -> viewModel.navigateTo(screen) },
                language = appLanguage
            )
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0) // Disable automatic top/bottom safe drawing insets propagation so we can draw edge-to-edge
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF3F4F9)) // Matching BackgroundLight
                .padding(bottom = innerPadding.calculateBottomPadding()) // only apply bottom padding to accommodate bottomBar
        ) {
            LanguageChooserBar(
                selectedLang = appLanguage,
                onLangSelected = { viewModel.setLanguage(it) }
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (currentScreen) {
                    AppScreen.MAP -> MapScreen(viewModel = viewModel)
                    AppScreen.ROUTES -> RoutesScreen(viewModel = viewModel)
                    AppScreen.CHAT -> ChatScreen(viewModel = viewModel)
                    AppScreen.ADMIN -> AdminScreen(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun LanguageChooserBar(
    selectedLang: AppLanguage,
    onLangSelected: (AppLanguage) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color(0xFF2140C1),
        shadowElevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF2140C1), // Premium Royal Indigo/Blue
                            Color(0xFF4F46E5)  // Indigo secondary
                        )
                    )
                )
                .statusBarsPadding() // Flows beautifully under the system status bar
                .padding(top = 10.dp, bottom = 12.dp, start = 16.dp, end = 16.dp)
        ) {
            // App branding header section
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(Color.White.copy(alpha = 0.20f), CircleShape)
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Place,
                            contentDescription = "Map Location",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "AvtoJonelis",
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            color = Color.White
                        )
                        Text(
                            text = when (selectedLang) {
                                AppLanguage.UZ -> "No'kis jamoat transporti"
                                AppLanguage.RU -> "Общественный транспорт Нукуса"
                                AppLanguage.QQ -> "No'kis ja'ma'at transportı"
                                AppLanguage.EN -> "Nukus Public Transit Guide"
                            },
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }

                // Decorative online indicator indicator
                Box(
                    modifier = Modifier
                        .background(Color.White.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(Color(0xFF10B981), CircleShape)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "LIVE",
                            fontSize = 8.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Subtitle indicating language selection
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = when (selectedLang) {
                        AppLanguage.UZ -> "Til:"
                        AppLanguage.RU -> "Язык:"
                        AppLanguage.QQ -> "Til:"
                        AppLanguage.EN -> "Language:"
                    },
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White.copy(alpha = 0.90f)
                )
            }

            // Language Selector Horizontal Carousel with Premium Toggle Pill Styling
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppLanguage.values().forEach { lang ->
                    val isSelected = selectedLang == lang
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isSelected) Color.White else Color.White.copy(alpha = 0.12f)
                            )
                            .border(
                                width = 1.dp,
                                color = if (isSelected) Color.White else Color.White.copy(alpha = 0.25f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { onLangSelected(lang) }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = when (lang) {
                                AppLanguage.UZ -> "🇺🇿  O'zbek"
                                AppLanguage.RU -> "🇷🇺  Русский"
                                AppLanguage.QQ -> "🇺🇿  Qaraqalpaq"
                                AppLanguage.EN -> "🇬🇧  English"
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isSelected) Color(0xFF2140C1) else Color.White
                        )
                    }
                }
            }
        }
    }
}

enum class MapType {
    VECTOR, SATELLITE, HYBRID, TERRAIN
}

val GoogleSatelliteTileSource = object : OnlineTileSourceBase(
    "GoogleSatellite",
    1, 20, 256, ".png",
    arrayOf(
        "https://mt0.google.com/vt/lyrs=s&",
        "https://mt1.google.com/vt/lyrs=s&",
        "https://mt2.google.com/vt/lyrs=s&",
        "https://mt3.google.com/vt/lyrs=s&"
    )
) {
    override fun getTileURLString(pMapTileIndex: Long): String {
        val x = MapTileIndex.getX(pMapTileIndex)
        val y = MapTileIndex.getY(pMapTileIndex)
        val z = MapTileIndex.getZoom(pMapTileIndex)
        return baseUrl + "x=" + x + "&y=" + y + "&z=" + z
    }
}

val GoogleHybridTileSource = object : OnlineTileSourceBase(
    "GoogleHybrid",
    1, 20, 256, ".png",
    arrayOf(
        "https://mt0.google.com/vt/lyrs=y&",
        "https://mt1.google.com/vt/lyrs=y&",
        "https://mt2.google.com/vt/lyrs=y&",
        "https://mt3.google.com/vt/lyrs=y&"
    )
) {
    override fun getTileURLString(pMapTileIndex: Long): String {
        val x = MapTileIndex.getX(pMapTileIndex)
        val y = MapTileIndex.getY(pMapTileIndex)
        val z = MapTileIndex.getZoom(pMapTileIndex)
        return baseUrl + "x=" + x + "&y=" + y + "&z=" + z
    }
}

val GoogleTerrainTileSource = object : OnlineTileSourceBase(
    "GoogleTerrain",
    1, 20, 256, ".png",
    arrayOf(
        "https://mt0.google.com/vt/lyrs=p&",
        "https://mt1.google.com/vt/lyrs=p&",
        "https://mt2.google.com/vt/lyrs=p&",
        "https://mt3.google.com/vt/lyrs=p&"
    )
) {
    override fun getTileURLString(pMapTileIndex: Long): String {
        val x = MapTileIndex.getX(pMapTileIndex)
        val y = MapTileIndex.getY(pMapTileIndex)
        val z = MapTileIndex.getZoom(pMapTileIndex)
        return baseUrl + "x=" + x + "&y=" + y + "&z=" + z
    }
}

@Composable
fun MapScreen(viewModel: TransitViewModel) {
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    var mapRef by remember { mutableStateOf<MapView?>(null) }
    
    val selectedRoute by viewModel.selectedRouteForMap.collectAsState()
    val userLat by viewModel.userLatitude.collectAsState()
    val userLng by viewModel.userLongitude.collectAsState()
    val userAddr by viewModel.userAddress.collectAsState()
    val nearbyRoutesList by viewModel.nearbyRoutes.collectAsState()
    val allRoutesList by viewModel.allRoutes.collectAsState()
    val appLanguage by viewModel.appLanguage.collectAsState()

    var showLocationSelector by remember { mutableStateOf(false) }
    var locationSearchQuery by remember { mutableStateOf("") }
    var selectedMapType by remember { mutableStateOf(MapType.VECTOR) }

    // Initialize osmdroid user agent in compose lifecycle
    LaunchedEffect(Unit) {
        Configuration.getInstance().userAgentValue = context.packageName
    }

    // Sync selected route and user location markers onto MapView natively
    LaunchedEffect(selectedRoute, userLat, userLng, userAddr, mapRef) {
        val map = mapRef ?: return@LaunchedEffect
        map.overlays.clear()

        // 1. Draw User Location Marker
        if (userLat != null && userLng != null) {
            val userPoint = GeoPoint(userLat!!, userLng!!)
            val marker = Marker(map).apply {
                position = userPoint
                title = userAddr ?: "Siz turg'on joy"
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            }
            map.overlays.add(marker)
            map.controller.animateTo(userPoint)
            map.controller.setZoom(15.0)
        }

        // 2. Draw Selected Route Path and Stops
        selectedRoute?.let { route ->
            val coords = mutableListOf<GeoPoint>()
            val segments = route.coordinates.split(';')
            for (sec in segments) {
                val parts = sec.split(',')
                if (parts.size == 2) {
                    val lat = parts[0].toDoubleOrNull()
                    val lng = parts[1].toDoubleOrNull()
                    if (lat != null && lng != null) {
                        coords.add(GeoPoint(lat, lng))
                    }
                }
            }

            if (coords.isNotEmpty()) {
                // Draw Polyline
                val polyline = Polyline().apply {
                    setPoints(coords)
                    outlinePaint.color = android.graphics.Color.parseColor("#2563EB")
                    outlinePaint.strokeWidth = 8f
                }
                map.overlays.add(polyline)

                // Add Stop Markers
                val stopsList = route.stops.split(',')
                val density = context.resources.displayMetrics.density
                coords.forEachIndexed { index, point ->
                    val isStart = index == 0
                    val isEnd = index == coords.size - 1
                    val stopName = stopsList.getOrNull(index)?.trim() ?: "${route.number} bekat-${index + 1}"
                    
                    val marker = Marker(map).apply {
                        position = point
                        title = "${route.number}: $stopName"
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                        
                        // Custom circle icons: Start as green, End as red, intermediate as smaller blue
                        val markerColor = when {
                            isStart -> android.graphics.Color.parseColor("#22C55E") // green
                            isEnd -> android.graphics.Color.parseColor("#EF4444")   // red
                            else -> android.graphics.Color.parseColor("#3B82F6")    // blue
                        }
                        val markerSize = when {
                            isStart || isEnd -> 18 // larger for start/end
                            else -> 10             // simpler/smaller for intermediate
                        }
                        val sizePx = (markerSize * density).toInt()
                        val strokeWidthPx = (if (isStart || isEnd) 2 * density else 1 * density).toInt()
                        
                        icon = android.graphics.drawable.GradientDrawable().apply {
                            shape = android.graphics.drawable.GradientDrawable.OVAL
                            setColor(markerColor)
                            setStroke(strokeWidthPx, android.graphics.Color.WHITE)
                            setSize(sizePx, sizePx)
                        }
                    }
                    map.overlays.add(marker)
                }

                // If user simulated location is not set, center around route
                if (userLat == null) {
                    val centerLat = coords.map { it.latitude }.average()
                    val centerLng = coords.map { it.longitude }.average()
                    map.controller.animateTo(GeoPoint(centerLat, centerLng))
                    map.controller.setZoom(14.0)
                }
            }
        }

        // 3. Default Center Nukus City
        if (selectedRoute == null && (userLat == null || userLng == null)) {
            val nukus = GeoPoint(42.4602, 59.6173)
            map.controller.setZoom(13.0)
            map.controller.animateTo(nukus)
        }

        map.invalidate()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // 1. OpenStreetMap Leaflet Container (Native Osmdroid MapView)
        AndroidView(
            factory = { ctx ->
                MapView(ctx).apply {
                    val initialSource = when (selectedMapType) {
                        MapType.VECTOR -> TileSourceFactory.MAPNIK
                        MapType.SATELLITE -> GoogleSatelliteTileSource
                        MapType.HYBRID -> GoogleHybridTileSource
                        MapType.TERRAIN -> GoogleTerrainTileSource
                    }
                    setTileSource(initialSource)
                    setMultiTouchControls(true)
                    val defaultPoint = GeoPoint(42.4602, 59.6173)
                    controller.setZoom(13.0)
                    controller.setCenter(defaultPoint)
                    mapRef = this
                }
            },
            modifier = Modifier.fillMaxSize(),
            update = { map ->
                mapRef = map
                val activeSource = when (selectedMapType) {
                    MapType.VECTOR -> TileSourceFactory.MAPNIK
                    MapType.SATELLITE -> GoogleSatelliteTileSource
                    MapType.HYBRID -> GoogleHybridTileSource
                    MapType.TERRAIN -> GoogleTerrainTileSource
                }
                if (map.tileProvider.tileSource != activeSource) {
                    map.setTileSource(activeSource)
                }
            }
        )

        // 2. Glassmorphism Top Header
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(6.dp, RoundedCornerShape(6.dp))
                    .border(
                        1.dp,
                        Color.White.copy(alpha = 0.5f),
                        RoundedCornerShape(6.dp)
                    )
                    .background(Color.White.copy(alpha = 0.85f))
                    .clip(RoundedCornerShape(6.dp))
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Logo Icon with Blue sphere
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(
                                color = Color(0xFF2563EB),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "A",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "AvtoJonelis".uppercase(),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF64748B),
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = if (userAddr != null) "${Translations.getString("current_loc", appLanguage)}$userAddr" else Translations.getString("where_to", appLanguage),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF0F172A),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color(0xFFEEF2F6), CircleShape)
                            .clip(CircleShape)
                            .clickable { showLocationSelector = true }
                            .testTag("search_location_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = Translations.getString("search_hint", appLanguage),
                            tint = Color(0xFF475569),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Map Type Selector Group of Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val mapTypes = listOf(
                    MapType.VECTOR,
                    MapType.SATELLITE,
                    MapType.HYBRID,
                    MapType.TERRAIN
                )

                mapTypes.forEach { type ->
                    val isSelected = selectedMapType == type
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(
                                if (isSelected) Color(0xFF2563EB) else Color.White.copy(alpha = 0.90f)
                            )
                            .border(
                                width = 1.dp,
                                color = if (isSelected) Color(0xFF1D4ED8) else Color(0xFFCBD5E1),
                                shape = RoundedCornerShape(6.dp)
                            )
                            .clickable { selectedMapType = type }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = when (appLanguage) {
                                AppLanguage.UZ -> when (type) {
                                    MapType.VECTOR -> "🗺️ Standart"
                                    MapType.SATELLITE -> "🛰️ Yo'ldosh"
                                    MapType.HYBRID -> "🏷️ Gibrid"
                                    MapType.TERRAIN -> "⛰️ Topografik"
                                }
                                AppLanguage.QQ -> when (type) {
                                    MapType.VECTOR -> "🗺️ Standart"
                                    MapType.SATELLITE -> "🛰️ Yo'ldosh"
                                    MapType.HYBRID -> "🏷️ Gibrid"
                                    MapType.TERRAIN -> "⛰️ Topografik"
                                }
                                AppLanguage.RU -> when (type) {
                                    MapType.VECTOR -> "🗺️ Схема"
                                    MapType.SATELLITE -> "🛰️ Спутник"
                                    MapType.HYBRID -> "🏷️ Гибрид"
                                    MapType.TERRAIN -> "⛰️ Рельеф"
                                }
                                AppLanguage.EN -> when (type) {
                                    MapType.VECTOR -> "🗺️ Standard"
                                    MapType.SATELLITE -> "🛰️ Satellite"
                                    MapType.HYBRID -> "🏷️ Hybrid"
                                    MapType.TERRAIN -> "⛰️ Terrain"
                                }
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else Color(0xFF334155)
                        )
                    }
                }
            }
        }

        // 3. User Location Action Overlay (Float Menu)
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 16.dp),
            horizontalAlignment = Alignment.End
        ) {
            // Locate Button
            FloatingActionButton(
                onClick = {
                    // Instantly simulate user location at Nukus Center (Eski Bozor / Kalliyeva)
                    viewModel.simulateUserLocation(
                        42.4582,
                        59.6062,
                        "Eski Bozor (Markaz)"
                    )
                },
                containerColor = Color.White,
                contentColor = Color(0xFF2563EB),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier
                    .size(54.dp)
                    .border(
                        1.dp,
                        Color.White.copy(alpha = 0.5f),
                        RoundedCornerShape(6.dp)
                    )
                    .shadow(4.dp, RoundedCornerShape(6.dp))
                    .testTag("locate_gps_button")
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = Translations.getString("current_loc", appLanguage),
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Clear Map
            if (selectedRoute != null || userLat != null) {
                FloatingActionButton(
                    onClick = {
                        viewModel.clearUserLocation()
                        viewModel.selectRouteForMap(null)
                    },
                    containerColor = Color.White,
                    contentColor = Color(0xFFEF4444),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .size(54.dp)
                        .border(
                            1.dp,
                            Color.White.copy(alpha = 0.5f),
                            RoundedCornerShape(6.dp)
                        )
                        .shadow(4.dp, RoundedCornerShape(6.dp))
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = Translations.getString("clear_map", appLanguage),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        // 4. Glassmorphism Bottom Overlays (Route details / Nearby GPS routes)
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // If a route is highlighted on map
                selectedRoute?.let { route ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(12.dp, RoundedCornerShape(6.dp))
                            .border(
                                1.dp,
                                Color.White.copy(alpha = 0.5f),
                                RoundedCornerShape(6.dp)
                            )
                            .background(Color.White.copy(alpha = 0.88f))
                            .clip(RoundedCornerShape(6.dp))
                            .padding(16.dp)
                    ) {
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Start
                            ) {
                                Box(
                                    modifier = Modifier
                                        .background(Color(0xFF2563EB).copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = route.number,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF2563EB),
                                        fontSize = 14.sp
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = Translations.getString("active_route", appLanguage),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF10B981)
                                )
                                Spacer(modifier = Modifier.weight(1f))
                                IconButton(onClick = { viewModel.selectRouteForMap(null) }) {
                                    Icon(Icons.Default.Close, Translations.getString("close", appLanguage), tint = Color.Gray, modifier = Modifier.size(16.dp))
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "${route.routeFrom} ➔ ${route.routeTo}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = Color(0xFF0F172A)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${Translations.getString("stops_transit", appLanguage)}: ${route.stops}",
                                fontSize = 12.sp,
                                color = Color(0xFF475569),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${Translations.getString("time", appLanguage)}: ${route.timeInterval} | ${Translations.getString("price", appLanguage)}: ${route.price}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF64748B)
                                )
                            }
                        }
                    }
                }

                // If user simulated GPS location, show passing routes
                if (userLat != null && userLng != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(12.dp, RoundedCornerShape(6.dp))
                            .border(
                                1.dp,
                                Color.White.copy(alpha = 0.5f),
                                RoundedCornerShape(6.dp)
                            )
                            .background(Color.White.copy(alpha = 0.9f))
                            .clip(RoundedCornerShape(6.dp))
                            .padding(16.dp)
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = "GPS",
                                    tint = Color(0xFF10B981),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = Translations.getString("nearby_transport", appLanguage),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = Color(0xFF0F172A)
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            if (nearbyRoutesList.isEmpty()) {
                                Text(
                                    text = Translations.getString("no_nearby_transport", appLanguage),
                                    fontSize = 12.sp,
                                    color = Color.Gray,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                            } else {
                                LazyColumn(
                                    modifier = Modifier.heightIn(max = 100.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    items(nearbyRoutesList) { route ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable { viewModel.selectRouteForMap(route) }
                                                .background(
                                                    if (selectedRoute?.id == route.id) Color(0xFF2563EB).copy(
                                                        alpha = 0.08f
                                                    ) else Color.Transparent
                                                )
                                                .padding(6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .background(
                                                        Color(0xFF3B82F6).copy(alpha = 0.15f),
                                                        RoundedCornerShape(4.dp)
                                                    )
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = route.number,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF3B82F6),
                                                    fontSize = 11.sp
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "${route.routeFrom} ➔ ${route.routeTo}",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = Color(0xFF334155),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Icon(
                                                imageVector = Icons.Default.PlayArrow,
                                                contentDescription = "Highlight",
                                                tint = Color(0xFF2563EB),
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // AI Inline Helper Floating Bubble
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(12.dp, RoundedCornerShape(6.dp))
                        .border(
                            1.dp,
                            Color.White.copy(alpha = 0.4f),
                            RoundedCornerShape(6.dp)
                        )
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.85f),
                                    Color(0xFFEEF2F6).copy(alpha = 0.85f)
                                )
                            )
                        )
                        .clip(RoundedCornerShape(6.dp))
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(
                                    brush = Brush.linearGradient(
                                        colors = listOf(Color(0xFF6366F1), Color(0xFFA855F7))
                                    ),
                                    shape = RoundedCornerShape(10.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = "AI Assistant",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                              )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = Translations.getString("ai_helper_title", appLanguage),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF4F46E5)
                            )
                            Text(
                                text = Translations.getString("ai_helper_desc", appLanguage),
                                fontSize = 11.sp,
                                color = Color(0xFF475569),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Button(
                            onClick = { viewModel.navigateTo(AppScreen.CHAT) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF0F172A),
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(text = Translations.getString("chat_btn", appLanguage), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Qidirish bo'limi dialogi (Landmarks & Custom Location Search Modal)
        if (showLocationSelector) {
            AlertDialog(
                onDismissRequest = { showLocationSelector = false },
                title = {
                    Text(
                        text = Translations.getString("gps_select_title", appLanguage),
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A),
                        fontSize = 18.sp
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = locationSearchQuery,
                            onValueChange = { locationSearchQuery = it },
                            textStyle = androidx.compose.ui.text.TextStyle(color = Color(0xFF0F172A)),
                            placeholder = { Text(Translations.getString("search_hint", appLanguage), color = Color(0xFF64748B)) },
                            modifier = Modifier.fillMaxWidth(),
                            leadingIcon = { Icon(Icons.Default.Search, null, tint = Color.Gray) },
                            maxLines = 1,
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color(0xFF0F172A),
                                unfocusedTextColor = Color(0xFF0F172A),
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White,
                                focusedBorderColor = Color(0xFF4F46E5),
                                unfocusedBorderColor = Color(0xFFCBD5E1)
                            )
                        )

                        Text(
                            text = Translations.getString("gps_presets", appLanguage),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF64748B)
                        )

                        val filteredLandmarks = viewModel.landmarks.filter {
                            it.name.contains(locationSearchQuery, ignoreCase = true) ||
                                    it.description.contains(locationSearchQuery, ignoreCase = true)
                        }

                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.heightIn(max = 240.dp)
                        ) {
                            items(filteredLandmarks) { item ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F5F9)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            viewModel.simulateUserLocation(
                                                item.lat,
                                                item.lng,
                                                item.name
                                            )
                                            showLocationSelector = false
                                        }
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = item.name,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = Color(0xFF1E293B)
                                        )
                                        Text(
                                            text = item.description,
                                            fontSize = 11.sp,
                                            color = Color(0xFF64748B)
                                        )
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showLocationSelector = false }) {
                        Text(Translations.getString("close", appLanguage))
                    }
                },
                shape = RoundedCornerShape(6.dp)
            )
        }
    }
}

@Composable
fun RoutesScreen(viewModel: TransitViewModel) {
    val allRoutesList by viewModel.allRoutes.collectAsState()
    val appLanguage by viewModel.appLanguage.collectAsState()
    var searchQuery by remember { mutableStateOf("") }

    val filteredRoutes = allRoutesList.filter { route ->
        route.number.contains(searchQuery, ignoreCase = true) ||
                route.stops.contains(searchQuery, ignoreCase = true) ||
                route.routeFrom.contains(searchQuery, ignoreCase = true) ||
                route.routeTo.contains(searchQuery, ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Search Banner bar
        Text(
            text = Translations.getString("transit_title", appLanguage),
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0F172A)
        )
        Text(
            text = Translations.getString("transit_desc", appLanguage),
            fontSize = 12.sp,
            color = Color(0xFF64748B)
        )

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text(Translations.getString("search_route_placeholder", appLanguage)) },
            modifier = Modifier.fillMaxWidth().testTag("route_search_input"),
            leadingIcon = { Icon(Icons.Default.Search, null, tint = Color.Gray) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color(0xFF0F172A),
                unfocusedTextColor = Color(0xFF0F172A),
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedBorderColor = Color(0xFF2563EB),
                unfocusedBorderColor = Color(0xFFCBD5E1)
            ),
            shape = RoundedCornerShape(16.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (filteredRoutes.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Empty",
                        tint = Color(0xFF94A3B8),
                        modifier = Modifier.size(54.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = Translations.getString("no_routes_found", appLanguage),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF64748B)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredRoutes) { route ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(4.dp, RoundedCornerShape(20.dp))
                            .border(
                                1.dp,
                                Color.White.copy(alpha = 0.5f),
                                RoundedCornerShape(20.dp)
                            ),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .background(Color(0xFF2563EB).copy(alpha = 0.12f), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = route.number,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF2563EB),
                                        fontSize = 14.sp
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "${route.routeFrom} ➔",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF334155)
                                    )
                                    Text(
                                        text = route.routeTo,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF334155)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "${Translations.getString("stops", appLanguage)}: ${route.stops}",
                                fontSize = 12.sp,
                                color = Color(0xFF475569),
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Divider(color = Color(0xFFF1F5F9))
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "${Translations.getString("time", appLanguage)}: ${route.timeInterval}",
                                        fontSize = 11.sp,
                                        color = Color(0xFF64748B)
                                    )
                                    Text(
                                        text = "${Translations.getString("price", appLanguage)}: ${route.price}",
                                        fontSize = 11.sp,
                                        color = Color(0xFF64748B),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Button(
                                    onClick = { viewModel.selectRouteForMap(route) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF2563EB)
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocationOn,
                                        contentDescription = "Map",
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(Translations.getString("view_on_map", appLanguage), fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ChatScreen(viewModel: TransitViewModel) {
    val messages by viewModel.chatHistory.collectAsState()
    val isLoading by viewModel.isChatLoading.collectAsState()
    val appLanguage by viewModel.appLanguage.collectAsState()
    val coroutineScope = rememberCoroutineScope()
    var messageText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    // Smooth scroll chat to bottom when messages list size changes
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    val quickPrompts = when (appLanguage) {
        AppLanguage.UZ -> listOf(
            "Vokzaldan Eski bozorga qanday boriladi?",
            "3-Yo'nalish qayerga boradi?",
            "Tariflar va narx qancha?",
            "Yordam ko'rsat"
        )
        AppLanguage.RU -> listOf(
            "Как добраться от вокзала до Старого базара?",
            "Куда идет 3-й маршрут?",
            "Сколько стоит проезд и какие тарифы?",
            "Помоги мне"
        )
        AppLanguage.QQ -> listOf(
            "Vokzaldan Eski bozorga qalay bariladi?",
            "3-Yo'nalish qayerge baradi?",
            "Tarifler ha'm baha qansha?",
            "Ja'rdem ko'rset"
        )
        AppLanguage.EN -> listOf(
            "How to get from the Railway Station to the Old Bazaar?",
            "Where does route 3 go?",
            "What are the fares and ticket prices?",
            "Help me"
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Chat Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xFF6366F1), Color(0xFFA855F7))
                        ),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = Translations.getString("ai_helper_title", appLanguage),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A)
                )
                Text(
                    text = Translations.getString("ai_helper_desc_long", appLanguage),
                    fontSize = 11.sp,
                    color = Color(0xFF64748B)
                )
            }
            IconButton(onClick = { viewModel.clearChatHistory() }) {
                Icon(Icons.Default.Delete, Translations.getString("clear_chat_desc", appLanguage), tint = Color.Gray)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Chat Bubble list
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFFF8FAFC))
                .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(24.dp))
        ) {
            if (messages.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = Translations.getString("greeting_title", appLanguage),
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Color(0xFF4F46E5),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = Translations.getString("greeting_desc", appLanguage),
                        fontSize = 12.sp,
                        color = Color(0xFF475569),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = Translations.getString("quick_questions", appLanguage),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF64748B)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    quickPrompts.forEach { prompt ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .clickable { viewModel.sendChatMessage(prompt) }
                                .testTag("quick_prompt_${prompt.take(5)}")
                        ) {
                            Text(
                                text = prompt,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF334155),
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize().padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(messages) { msg ->
                        val isUser = msg.isUser
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.85f)
                                    .wrapContentWidth(align = if (isUser) Alignment.End else Alignment.Start)
                                    .clip(
                                        RoundedCornerShape(
                                            topStart = 16.dp,
                                            topEnd = 16.dp,
                                            bottomStart = if (isUser) 16.dp else 2.dp,
                                            bottomEnd = if (isUser) 2.dp else 16.dp
                                        )
                                    )
                                    .background(
                                        if (isUser) Color(0xFF2563EB) else Color.White
                                    )
                                    .border(
                                        1.dp,
                                        if (isUser) Color.Transparent else Color(0xFFE2E8F0),
                                        RoundedCornerShape(
                                            topStart = 16.dp,
                                            topEnd = 16.dp,
                                            bottomStart = if (isUser) 16.dp else 2.dp,
                                            bottomEnd = if (isUser) 2.dp else 16.dp
                                        )
                                    )
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = msg.message,
                                    fontSize = 13.sp,
                                    color = if (isUser) Color.White else Color(0xFF1E293B)
                                )
                            }
                        }
                    }

                    if (isLoading) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(4.dp),
                                horizontalArrangement = Arrangement.Start,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = Color(0xFF4F46E5)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = Translations.getString("ai_thinking", appLanguage),
                                    fontSize = 11.sp,
                                    color = Color.Gray,
                                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Input Field Area
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = messageText,
                onValueChange = { messageText = it },
                textStyle = androidx.compose.ui.text.TextStyle(color = Color(0xFF1E293B)),
                placeholder = { Text(Translations.getString("ask_question_placeholder", appLanguage), color = Color(0xFF64748B)) },
                modifier = Modifier.weight(1f).testTag("chat_input_field"),
                shape = RoundedCornerShape(20.dp),
                maxLines = 3,
                singleLine = false,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color(0xFF1E293B),
                    unfocusedTextColor = Color(0xFF1E293B),
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = Color(0xFF4F46E5),
                    unfocusedBorderColor = Color(0xFFCBD5E1)
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = {
                    if (messageText.isNotBlank()) {
                        viewModel.sendChatMessage(messageText)
                        messageText = ""
                    }
                })
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = {
                    if (messageText.isNotBlank()) {
                        viewModel.sendChatMessage(messageText)
                        messageText = ""
                    }
                },
                modifier = Modifier
                    .size(48.dp)
                    .background(Color(0xFF4F46E5), CircleShape)
                    .testTag("chat_send_button"),
                colors = IconButtonDefaults.iconButtonColors(contentColor = Color.White)
            ) {
                Icon(Icons.Default.Send, contentDescription = Translations.getString("send", appLanguage), modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
fun AdminScreen(viewModel: TransitViewModel) {
    val isLoggedIn by viewModel.isAdminLoggedIn.collectAsState()
    val adminError by viewModel.adminError.collectAsState()
    val allRoutesList by viewModel.allRoutes.collectAsState()
    val appLanguage by viewModel.appLanguage.collectAsState()

    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    var showAddDialog by remember { mutableStateOf(false) }
    var editingRoute by remember { mutableStateOf<BusRoute?>(null) }

    // Forms
    var routeNumber by remember { mutableStateOf("") }
    var routeFrom by remember { mutableStateOf("") }
    var routeTo by remember { mutableStateOf("") }
    var routeStops by remember { mutableStateOf("") }
    var routeCoordinates by remember { mutableStateOf("") }
    var routeTimeInterval by remember { mutableStateOf("10 minut") }
    var routePrice by remember { mutableStateOf("2000 so'm") }

    if (!isLoggedIn) {
        // Render Login Frame
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(12.dp, RoundedCornerShape(24.dp))
                    .border(
                        1.dp,
                        Color.White.copy(alpha = 0.5f),
                        RoundedCornerShape(24.dp)
                    ),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .background(Color(0xFF2563EB).copy(alpha = 0.1f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = Color(0xFF2563EB),
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = Translations.getString("admin_login_title", appLanguage),
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Color(0xFF1E293B)
                    )
                    Text(
                        text = Translations.getString("admin_login_desc", appLanguage),
                        fontSize = 11.sp,
                        color = Color(0xFF475569)
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        label = { Text(Translations.getString("login_label", appLanguage)) },
                        modifier = Modifier.fillMaxWidth().testTag("admin_login_user"),
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Default.Person, null, tint = Color(0xFF2563EB)) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color(0xFF0F172A),
                            unfocusedTextColor = Color(0xFF0F172A),
                            focusedBorderColor = Color(0xFF2563EB),
                            unfocusedBorderColor = Color(0xFF94A3B8),
                            focusedLabelColor = Color(0xFF2563EB),
                            unfocusedLabelColor = Color(0xFF475569),
                            cursorColor = Color(0xFF2563EB)
                        ),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text(Translations.getString("password_label", appLanguage)) },
                        modifier = Modifier.fillMaxWidth().testTag("admin_login_pass"),
                        singleLine = true,
                        visualTransformation = if (passwordVisible) androidx.compose.ui.text.input.VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        leadingIcon = { Icon(Icons.Default.Lock, null, tint = Color(0xFF1E293B)) },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) AppIcons.Visibility else AppIcons.VisibilityOff,
                                    contentDescription = "Show/Hide password",
                                    tint = if (passwordVisible) Color(0xFF2563EB) else Color(0xFF64748B)
                                )
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color(0xFF0F172A),
                            unfocusedTextColor = Color(0xFF0F172A),
                            focusedBorderColor = Color(0xFF2563EB),
                            unfocusedBorderColor = Color(0xFF94A3B8),
                            focusedLabelColor = Color(0xFF2563EB),
                            unfocusedLabelColor = Color(0xFF475569),
                            cursorColor = Color(0xFF2563EB)
                        )
                    )

                    adminError?.let {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = Translations.getString("error_login", appLanguage),
                            color = Color.Red,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = {
                            viewModel.loginAdmin(username, password)
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_submit_login"),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = Translations.getString("confirm", appLanguage),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    } else {
        // Logged In Admin Dashboard Panel
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = Translations.getString("admin_panel_title", appLanguage),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )
                    Text(
                        text = Translations.getString("admin_panel_subtitle", appLanguage),
                        fontSize = 11.sp,
                        color = Color(0xFF10B981),
                        fontWeight = FontWeight.Bold
                    )
                }

                Button(
                    onClick = { viewModel.logoutAdmin() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(Translations.getString("logout", appLanguage), fontSize = 11.sp)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    editingRoute = null
                    routeNumber = ""
                    routeFrom = ""
                    routeTo = ""
                    routeStops = ""
                    routeCoordinates = ""
                    routeTimeInterval = "10 minut"
                    routePrice = "2000 so'm"
                    showAddDialog = true
                },
                modifier = Modifier.fillMaxWidth().testTag("admin_add_route_btn"),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Add, null)
                Spacer(modifier = Modifier.width(4.dp))
                Text(Translations.getString("add_new_route", appLanguage))
            }

            // Firebase Config Panel
            var showFirebaseConfig by remember { mutableStateOf(false) }
            val firebaseApiKey by viewModel.firebaseApiKey.collectAsState()
            val firebaseProjectId by viewModel.firebaseProjectId.collectAsState()
            val firebaseAppId by viewModel.firebaseAppId.collectAsState()
            val firebaseSyncEnabled by viewModel.firebaseSyncEnabled.collectAsState()
            val firebaseConnectionState by viewModel.firebaseConnectionState.collectAsState()

            var tempApiKey by remember(firebaseApiKey) { mutableStateOf(firebaseApiKey) }
            var tempProjectId by remember(firebaseProjectId) { mutableStateOf(firebaseProjectId) }
            var tempAppId by remember(firebaseAppId) { mutableStateOf(firebaseAppId) }
            var tempSyncEnabled by remember(firebaseSyncEnabled) { mutableStateOf(firebaseSyncEnabled) }

            Spacer(modifier = Modifier.height(10.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = null,
                                tint = Color(0xFFF59E0B),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Firebase Cloud Sinhronizator",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = Color(0xFF1E293B)
                            )
                        }

                        val (statusText, statusBg, statusColor) = when (firebaseConnectionState) {
                            "Connected" -> Triple("Ulandi", Color(0xFFDCFCE7), Color(0xFF16A34A))
                            "Failed" -> Triple("Xatolik", Color(0xFFFEE2E2), Color(0xFFDC2626))
                            else -> Triple("Ulanmagan", Color(0xFFF1F5F9), Color(0xFF64748B))
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .background(statusBg, RoundedCornerShape(6.dp))
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = statusText,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = statusColor
                                )
                            }
                            IconButton(
                                onClick = { showFirebaseConfig = !showFirebaseConfig },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = if (showFirebaseConfig) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = Color(0xFF64748B)
                                )
                            }
                        }
                    }

                    if (showFirebaseConfig) {
                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = tempProjectId,
                            onValueChange = { tempProjectId = it },
                            label = { Text("Firebase Project ID", fontSize = 11.sp) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            textStyle = androidx.compose.ui.text.TextStyle(fontSize = 13.sp, color = Color(0xFF334155)),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color(0xFF0F172A),
                                unfocusedTextColor = Color(0xFF0F172A),
                                focusedContainerColor = Color(0xFFF8FAFC),
                                unfocusedContainerColor = Color(0xFFF8FAFC),
                                focusedBorderColor = Color(0xFF2563EB),
                                unfocusedBorderColor = Color(0xFFCBD5E1)
                            )
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = tempApiKey,
                            onValueChange = { tempApiKey = it },
                            label = { Text("Web API Key (Web/Android API Key)", fontSize = 11.sp) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            textStyle = androidx.compose.ui.text.TextStyle(fontSize = 13.sp, color = Color(0xFF334155)),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color(0xFF0F172A),
                                unfocusedTextColor = Color(0xFF0F172A),
                                focusedContainerColor = Color(0xFFF8FAFC),
                                unfocusedContainerColor = Color(0xFFF8FAFC),
                                focusedBorderColor = Color(0xFF2563EB),
                                unfocusedBorderColor = Color(0xFFCBD5E1)
                            )
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = tempAppId,
                            onValueChange = { tempAppId = it },
                            label = { Text("Firebase Application ID", fontSize = 11.sp) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            textStyle = androidx.compose.ui.text.TextStyle(fontSize = 13.sp, color = Color(0xFF334155)),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color(0xFF0F172A),
                                unfocusedTextColor = Color(0xFF0F172A),
                                focusedContainerColor = Color(0xFFF8FAFC),
                                unfocusedContainerColor = Color(0xFFF8FAFC),
                                focusedBorderColor = Color(0xFF2563EB),
                                unfocusedBorderColor = Color(0xFFCBD5E1)
                            )
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Switch(
                                    checked = tempSyncEnabled,
                                    onCheckedChange = { tempSyncEnabled = it }
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Avto-Sinxronlash", fontSize = 12.sp, color = Color(0xFF475569), fontWeight = FontWeight.Medium)
                            }

                            Button(
                                onClick = {
                                    viewModel.updateFirebaseConfig(
                                        apiKey = tempApiKey,
                                        projectId = tempProjectId,
                                        appId = tempAppId,
                                        enabled = tempSyncEnabled
                                    )
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                                modifier = Modifier.height(38.dp)
                            ) {
                                Text("Ulash", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = Translations.getString("existing_routes", appLanguage),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF64748B)
            )

            Spacer(modifier = Modifier.height(6.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(allRoutesList) { route ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                1.dp,
                                Color(0xFFE2E8F0),
                                RoundedCornerShape(16.dp)
                            ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val badgeColor = when {
                                    route.number.contains("1") -> Color(0xFF2563EB) // Blue
                                    route.number.contains("5") -> Color(0xFF10B981) // Emerald
                                    route.number.contains("32") -> Color(0xFFF59E0B) // Amber
                                    route.number.contains("66") -> Color(0xFFEF4444) // Red
                                    else -> Color(0xFF6366F1) // Indigo
                                }
                                Box(
                                    modifier = Modifier
                                        .background(badgeColor.copy(alpha = 0.12f), RoundedCornerShape(6.dp))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = route.number,
                                        fontWeight = FontWeight.Bold,
                                        color = badgeColor,
                                        fontSize = 12.sp
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    IconButton(
                                        onClick = {
                                            editingRoute = route
                                            routeNumber = route.number
                                            routeFrom = route.routeFrom
                                            routeTo = route.routeTo
                                            routeStops = route.stops
                                            routeCoordinates = route.coordinates
                                            routeTimeInterval = route.timeInterval
                                            routePrice = route.price
                                            showAddDialog = true
                                        },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(Icons.Default.Edit, "Edit", tint = Color(0xFF10B981), modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(
                                        onClick = { viewModel.deleteRoute(route) },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(Icons.Default.Delete, "Delete", tint = Color.Red, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "${route.routeFrom} ➔ ${route.routeTo}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = Color(0xFF334155)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${Translations.getString("stops", appLanguage)}: ${route.stops}",
                                fontSize = 11.sp,
                                color = Color(0xFF64748B),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }

    // Modal dialog to add or edit route
    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = {
                Text(
                    text = if (editingRoute != null) Translations.getString("edit_route", appLanguage) else Translations.getString("add_new_route", appLanguage),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(max = 350.dp)
                ) {
                    item {
                        OutlinedTextField(
                            value = routeNumber,
                            onValueChange = { routeNumber = it },
                            label = { Text(Translations.getString("route_number_label", appLanguage), fontWeight = FontWeight.Bold) },
                            leadingIcon = { Icon(AppIcons.Bus, null, tint = Color(0xFF2563EB)) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF2563EB),
                                focusedLabelColor = Color(0xFF2563EB),
                                unfocusedBorderColor = Color(0xFF94A3B8),
                                focusedTextColor = Color(0xFF0F172A)
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("form_route_num"),
                            singleLine = true
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = routeFrom,
                            onValueChange = { routeFrom = it },
                            label = { Text(Translations.getString("start_stop_label", appLanguage), fontWeight = FontWeight.Bold) },
                            leadingIcon = { Icon(Icons.Default.PlayArrow, null, tint = Color(0xFF10B981)) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF10B981),
                                focusedLabelColor = Color(0xFF10B981),
                                unfocusedBorderColor = Color(0xFF94A3B8),
                                focusedTextColor = Color(0xFF0F172A)
                            ),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = routeTo,
                            onValueChange = { routeTo = it },
                            label = { Text(Translations.getString("end_stop_label", appLanguage), fontWeight = FontWeight.Bold) },
                            leadingIcon = { Icon(Icons.Default.Place, null, tint = Color(0xFFEF4444)) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFFEF4444),
                                focusedLabelColor = Color(0xFFEF4444),
                                unfocusedBorderColor = Color(0xFF94A3B8),
                                focusedTextColor = Color(0xFF0F172A)
                            ),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = routeStops,
                            onValueChange = { routeStops = it },
                            label = { Text(Translations.getString("stops_form_label", appLanguage), fontWeight = FontWeight.Bold) },
                            leadingIcon = { Icon(Icons.Default.List, null, tint = Color(0xFF6366F1)) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF6366F1),
                                focusedLabelColor = Color(0xFF6366F1),
                                unfocusedBorderColor = Color(0xFF94A3B8),
                                focusedTextColor = Color(0xFF0F172A)
                            ),
                            modifier = Modifier.fillMaxWidth(),
                            maxLines = 4
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = routeCoordinates,
                            onValueChange = { routeCoordinates = it },
                            label = { Text(Translations.getString("coords_form_label", appLanguage), fontWeight = FontWeight.Bold) },
                            placeholder = { Text(Translations.getString("coords_placeholder", appLanguage)) },
                            leadingIcon = { Icon(AppIcons.Map, null, tint = Color(0xFF14B8A6)) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF14B8A6),
                                focusedLabelColor = Color(0xFF14B8A6),
                                unfocusedBorderColor = Color(0xFF94A3B8),
                                focusedTextColor = Color(0xFF0F172A)
                            ),
                            modifier = Modifier.fillMaxWidth(),
                            maxLines = 4
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = routeTimeInterval,
                            onValueChange = { routeTimeInterval = it },
                            label = { Text(Translations.getString("time_interval_label", appLanguage), fontWeight = FontWeight.Bold) },
                            leadingIcon = { Icon(Icons.Default.Info, null, tint = Color(0xFFF59E0B)) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFFF59E0B),
                                focusedLabelColor = Color(0xFFF59E0B),
                                unfocusedBorderColor = Color(0xFF94A3B8),
                                focusedTextColor = Color(0xFF0F172A)
                            ),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = routePrice,
                            onValueChange = { routePrice = it },
                            label = { Text(Translations.getString("ticket_price_label", appLanguage), fontWeight = FontWeight.Bold) },
                            leadingIcon = { Icon(Icons.Default.Star, null, tint = Color(0xFF22C55E)) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF22C55E),
                                focusedLabelColor = Color(0xFF22C55E),
                                unfocusedBorderColor = Color(0xFF94A3B8),
                                focusedTextColor = Color(0xFF0F172A)
                            ),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (routeNumber.isNotBlank() && routeFrom.isNotBlank() && routeTo.isNotBlank() && routeCoordinates.isNotBlank()) {
                            val activeId = editingRoute?.id
                            if (activeId != null) {
                                viewModel.updateRoute(
                                    BusRoute(
                                        id = activeId,
                                        number = routeNumber,
                                        routeFrom = routeFrom,
                                        routeTo = routeTo,
                                        stops = routeStops,
                                        coordinates = routeCoordinates,
                                        timeInterval = routeTimeInterval,
                                        price = routePrice
                                    )
                                )
                            } else {
                                viewModel.addRoute(
                                    number = routeNumber,
                                    from = routeFrom,
                                    to = routeTo,
                                    stops = routeStops,
                                    coordinates = routeCoordinates,
                                    time = routeTimeInterval,
                                    price = routePrice
                                )
                            }
                            showAddDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))
                ) {
                    Text(Translations.getString("save", appLanguage))
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text(Translations.getString("cancel", appLanguage))
                }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }
}

@Composable
fun BottomNavBar(currentScreen: AppScreen, onTabSelected: (AppScreen) -> Unit, language: AppLanguage) {
    // Transparent glassmorphic looking Bottom Bar
    Surface(
        color = TransparentWhiteHeader,
        tonalElevation = 8.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color.White.copy(alpha = 0.3f))
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavBarItem(
                title = Translations.getString("map_tab", language),
                icon = AppIcons.Map,
                selected = currentScreen == AppScreen.MAP,
                onClick = { onTabSelected(AppScreen.MAP) },
                activeColor = Color(0xFF2563EB)
            )
            NavBarItem(
                title = Translations.getString("routes_tab", language),
                icon = AppIcons.Bus,
                selected = currentScreen == AppScreen.ROUTES,
                onClick = { onTabSelected(AppScreen.ROUTES) },
                activeColor = Color(0xFF2563EB)
            )
            NavBarItem(
                title = Translations.getString("copilot_tab", language),
                icon = AppIcons.Chat,
                selected = currentScreen == AppScreen.CHAT,
                onClick = { onTabSelected(AppScreen.CHAT) },
                activeColor = Color(0xFF4F46E5)
            )
            NavBarItem(
                title = Translations.getString("admin_tab", language),
                icon = AppIcons.Admin,
                selected = currentScreen == AppScreen.ADMIN,
                onClick = { onTabSelected(AppScreen.ADMIN) },
                activeColor = Color(0xFF1E293B)
            )
        }
    }
}

@Composable
fun NavBarItem(
    title: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    activeColor: Color
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(if (selected) activeColor.copy(alpha = 0.12f) else Color.Transparent)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (selected) activeColor else Color(0xFF64748B),
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = title,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = if (selected) activeColor else Color(0xFF64748B),
            letterSpacing = (-0.2).sp
        )
    }
}

// Global colors reference mapping inside file
private val TransparentWhiteHeader = Color(0xD9FFFFFF)
