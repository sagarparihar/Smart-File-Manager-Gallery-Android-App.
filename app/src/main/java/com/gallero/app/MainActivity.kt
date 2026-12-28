package com.gallero.app

import android.Manifest
import android.graphics.BitmapFactory
import android.content.ContentUris
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.layout.ContentScale
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val Ink = Color(0xFF18212F)
private val Accent = Color(0xFF5267E8)
private val Canvas = Color(0xFFF5F6FA)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { GalleroApp() }
    }
}

private enum class Tab(val label: String) {
    Home("Home"), Files("Files"), Gallery("Gallery"), Albums("Albums"), Settings("Settings")
}

@Composable
private fun GalleroApp() {
    var selected by remember { mutableStateOf(Tab.Home) }
    Scaffold(
        containerColor = Canvas,
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                val icons = listOf(Icons.Filled.Home, Icons.Filled.Folder, Icons.Filled.PhotoLibrary, Icons.Filled.Collections, Icons.Filled.Settings)
                Tab.values().forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = selected == tab,
                        onClick = { selected = tab },
                        icon = { Icon(icons[index], contentDescription = tab.label) },
                        label = { Text(tab.label) },
                        colors = NavigationBarItemDefaults.colors(selectedIconColor = Accent, indicatorColor = Accent.copy(alpha = .12f), selectedTextColor = Accent)
                    )
                }
            }
        }
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            when (selected) {
                Tab.Home -> HomeScreen(onOpen = { selected = it })
                Tab.Files -> FilesScreen()
                Tab.Gallery -> GalleryScreen()
                Tab.Albums -> AlbumsScreen()
                Tab.Settings -> SettingsScreen()
            }
        }
    }
}

@Composable
private fun PageTitle(title: String, subtitle: String) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 18.dp)) {
        Text(title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = Ink)
        Spacer(Modifier.height(4.dp))
        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
    }
}

