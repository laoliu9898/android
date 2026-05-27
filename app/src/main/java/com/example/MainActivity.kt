package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.DramaEntity
import com.example.ui.DramaViewModel
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
  private val viewModel: DramaViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        MainAppScreen(viewModel = viewModel)
      }
    }
  }
}

// Extension modifiers for Cinematic Glass effect
fun Modifier.glassBorder(radius: Dp): Modifier = this.border(
  width = 1.dp,
  brush = Brush.verticalGradient(
    colors = listOf(
      Color.White.copy(alpha = 0.12f),
      Color.White.copy(alpha = 0.03f)
    )
  ),
  shape = RoundedCornerShape(radius)
)

fun Modifier.glassBackground(radius: Dp): Modifier = this.background(
  color = Color.White.copy(alpha = 0.07f),
  shape = RoundedCornerShape(radius)
)

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun MainAppScreen(viewModel: DramaViewModel) {
  val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
  val selectedDramaId by viewModel.selectedDramaId.collectAsStateWithLifecycle()
  val uiMessage by viewModel.uiMessage.collectAsStateWithLifecycle()
  val isPlaying by viewModel.isPlaying.collectAsStateWithLifecycle()
  val selectedDrama by viewModel.selectedDrama.collectAsStateWithLifecycle()

  val context = LocalContext.current

  // Show status messages
  LaunchedEffect(uiMessage) {
    uiMessage?.let {
      Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
      viewModel.clearMessage()
    }
  }

  Scaffold(
    modifier = Modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    bottomBar = {
      CustomBottomNavigationBar(
        currentTab = currentTab,
        onTabSelected = { index -> viewModel.setTab(index) }
      )
    },
    contentWindowInsets = WindowInsets.navigationBars // Protect gestural layout insets at bottom
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(bottom = innerPadding.calculateBottomPadding()) // Exclude bottom bar padding manually
        .background(
          Brush.linearGradient(
            colors = listOf(
              Color(0xFF0F0F10),
              Color(0xFF161618),
              Color(0xFF0F0F10)
            )
          )
        )
    ) {
      // Background glow circle to mimic wuxia theme atmosphere
      Box(
        modifier = Modifier
          .size(350.dp)
          .align(Alignment.TopEnd)
          .offset(x = 100.dp, y = (-80).dp)
          .background(
            Brush.radialGradient(
              colors = listOf(
                Color(0x1B00E5FF),
                Color.Transparent
              )
            )
          )
      )

      Column(modifier = Modifier.fillMaxSize()) {
        when (currentTab) {
          0 -> HomeScreen(viewModel = viewModel)
          1 -> SearchScreen(viewModel = viewModel)
          2 -> {
            if (selectedDramaId != null && selectedDrama != null) {
              DramaDetailScreen(viewModel = viewModel, drama = selectedDrama!!)
            } else {
              MyListFavoritesScreen(viewModel = viewModel)
            }
          }
          3 -> ProfileScreen(viewModel = viewModel)
        }
      }

      // Simulated Immersive Player Overlay
      AnimatedVisibility(
        visible = isPlaying && selectedDrama != null,
        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
        modifier = Modifier.align(Alignment.BottomCenter)
      ) {
        selectedDrama?.let { drama ->
          SimulatedPlayerCard(
            drama = drama,
            onClose = { viewModel.setPlayingState(false) }
          )
        }
      }
    }
  }
}

