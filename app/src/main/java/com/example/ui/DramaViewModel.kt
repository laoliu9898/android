package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.DramaEntity
import com.example.data.DramaRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class DramaViewModel(application: Application) : AndroidViewModel(application) {
  private val repository: DramaRepository

  init {
    val db = AppDatabase.getDatabase(application)
    repository = DramaRepository(db.dramaDao())
    viewModelScope.launch {
      repository.checkAndSeedDatabase()
    }
  }

  // Bottom Navigation tabs: 0 = Home, 1 = Search, 2 = My List, 3 = Profile
  private val _currentTab = MutableStateFlow(2) // Default to My List as shown in the screenshot
  val currentTab: StateFlow<Int> = _currentTab.asStateFlow()

  // All dramas from db
  val allDramas: StateFlow<List<DramaEntity>> = repository.allDramas
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  // Favorites
  val favoriteDramas: StateFlow<List<DramaEntity>> = repository.allDramas
    .map { list -> list.filter { it.isFavorite } }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  // Search Screen
  private val _searchQuery = MutableStateFlow("")
  val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

  val searchResults: StateFlow<List<DramaEntity>> = combine(allDramas, _searchQuery) { dramas, query ->
    if (query.isBlank()) {
      dramas
    } else {
      dramas.filter { it.title.contains(query, ignoreCase = true) || it.description.contains(query, ignoreCase = true) }
    }
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  // Active Drama ID for Detail Screen (null means we show the list/home)
  private val _selectedDramaId = MutableStateFlow<String?>("longpojiutian") // Default to "龙破九天"
  val selectedDramaId: StateFlow<String?> = _selectedDramaId.asStateFlow()

  val selectedDrama: StateFlow<DramaEntity?> = _selectedDramaId.flatMapLatest { id ->
    if (id == null) flowOf(null) else repository.getDramaById(id)
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

  // Range selector: 0 for 1-30, 1 for 31-37 (for 龙破九天, can adapt based on drama size)
  private val _episodeRangeIndex = MutableStateFlow(0)
  val episodeRangeIndex: StateFlow<Int> = _episodeRangeIndex.asStateFlow()

  // Currently playing animation overlay/status
  private val _isPlaying = MutableStateFlow(false)
  val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

  // Message toaster/banner helper
  private val _uiMessage = MutableStateFlow<String?>(null)
  val uiMessage: StateFlow<String?> = _uiMessage.asStateFlow()

  fun setTab(index: Int) {
    _currentTab.value = index
    // If navigating to other tabs, we can optionally clear detail view to return or keep it
    if (index != 2) {
      _selectedDramaId.value = null
    } else {
      // Return to 龙破九天 default detail when clicking "My List"
      _selectedDramaId.value = "longpojiutian"
    }
  }

  fun selectDrama(id: String?) {
    _selectedDramaId.value = id
    _currentTab.value = 2 // Move context to detail view under My List frame
    _episodeRangeIndex.value = 0
  }

  fun updateSearchQuery(query: String) {
    _searchQuery.value = query
  }

  fun setEpisodeRangeIndex(index: Int) {
    _episodeRangeIndex.value = index
  }

  fun toggleFavorite(id: String, currentVal: Boolean) {
    viewModelScope.launch {
      repository.updateFavorite(id, !currentVal)
      _uiMessage.value = if (!currentVal) "已加入收藏" else "已取消收藏"
    }
  }

  fun playEpisode(id: String, episodeNumber: Int) {
    viewModelScope.launch {
      repository.updateLastPlayedEpisode(id, episodeNumber)
      _isPlaying.value = true
      _uiMessage.value = "正在播放：第${episodeNumber}集"
    }
  }

  fun setPlayingState(playing: Boolean) {
    _isPlaying.value = playing
  }

  fun clearMessage() {
    _uiMessage.value = null
  }

  // Clear history/cache simulator
  fun clearWatchHistory() {
    viewModelScope.launch {
      // Simulates clearing and resetting drama episodes
      allDramas.value.forEach { drama ->
        repository.updateLastPlayedEpisode(drama.id, 1)
      }
      _uiMessage.value = "已清空播放历史"
    }
  }
}