@Composable
private fun HomeScreen(onOpen: (Tab) -> Unit) {
    Column(Modifier.fillMaxSize()) {
        PageTitle("Gallero", "Your files and memories, together.")
        Column(Modifier.padding(horizontal = 18.dp)) {
            Card(colors = CardDefaults.cardColors(containerColor = Ink), shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(22.dp)) {
                    Text("One place for everything", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text("Browse documents, photos and videos from one simple app.", color = Color.White.copy(alpha = .78f))
                    Spacer(Modifier.height(18.dp))
                    Button(onClick = { onOpen(Tab.Files) }, colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Ink)) {
                        Text("Explore files")
                        Spacer(Modifier.width(8.dp))
                        Icon(Icons.Filled.ArrowForward, null)
                    }
                }
            }
            Spacer(Modifier.height(22.dp))
            Text("Quick access", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Ink)
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                QuickTile("File Manager", "Browse folders", Icons.Filled.Folder, Modifier.weight(1f)) { onOpen(Tab.Files) }
                QuickTile("Gallery", "Photos & videos", Icons.Filled.PhotoLibrary, Modifier.weight(1f)) { onOpen(Tab.Gallery) }
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                QuickTile("Albums", "Organize media", Icons.Filled.Collections, Modifier.weight(1f)) { onOpen(Tab.Albums) }
                QuickTile("Settings", "Privacy & app", Icons.Filled.Settings, Modifier.weight(1f)) { onOpen(Tab.Settings) }
            }
            Spacer(Modifier.height(22.dp))
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.AutoAwesome, null, tint = Accent)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("AI features are coming later", fontWeight = FontWeight.SemiBold, color = Ink)
                        Text("First, we're building a fast and reliable file and gallery experience.", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickTile(title: String, detail: String, icon: ImageVector, modifier: Modifier, onClick: () -> Unit) {
    Card(modifier.clickable(onClick = onClick), colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(16.dp)) {
            Icon(icon, null, tint = Accent, modifier = Modifier.size(26.dp))
            Spacer(Modifier.height(12.dp))
            Text(title, fontWeight = FontWeight.SemiBold, color = Ink)
            Text(detail, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        }
    }
}

@Composable
private fun FilesScreen() {
    val context = LocalContext.current
    var chosenFolder by remember { mutableStateOf<String?>(null) }
    val folderPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri: Uri? ->
        uri?.let {
            runCatching { context.contentResolver.takePersistableUriPermission(it, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION or android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION) }
            chosenFolder = it.lastPathSegment ?: it.toString()
        }
    }
    Column(Modifier.fillMaxSize()) {
        PageTitle("File Manager", "Choose a folder to browse your documents.")
        Card(Modifier.padding(horizontal = 18.dp).fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(20.dp)) {
            Column(Modifier.padding(20.dp)) {
                Icon(Icons.Filled.FolderOpen, null, tint = Accent, modifier = Modifier.size(38.dp))
                Spacer(Modifier.height(12.dp))
                Text("Browse device folders", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Ink)
                Text("Gallero uses Android's secure folder picker. You choose which folder the app can access.", color = Color.Gray, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(16.dp))
                Button(onClick = { folderPicker.launch(null) }, colors = ButtonDefaults.buttonColors(containerColor = Accent)) {
                    Icon(Icons.Filled.Folder, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Select a folder")
                }
                chosenFolder?.let {
                    Spacer(Modifier.height(12.dp))
                    Text("Selected: $it", color = Ink, fontWeight = FontWeight.Medium)
                }
            }
        }
        Text("Next file tools", Modifier.padding(20.dp), color = Ink, fontWeight = FontWeight.SemiBold)
        Text("Copy, move, rename and delete actions will be added after the first device test.", Modifier.padding(horizontal = 20.dp), color = Color.Gray)
    }
}

private data class PhotoItem(val uri: Uri, val name: String)

@Composable
private fun GalleryScreen() {
    val context = LocalContext.current
    var photos by remember { mutableStateOf<List<PhotoItem>>(emptyList()) }
    var hasPermission by remember { mutableStateOf(false) }
    val permissions = if (Build.VERSION.SDK_INT >= 33) arrayOf(Manifest.permission.READ_MEDIA_IMAGES) else arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        hasPermission = result.values.any { it }
    }
    fun loadPhotos() {
        val result = mutableListOf<PhotoItem>()
        val collection = MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(MediaStore.Images.Media._ID, MediaStore.Images.Media.DISPLAY_NAME)
        context.contentResolver.query(collection, projection, null, null, MediaStore.Images.Media.DATE_ADDED + " DESC")?.use { cursor ->
            val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
            val nameColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
            while (cursor.moveToNext()) {
                val id = cursor.getLong(idColumn)
                result.add(PhotoItem(ContentUris.withAppendedId(collection, id), cursor.getString(nameColumn) ?: "Photo"))
            }
        }
        photos = result
    }
    LaunchedEffect(Unit) {
        hasPermission = permissions.any { ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED }
    }
    LaunchedEffect(hasPermission) { if (hasPermission) loadPhotos() }
    Column(Modifier.fillMaxSize()) {
        PageTitle("Gallery", "Your photos, stored on this device.")
        if (!hasPermission) {
            Card(Modifier.padding(18.dp).fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.padding(20.dp)) {
                    Icon(Icons.Filled.PhotoLibrary, null, tint = Accent, modifier = Modifier.size(36.dp))
                    Spacer(Modifier.height(10.dp))
                    Text("Allow photo access", fontWeight = FontWeight.Bold, color = Ink)
                    Text("Gallero needs permission to show your local photos. Your photos are not uploaded.", color = Color.Gray)
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = { permissionLauncher.launch(permissions) }) { Text("Grant permission") }
                }
            }
        } else if (photos.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("No photos found on this device.", color = Color.Gray) }
        } else {
            LazyVerticalGrid(columns = GridCells.Fixed(3), contentPadding = PaddingValues(8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(photos) { photo ->
                    Card(shape = RoundedCornerShape(10.dp), colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.aspectRatio(1f)) {
                        Column(Modifier.fillMaxSize().padding(8.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                            PhotoThumbnail(photo.uri)
                            Text(photo.name, maxLines = 2, style = MaterialTheme.typography.labelSmall, color = Ink)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AlbumsScreen() {
    Column(Modifier.fillMaxSize()) {
        PageTitle("Albums", "Keep related memories together.")
        Card(Modifier.padding(horizontal = 18.dp).fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(Modifier.padding(20.dp)) {
                Icon(Icons.Filled.Collections, null, tint = Accent, modifier = Modifier.size(36.dp))
                Spacer(Modifier.height(12.dp))
                Text("Albums are being prepared", fontWeight = FontWeight.Bold, color = Ink)
                Text("The next gallery milestone will group local photos by folder and album name.", color = Color.Gray)
            }
        }
    }
}

@Composable
private fun SettingsScreen() {
    Column(Modifier.fillMaxSize()) {
        PageTitle("Settings", "Control your Gallero experience.")
        listOf(
            "Privacy" to "Your files stay on your device.",
            "Permissions" to "Manage access from Android Settings.",
            "App version" to "0.1.0 · Early development"
        ).forEach { (title, detail) ->
            Card(Modifier.padding(horizontal = 18.dp, vertical = 6.dp).fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Tune, null, tint = Accent)
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(title, fontWeight = FontWeight.SemiBold, color = Ink)
                        Text(detail, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun PhotoThumbnail(uri: Uri) {
    val context = LocalContext.current
    val bitmap by produceState<android.graphics.Bitmap?>(initialValue = null, key1 = uri) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    val options = BitmapFactory.Options().apply { inSampleSize = 4 }
                    BitmapFactory.decodeStream(stream, null, options)
                }
            }.getOrNull()
        }
    }
    if (bitmap != null) {
        Image(bitmap!!.asImageBitmap(), contentDescription = "Photo thumbnail", modifier = Modifier.fillMaxWidth().height(100.dp), contentScale = ContentScale.Crop)
    } else {
        Icon(Icons.Filled.Image, null, tint = Accent, modifier = Modifier.size(30.dp))
    }
}