@Composable
fun CustomBottomNavigationBar(currentTab: Int, onTabSelected: (Int) -> Unit) {
  val items = listOf(
    NavigationItem("Home", Icons.Default.Home, 0, "tab_home"),
    NavigationItem("Search", Icons.Default.Search, 1, "tab_search"),
    NavigationItem("My List", Icons.Default.List, 2, "tab_mylist"),
    NavigationItem("Profile", Icons.Default.Person, 3, "tab_profile")
  )

  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .windowInsetsPadding(WindowInsets.navigationBars),
    color = Color(0xFF131313),
    tonalElevation = 8.dp
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .height(64.dp)
        .padding(horizontal = 16.dp),
      horizontalArrangement = Arrangement.SpaceAround,
      verticalAlignment = Alignment.CenterVertically
    ) {
      items.forEach { item ->
        val selected = currentTab == item.index
        val activeValue = remember { Animatable(0f) }

        LaunchedEffect(selected) {
          activeValue.animateTo(
            targetValue = if (selected) 1f else 0f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
          )
        }

        Box(
          modifier = Modifier
            .weight(1f)
            .height(52.dp)
            .testTag(item.tag)
            .clip(RoundedCornerShape(12.dp))
            .clickable { onTabSelected(item.index) },
          contentAlignment = Alignment.Center
        ) {
          // Bottom Active Pill
          if (activeValue.value > 0f) {
            Box(
              modifier = Modifier
                .width(56.dp)
                .height(30.dp)
                .background(
                  color = Color(0xFF00E5FF).copy(alpha = 0.12f * activeValue.value),
                  shape = RoundedCornerShape(16.dp)
                )
                .border(
                  width = 1.dp,
                  color = Color(0xFF00E5FF).copy(alpha = 0.25f * activeValue.value),
                  shape = RoundedCornerShape(16.dp)
                )
            )
          }

          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
          ) {
            Icon(
              imageVector = item.icon,
              contentDescription = item.label,
              tint = if (selected) Color(0xFF00DAF3) else Color(0xFF8E8E93),
              modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = item.label,
              style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                letterSpacing = 0.02.sp
              ),
              color = if (selected) Color(0xFF00DAF3) else Color(0xFF8E8E93)
            )
          }
        }
      }
    }
  }
}

data class NavigationItem(val label: String, val icon: ImageVector, val index: Int, val tag: String)

