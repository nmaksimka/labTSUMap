package com.tsu.tsumap.screens

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.tsu.tsumap.GridCell
import com.tsu.tsumap.GridMap
import com.tsu.tsumap.algorithms.findPathWithStepsStreaming
import com.tsu.tsumap.algorithms.runKMeans
import com.tsu.tsumap.screens.map.*
import com.tsu.tsumap.screens.map.models.ClusteredFoodPlace
import com.tsu.tsumap.screens.map.models.MapMode
import com.tsu.tsumap.ui.theme.NavyPrimary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.maplibre.android.geometry.LatLngQuad
import com.tsu.tsumap.screens.map.sampleFoodPlaces

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    gridMap: GridMap,
    baseBitmap: Bitmap,
    latLngQuad: LatLngQuad,
    navController: NavController
) {
    BackHandler(enabled = true) { }

    val scaffoldState = rememberBottomSheetScaffoldState()
    var currentMode by remember { mutableStateOf(MapMode.ASTAR) }
    var showModeSheet by remember { mutableStateOf(false) }
    var showOverflowMenu by remember { mutableStateOf(false) }

    var startCell by remember { mutableStateOf<GridCell?>(null) }
    var finishCell by remember { mutableStateOf<GridCell?>(null) }
    var path by remember { mutableStateOf<List<GridCell>>(emptyList()) }
    var routeNotFound by remember { mutableStateOf(false) }
    var isDrawingObstacles by remember { mutableStateOf(false) }
    var extraObstacles by remember { mutableStateOf<Set<GridCell>>(emptySet()) }
    var isAnimating by remember { mutableStateOf(false) }

    var overlayBitmap by remember { mutableStateOf(gridMap.createEmptyOverlayBitmap()) }

    val scope = rememberCoroutineScope()

    var clusterCount by remember { mutableIntStateOf(3) }
    var clusteredPlaces by remember { mutableStateOf<List<ClusteredFoodPlace>>(emptyList()) }

    fun refreshAStarOverlay(
        visited: Set<GridCell> = emptySet(),
        current: GridCell? = null,
        currentPath: List<GridCell> = path
    ) {
        overlayBitmap = gridMap.createAStarOverlayBitmap(
            visited = visited,
            current = current,
            obstacles = extraObstacles
        )
    }

    fun buildObstacleBrush(center: GridCell, radius: Int = 2): Set<GridCell> {
        val result = mutableSetOf<GridCell>()
        for (row in center.row - radius..center.row + radius) {
            for (col in center.col - radius..center.col + radius) {
                val cell = GridCell(row, col)
                if (GridMap.isInsideGrid(cell, gridMap)) result.add(cell)
            }
        }
        return result
    }

    fun clearAStarStates() {
        startCell = null
        finishCell = null
        path = emptyList()
        routeNotFound = false
        extraObstacles = emptySet()
        isAnimating = false
        overlayBitmap = gridMap.createEmptyOverlayBitmap()
    }

    fun clearClusteringState() {
        clusterCount = 3
        clusteredPlaces = emptyList()
    }

    fun resetAllModeStates() {
        clearAStarStates()
        clearClusteringState()
    }

    BottomSheetScaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(text = currentMode.title, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Назад",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showModeSheet = true }) {
                        Icon(Icons.Default.Menu, contentDescription = "Режимы", tint = Color.White)
                    }
                    Box {
                        IconButton(onClick = { showOverflowMenu = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "Ещё", tint = Color.White)
                        }
                        DropdownMenu(
                            expanded = showOverflowMenu,
                            onDismissRequest = { showOverflowMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Выбор места") },
                                onClick = {
                                    showOverflowMenu = false
                                    navController.navigate("decisionTree")
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Нейросеть (оценка)") },
                                onClick = {
                                    showOverflowMenu = false
                                    navController.navigate("neural")
                                }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = NavyPrimary)
            )
        },
        scaffoldState = scaffoldState,
        sheetPeekHeight = 64.dp,
        sheetDragHandle = {
            Surface(
                modifier = Modifier
                    .padding(top = 8.dp)
                    .height(4.dp)
                    .width(40.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                shape = MaterialTheme.shapes.extraLarge
            ) {}
        },
        sheetContent = {
            when (currentMode) {
                MapMode.ASTAR -> AStarSheetContent(
                    gridMap = gridMap,
                    startCell = startCell,
                    finishCell = finishCell,
                    path = path,
                    routeNotFound = routeNotFound,
                    obstacleCount = extraObstacles.size,
                    isAnimating = isAnimating,
                    isDrawingObstacles = isDrawingObstacles,
                    onToggleDrawMode = { isDrawingObstacles = !isDrawingObstacles },
                    onClearObstacles = {
                        extraObstacles = emptySet()
                        overlayBitmap = gridMap.createEmptyOverlayBitmap()
                    },
                    onBuildRoute = { mode ->
                        val start = startCell
                        val finish = finishCell
                        if (start != null && finish != null) {
                            scope.launch {
                                isAnimating = true
                                path = emptyList()
                                val resultPath = withContext(Dispatchers.Default) {
                                    findPathWithStepsStreaming(start, finish, gridMap, extraObstacles, mode) { visited, current ->
                                        val bmp = gridMap.createAStarOverlayBitmap(visited, current, extraObstacles)
                                        withContext(Dispatchers.Main) { overlayBitmap = bmp }
                                        delay(10)
                                    }
                                }
                                overlayBitmap = gridMap.createAStarOverlayBitmap(emptySet(), null, extraObstacles)
                                path = resultPath ?: emptyList()
                                routeNotFound = resultPath == null
                                isAnimating = false
                            }
                        }
                    },
                    onClear = { clearAStarStates() }
                )
                MapMode.CLUSTERING -> ClusteringSheetContent(
                    clusterCount = clusterCount,
                    clusteredPlaces = clusteredPlaces,
                    onClusterCountChange = { clusterCount = it },
                    onRun = { metric -> clusteredPlaces = runKMeans(sampleFoodPlaces, clusterCount, 15, metric) },
                    onClear = { clearClusteringState() }
                )
                MapMode.GENETIC -> GeneticSheetContent()
                MapMode.ANT -> AntSheetContent()
                MapMode.COWORKING -> CoworkingSheetContent()
            }
        }
    ) {
        MapViewContainer(
            gridMap = gridMap,
            baseBitmap = baseBitmap,
            overlayBitmap = overlayBitmap,
            latLngQuad = latLngQuad,
            currentMode = currentMode,
            onCellSelected = { cell ->
                if (currentMode == MapMode.ASTAR) {
                    when {
                        startCell == null -> {
                            startCell = cell
                            path = emptyList()
                            routeNotFound = false
                        }
                        finishCell == null -> {
                            finishCell = cell
                            path = emptyList()
                            routeNotFound = false
                        }
                        else -> {
                            startCell = cell
                            finishCell = null
                            path = emptyList()
                            routeNotFound = false
                        }
                    }
                    refreshAStarOverlay(currentPath = emptyList())
                }
            },
            startCell = startCell,
            finishCell = finishCell,
            path = path,
            isDrawingObstacles = isDrawingObstacles,
            isAnimating = isAnimating,
            onObstacleTapped = { cell ->
                val brushCells = buildObstacleBrush(cell, radius = 3)
                val shouldRemove = brushCells.all { it in extraObstacles }
                val newObstacles = if (shouldRemove) extraObstacles - brushCells else extraObstacles + brushCells
                extraObstacles = newObstacles
                overlayBitmap = gridMap.createAStarOverlayBitmap(emptySet(), null, newObstacles)
            },
            clusteredPlaces = clusteredPlaces,
            modifier = Modifier.fillMaxSize()
        )
    }

    if (showModeSheet) {
        MapModeSelectionSheet(
            onDismiss = { showModeSheet = false },
            onModeSelected = {
                currentMode = it
                overlayBitmap = gridMap.createEmptyOverlayBitmap()
            },
            onResetModeState = { resetAllModeStates() }
        )
    }
}