// 1. Home Screen Recommendation grid
@Composable
fun HomeScreen(viewModel: DramaViewModel) {
  val dramas by viewModel.allDramas.collectAsStateWithLifecycle()

  Column(
    modifier = Modifier
      .fillMaxSize()
      .statusBarsPadding()
      .padding(horizontal = 24.dp)
  ) {
    Spacer(modifier = Modifier.height(16.dp))

    // Top Brand Row
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column {
        Text(
          text = "九天剧场",
          style = MaterialTheme.typography.headlineLarge.copy(
            fontWeight = FontWeight.ExtraBold,
            color = Color.White
          )
        )
        Text(
          text = "Cinematic Noir Premium",
          style = MaterialTheme.typography.labelSmall,
          color = Color(0xFF00DAF3)
        )
      }
      Box(
        modifier = Modifier
          .size(40.dp)
          .glassBackground(12.dp)
          .glassBorder(12.dp),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = Icons.Default.PlayArrow,
          contentDescription = "Premium Status",
          tint = Color(0xFF00DAF3),
          modifier = Modifier.size(20.dp)
        )
      }
    }

    Spacer(modifier = Modifier.height(28.dp))

    // Featured Banner Card: "龙破九天"
    val featuredDrama = dramas.find { it.id == "longpojiutian" }
    featuredDrama?.let { drama ->
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(180.dp)
          .clip(RoundedCornerShape(24.dp))
          .clickable { viewModel.selectDrama(drama.id) }
      ) {
        AsyncImage(
          model = drama.imageUrl,
          contentDescription = drama.title,
          modifier = Modifier.fillMaxSize(),
          contentScale = ContentScale.Crop
        )
        // Tint overlay
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(
              Brush.verticalGradient(
                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f))
              )
            )
        )
        // Neon banner tag
        Box(
          modifier = Modifier
            .padding(16.dp)
            .background(Color(0xFF00DAF3).copy(alpha = 0.2f), RoundedCornerShape(8.dp))
            .border(1.dp, Color(0xFF00DAF3), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .align(Alignment.TopEnd)
        ) {
          Text(
            text = "重磅首推",
            color = Color(0xFF00DAF3),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
          )
        }

        // Info on bottom
        Column(
          modifier = Modifier
            .align(Alignment.BottomStart)
            .padding(16.dp)
        ) {
          Text(
            text = drama.title,
            style = MaterialTheme.typography.titleLarge.copy(
              fontWeight = FontWeight.Bold,
              color = Color.White
            )
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = drama.description,
            style = MaterialTheme.typography.bodyMedium.copy(color = Color.White.copy(alpha = 0.7f)),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(28.dp))

    Text(
      text = "热门剧集推荐",
      style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
      color = Color.White
    )
    Spacer(modifier = Modifier.height(16.dp))

    // Grid listing other dramas
    LazyVerticalGrid(
      columns = GridCells.Fixed(2),
      horizontalArrangement = Arrangement.spacedBy(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
      modifier = Modifier.fillMaxSize()
    ) {
      items(dramas) { drama ->
        DramaGridCard(
          drama = drama,
          onClick = { viewModel.selectDrama(drama.id) }
        )
      }
    }
  }
}

@Composable
fun DramaGridCard(drama: DramaEntity, onClick: () -> Unit) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .clickable { onClick() }
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(140.dp)
        .clip(RoundedCornerShape(16.dp))
    ) {
      AsyncImage(
        model = drama.imageUrl,
        contentDescription = drama.title,
        modifier = Modifier.fillMaxSize(),
        contentScale = ContentScale.Crop
      )
      // Transparent gradient
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(
            Brush.verticalGradient(
              colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.6f))
            )
          )
      )
      // Custom Floating tag
      Box(
        modifier = Modifier
          .padding(8.dp)
          .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
          .padding(horizontal = 6.dp, vertical = 2.dp)
          .align(Alignment.TopStart)
      ) {
        Text(
          text = drama.year,
          color = Color(0xFFFFB5A0),
          style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp)
        )
      }
    }
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = drama.title,
      style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
      color = Color.White,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis
    )
    Text(
      text = "上次播放至 第${drama.lastPlayedEpisode}集",
      style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
      color = Color(0xFF00DAF3).copy(alpha = 0.8f)
    )
  }
}

// 2. Search Screen
@Composable
fun SearchScreen(viewModel: DramaViewModel) {
  val query by viewModel.searchQuery.collectAsStateWithLifecycle()
  val results by viewModel.searchResults.collectAsStateWithLifecycle()

  Column(
    modifier = Modifier
      .fillMaxSize()
      .statusBarsPadding()
      .padding(horizontal = 24.dp)
  ) {
    Spacer(modifier = Modifier.height(16.dp))
    Text(
      text = "剧集搜索",
      style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.ExtraBold),
      color = Color.White
    )
    Text(
      text = "Search in premium Noir database",
      style = MaterialTheme.typography.labelSmall,
      color = Color(0xFFFFB5A0)
    )

    Spacer(modifier = Modifier.height(24.dp))

    // Custom Glass Search Bar
    OutlinedTextField(
      value = query,
      onValueChange = { viewModel.updateSearchQuery(it) },
      placeholder = { Text("输入剧集名称或内容关键词...") },
      leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = Color(0xFF00DAF3)) },
      trailingIcon = {
        if (query.isNotEmpty()) {
          IconButton(onClick = { viewModel.updateSearchQuery("") }) {
            Icon(Icons.Default.Clear, contentDescription = "Clear", tint = Color.Gray)
          }
        }
      },
      modifier = Modifier
        .fillMaxWidth()
        .testTag("search_state_input")
        .glassBackground(12.dp)
        .glassBorder(12.dp),
      colors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        focusedPlaceholderColor = Color.Gray,
        unfocusedPlaceholderColor = Color.Gray,
        focusedBorderColor = Color(0xFF00DAF3),
        unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
        focusedContainerColor = Color.Transparent,
        unfocusedContainerColor = Color.Transparent
      ),
      shape = RoundedCornerShape(12.dp)
    )

    Spacer(modifier = Modifier.height(24.dp))

    if (results.isEmpty()) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .weight(1f),
        contentAlignment = Alignment.Center
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Icon(
            imageVector = Icons.Default.Search,
            contentDescription = "Empty Result",
            tint = Color.DarkGray,
            modifier = Modifier.size(64.dp)
          )
          Spacer(modifier = Modifier.height(12.dp))
          Text(
            text = "未找到相关剧集",
            color = Color.Gray,
            style = MaterialTheme.typography.bodyLarge
          )
        }
      }
    } else {
      LazyColumn(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.weight(1f)
      ) {
        items(results) { drama ->
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .glassBackground(16.dp)
              .glassBorder(16.dp)
              .clickable { viewModel.selectDrama(drama.id) }
              .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            AsyncImage(
              model = drama.imageUrl,
              contentDescription = drama.title,
              modifier = Modifier
                .size(70.dp, 90.dp)
                .clip(RoundedCornerShape(8.dp)),
              contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = drama.title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = "${drama.year} | ${drama.region} | ${drama.episodesCount}集",
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                color = Color.Gray
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = drama.description,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp, color = Color.White.copy(alpha = 0.6f)),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }
            Icon(
              imageVector = Icons.Default.PlayArrow,
              contentDescription = "Select Drama",
              tint = Color(0xFF00DAF3),
              modifier = Modifier.size(24.dp)
            )
          }
        }
      }
    }
  }
}

// 3. My List / Favorites Screen (if no drama selected)
@Composable
fun MyListFavoritesScreen(viewModel: DramaViewModel) {
  val favorites by viewModel.favoriteDramas.collectAsStateWithLifecycle()

  Column(
    modifier = Modifier
      .fillMaxSize()
      .statusBarsPadding()
      .padding(horizontal = 24.dp)
  ) {
    Spacer(modifier = Modifier.height(16.dp))
    Text(
      text = "我的收藏",
      style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.ExtraBold),
      color = Color.White
    )
    Text(
      text = "Your custom favorited drama watchlist",
      style = MaterialTheme.typography.labelSmall,
      color = Color(0xFF00DAF3)
    )

    Spacer(modifier = Modifier.height(24.dp))

    if (favorites.isEmpty()) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .weight(1f),
        contentAlignment = Alignment.Center
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Icon(
            imageVector = Icons.Default.FavoriteBorder,
            contentDescription = "Empty Favorites",
            tint = Color.DarkGray,
            modifier = Modifier.size(64.dp)
          )
          Spacer(modifier = Modifier.height(12.dp))
          Text(
            text = "暂无收藏，点击剧集卡片详情页即可收藏",
            color = Color.Gray,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyLarge
          )
        }
      }
    } else {
      LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
      ) {
        items(favorites) { drama ->
          DramaGridCard(
            drama = drama,
            onClick = { viewModel.selectDrama(drama.id) }
          )
        }
      }
    }
  }
}

// 4. Detail Screen (Implements screenshot!)
@Composable
fun DramaDetailScreen(viewModel: DramaViewModel, drama: DramaEntity) {
  // Local state for toggling full description view
  var showFullDesc by remember { mutableStateOf(false) }

  // Flow-backed state
  val rangeIndex by viewModel.episodeRangeIndex.collectAsStateWithLifecycle()

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .statusBarsPadding()
      .padding(horizontal = 24.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    item {
      Spacer(modifier = Modifier.height(6.dp))
      // Back & Share Row
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        IconButton(
          onClick = { viewModel.selectDrama(null) },
          modifier = Modifier
            .size(40.dp)
            .glassBackground(12.dp)
            .glassBorder(12.dp)
        ) {
          Icon(
            imageVector = Icons.Default.ArrowBack,
            contentDescription = "Back",
            tint = Color.White,
            modifier = Modifier.size(20.dp)
          )
        }

        IconButton(
          onClick = { /* Share stub */ },
          modifier = Modifier
            .size(40.dp)
            .glassBackground(12.dp)
            .glassBorder(12.dp)
        ) {
          Icon(
            imageVector = Icons.Default.Share,
            contentDescription = "Share",
            tint = Color.White,
            modifier = Modifier.size(20.dp)
          )
        }
      }
    }

    // Hero Header Row: Cover art + Title & Metadata badges
    item {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 12.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        // High quality cover poster
        Box(
          modifier = Modifier
            .width(130.dp)
            .height(180.dp)
            .clip(RoundedCornerShape(24.dp))
            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(24.dp))
        ) {
          AsyncImage(
            model = drama.imageUrl,
            contentDescription = drama.title,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
          )
        }

        Spacer(modifier = Modifier.width(20.dp))

        // Title and badging details
        Column(modifier = Modifier.fillMaxWidth()) {
          Text(
            text = drama.title,
            style = MaterialTheme.typography.displayLarge.copy(
              fontSize = 32.sp,
              fontWeight = FontWeight.ExtraBold,
              lineHeight = 38.sp
            ),
            color = Color.White
          )

          Spacer(modifier = Modifier.height(12.dp))

          // Metadata Badges exactly matching the screenshot style: Year, Country/Region, EpCounts
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            MetadataBadge(text = drama.year)
            MetadataBadge(text = drama.region)
            MetadataBadge(text = "${drama.episodesCount} 集")
          }
        }
      }
    }

    // Interactive expandable synopsis paragraph matching the user screen layout
    item {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 8.dp)
      ) {
        val descText = drama.description
        Text(
          text = if (showFullDesc) descText else {
            if (descText.length > 80) descText.substring(0, 80) + "..." else descText
          },
          style = MaterialTheme.typography.bodyLarge.copy(
            color = Color.White.copy(alpha = 0.7f),
            fontSize = 14.sp,
            lineHeight = 22.sp,
            fontWeight = FontWeight.Normal
          ),
          modifier = Modifier.clickable { showFullDesc = !showFullDesc }
        )
      }
    }

    // Premium Action block (Play, Search elements, Meta description, Bookmark heart)
    item {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        DetailActionButton(
          label = "播放",
          icon = Icons.Default.PlayArrow,
          tag = "play_action_btn",
          modifier = Modifier.weight(1f),
          onClick = { viewModel.playEpisode(drama.id, drama.lastPlayedEpisode) }
        )

        DetailActionButton(
          label = "检索",
          icon = Icons.Default.Search,
          tag = "search_action_btn",
          modifier = Modifier.weight(1f),
          onClick = { viewModel.setTab(1) } // Switch to search tab
        )

        DetailActionButton(
          label = "简介",
          icon = Icons.Default.Info,
          tag = "info_action_btn",
          modifier = Modifier.weight(1f),
          onClick = { showFullDesc = !showFullDesc }
        )

        val isFav = drama.isFavorite
        DetailActionButton(
          label = if (isFav) "已收藏" else "收藏",
          icon = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
          tag = "favorite_action_btn",
          iconTint = if (isFav) Color(0xFFFF4B4D) else Color.White,
          modifier = Modifier.weight(1f),
          onClick = { viewModel.toggleFavorite(drama.id, isFav) }
        )
      }
    }

    // Playlist header matching "播放列表 共 X 集"
    item {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.Bottom) {
          Text(
            text = "播放列表",
            style = MaterialTheme.typography.titleMedium.copy(
              fontWeight = FontWeight.Bold,
              fontSize = 20.sp
            ),
            color = Color.White
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "共 ${drama.episodesCount} 集",
            style = MaterialTheme.typography.bodyMedium.copy(
              fontSize = 13.sp,
              color = Color.Gray
            )
          )
        }

        // Subheader filter range chips matching "1 - 30" and "31 - 37"
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          RangeChip(
            label = "1 - 30",
            selected = rangeIndex == 0,
            onClick = { viewModel.setEpisodeRangeIndex(0) }
          )
          if (drama.episodesCount > 30) {
            RangeChip(
              label = "31 - ${drama.episodesCount}",
              selected = rangeIndex == 1,
              onClick = { viewModel.setEpisodeRangeIndex(1) }
            )
          }
        }
      }
    }

    // Grid representing episodes list using container-based styling
    item {
      val isRangeOne = rangeIndex == 0
      val episodeStart = if (isRangeOne) 1 else 31
      val episodeEnd = if (isRangeOne) {
        minOf(30, drama.episodesCount)
      } else {
        drama.episodesCount
      }

      val episodeNumbers = (episodeStart..episodeEnd).toList()

      Column(
        modifier = Modifier
          .fillMaxWidth()
          .glassBackground(24.dp)
          .glassBorder(24.dp)
          .padding(16.dp)
      ) {
        // Render 3 column symmetrical layout
        val chunkedEpisodes = episodeNumbers.chunked(3)
        chunkedEpisodes.forEach { rowEpisodes ->
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            rowEpisodes.forEach { number ->
              val isActive = drama.lastPlayedEpisode == number
              EpisodeCellCard(
                episodeNumber = number,
                isActive = isActive,
                modifier = Modifier.weight(1f),
                onClick = { viewModel.playEpisode(drama.id, number) }
              )
            }
            // Filler cells for correct alignment
            if (rowEpisodes.size < 3) {
              repeat(3 - rowEpisodes.size) {
                Spacer(modifier = Modifier.weight(1f))
              }
            }
          }
        }
      }
    }

    item {
      Spacer(modifier = Modifier.height(40.dp))
    }
  }
}

@Composable
fun MetadataBadge(text: String) {
  Box(
    modifier = Modifier
      .background(Color.White.copy(alpha = 0.08f), RoundedCornerShape(8.dp))
      .padding(horizontal = 12.dp, vertical = 6.dp)
  ) {
    Text(
      text = text,
      color = Color.White.copy(alpha = 0.7f),
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium)
    )
  }
}

@Composable
fun DetailActionButton(
  label: String,
  icon: ImageVector,
  tag: String,
  iconTint: Color = Color.White,
  modifier: Modifier = Modifier,
  onClick: () -> Unit
) {
  Column(
    modifier = modifier
      .testTag(tag)
      .height(72.dp)
      .glassBackground(16.dp)
      .glassBorder(16.dp)
      .clickable { onClick() }
      .padding(8.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center
  ) {
    Icon(
      imageVector = icon,
      contentDescription = label,
      tint = iconTint,
      modifier = Modifier.size(24.dp)
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
      color = Color.White.copy(alpha = 0.8f)
    )
  }
}

@Composable
fun RangeChip(label: String, selected: Boolean, onClick: () -> Unit) {
  Box(
    modifier = Modifier
      .clip(RoundedCornerShape(16.dp))
      .background(if (selected) Color(0xFF00DAF3).copy(alpha = 0.1f) else Color.White.copy(alpha = 0.05f))
      .border(
        width = 1.dp,
        color = if (selected) Color(0xFF00DAF3) else Color.White.copy(alpha = 0.1f),
        shape = RoundedCornerShape(16.dp)
      )
      .clickable { onClick() }
      .padding(horizontal = 14.dp, vertical = 6.dp)
  ) {
    Text(
      text = label,
      color = if (selected) Color(0xFF00DAF3) else Color.White.copy(alpha = 0.6f),
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
    )
  }
}

@Composable
fun EpisodeCellCard(episodeNumber: Int, isActive: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
  val scale = remember { Animatable(1f) }
  val scope = rememberCoroutineScope()

  Box(
    modifier = modifier
      .testTag("episode_btn_$episodeNumber")
      .aspectRatio(1.8f)  // Matches aspect-ratio locked layouts
      .clip(RoundedCornerShape(12.dp))
      .background(
        if (isActive) Color(0xFF00DAF3) else Color.White.copy(alpha = 0.05f)
      )
      .border(
        width = 1.dp,
        color = if (isActive) Color(0xFF00DAF3) else Color.White.copy(alpha = 0.07f),
        shape = RoundedCornerShape(12.dp)
      )
      .clickable {
        scope.launch {
          scale.animateTo(0.95f, animationSpec = spring())
          scale.animateTo(1f, animationSpec = spring())
          onClick()
        }
      }
      .padding(4.dp),
    contentAlignment = Alignment.Center
  ) {
    Text(
      text = "第${episodeNumber}集",
      style = MaterialTheme.typography.bodyMedium.copy(
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp
      ),
      color = if (isActive) Color(0xFF001F24) else Color.White.copy(alpha = 0.8f)
    )
  }
}

// Simulated active sliding metadata video player overlay card
@Composable
fun SimulatedPlayerCard(drama: DramaEntity, onClose: () -> Unit) {
  var isPlayingState by remember { mutableStateOf(true) }
  var progressFloat by remember { mutableStateOf(0.4f) }

  // Simulated progress auto-increaser
  LaunchedEffect(isPlayingState) {
    if (isPlayingState) {
      while (progressFloat < 1.0f) {
        delay(1200)
        progressFloat += 0.015f
      }
    }
  }

  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .padding(16.dp)
      .glassBackground(24.dp)
      .glassBorder(24.dp),
    color = Color(0xFF1E1F21).copy(alpha = 0.95f),
    shape = RoundedCornerShape(24.dp)
  ) {
    Column(modifier = Modifier.padding(20.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier = Modifier
              .size(10.dp)
              .background(Color(0xFF00DAF3), CircleShape)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "正在热播: ${drama.title} - 第${drama.lastPlayedEpisode}集",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = Color.White
          )
        }
        IconButton(
          onClick = onClose,
          modifier = Modifier.size(32.dp)
        ) {
          Icon(Icons.Default.Close, contentDescription = "Close player", tint = Color.Gray)
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      // Simulated Seek Bar Progress
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "12:15",
          style = MaterialTheme.typography.labelSmall,
          color = Color.Gray
        )
        Slider(
          value = progressFloat,
          onValueChange = { progressFloat = it },
          modifier = Modifier
            .weight(1f)
            .padding(horizontal = 8.dp),
          colors = SliderDefaults.colors(
            thumbColor = Color(0xFF00DAF3),
            activeTrackColor = Color(0xFF00DAF3),
            inactiveTrackColor = Color.White.copy(alpha = 0.1f)
          )
        )
        Text(
          text = "35:00",
          style = MaterialTheme.typography.labelSmall,
          color = Color.Gray
        )
      }

      Spacer(modifier = Modifier.height(4.dp))

      // Player interactive control actions
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
      ) {
        IconButton(
          onClick = {
            if (progressFloat > 0.05f) progressFloat -= 0.05f
          }
        ) {
          Icon(
            imageVector = Icons.Default.PlayArrow,
            contentDescription = "Rewind",
            tint = Color.White,
            modifier = Modifier.size(28.dp)
          )
        }
        Spacer(modifier = Modifier.width(16.dp))
        IconButton(
          onClick = { isPlayingState = !isPlayingState },
          modifier = Modifier
            .size(48.dp)
            .background(Color(0xFF00DAF3), CircleShape)
        ) {
          if (isPlayingState) {
            Row(
              horizontalArrangement = Arrangement.spacedBy(4.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Box(modifier = Modifier.size(4.dp, 16.dp).background(Color(0xFF001F24)))
              Box(modifier = Modifier.size(4.dp, 16.dp).background(Color(0xFF001F24)))
            }
          } else {
            Icon(
              imageVector = Icons.Default.PlayArrow,
              contentDescription = "Play",
              tint = Color(0xFF001F24),
              modifier = Modifier.size(24.dp)
            )
          }
        }
        Spacer(modifier = Modifier.width(16.dp))
        IconButton(
          onClick = {
            if (progressFloat < 0.95f) progressFloat += 0.05f
          }
        ) {
          Icon(
            imageVector = Icons.Default.PlayArrow, // Forward representation
            contentDescription = "Forward",
            tint = Color.White,
            modifier = Modifier.size(28.dp)
          )
        }
      }
    }
  }
}

// 5. Profile / Settings Screen
@Composable
fun ProfileScreen(viewModel: DramaViewModel) {
  val favorites by viewModel.favoriteDramas.collectAsStateWithLifecycle()

  Column(
    modifier = Modifier
      .fillMaxSize()
      .statusBarsPadding()
      .padding(horizontal = 24.dp),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Spacer(modifier = Modifier.height(28.dp))

    // Profile Glass Avatar Box
    Box(
      modifier = Modifier
        .size(90.dp)
        .glassBackground(45.dp)
        .glassBorder(45.dp),
      contentAlignment = Alignment.Center
    ) {
      Icon(
        imageVector = Icons.Default.Person,
        contentDescription = "User Avatar",
        tint = Color(0xFF00DAF3),
        modifier = Modifier.size(48.dp)
      )
    }

    Spacer(modifier = Modifier.height(16.dp))

    Text(
      text = "侠客极客",
      style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
      color = Color.White
    )
    Text(
      text = "VIP 会员 | 尊享超清画质",
      style = MaterialTheme.typography.labelSmall,
      color = Color(0xFFFFB5A0)
    )

    Spacer(modifier = Modifier.height(28.dp))

    // User Watch / Favorites Summary Card
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .glassBackground(16.dp)
        .glassBorder(16.dp)
        .padding(16.dp),
      horizontalArrangement = Arrangement.SpaceAround
    ) {
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
          text = "${favorites.size}",
          style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = Color(0xFF00DAF3))
        )
        Text(
          text = "我的收藏",
          style = MaterialTheme.typography.bodyMedium,
          color = Color.Gray
        )
      }
      Box(
        modifier = Modifier
          .height(40.dp)
          .width(1.dp)
          .background(Color.White.copy(alpha = 0.1f))
      )
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
          text = "128 小时",
          style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = Color(0xFF00DAF3))
        )
        Text(
          text = "累计观影",
          style = MaterialTheme.typography.bodyMedium,
          color = Color.Gray
        )
      }
    }

    Spacer(modifier = Modifier.height(28.dp))

    // Settings Interactive Buttons
    Column(
      modifier = Modifier.fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      ProfileSettingRow(
        title = "清除播放缓存 / 重置历史",
        icon = Icons.Default.Delete,
        onClick = { viewModel.clearWatchHistory() }
      )
      ProfileSettingRow(
        title = "画质设置 (当前: 4K 蓝光)",
        icon = Icons.Default.List,
        onClick = { viewModel.clearMessage() }
      )
      ProfileSettingRow(
        title = "关于九天剧场 (Ver 1.8.2)",
        icon = Icons.Default.Info,
        onClick = { viewModel.clearMessage() }
      )
    }
  }
}

@Composable
fun ProfileSettingRow(title: String, icon: ImageVector, onClick: () -> Unit) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .height(56.dp)
      .glassBackground(12.dp)
      .glassBorder(12.dp)
      .clickable { onClick() }
      .padding(horizontal = 16.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Icon(
        imageVector = icon,
        contentDescription = title,
        tint = Color(0xFF00DAF3),
        modifier = Modifier.size(20.dp)
      )
      Spacer(modifier = Modifier.width(16.dp))
      Text(
        text = title,
        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
        color = Color.White
      )
    }
    Icon(
      imageVector = Icons.Default.PlayArrow,
      contentDescription = "Arrow right",
      tint = Color.Gray,
      modifier = Modifier.size(16.dp)
    )
  }
}
