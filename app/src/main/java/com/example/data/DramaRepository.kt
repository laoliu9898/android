package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class DramaRepository(private val dramaDao: DramaDao) {
  val allDramas: Flow<List<DramaEntity>> = dramaDao.getAllDramas()

  fun getDramaById(id: String): Flow<DramaEntity?> {
    return dramaDao.getDramaByIdFlow(id)
  }

  suspend fun updateFavorite(id: String, isFavorite: Boolean) {
    dramaDao.updateFavorite(id, isFavorite)
  }

  suspend fun updateLastPlayedEpisode(id: String, episode: Int) {
    dramaDao.updateLastPlayedEpisode(id, episode)
  }

  suspend fun checkAndSeedDatabase() {
    val currentList = allDramas.first()
    if (currentList.isEmpty()) {
      val defaultList = listOf(
        DramaEntity(
          id = "longpojiutian",
          title = "龙破九天",
          year = "2026",
          region = "中国",
          episodesCount = 37,
          description = "故事发生在一个幻想中的武侠世界，这个世界普通人可以通过不断习武修炼内功，激发自身精神与身体上的潜能。故事主人公林辰，是一个出身平凡，追求习武极限、不畏重重艰险，在不断的奇遇中揭开远古神魔破天真相的传奇冒险大作。",
          imageUrl = "https://images.unsplash.com/photo-1578632767115-351597cf2477?w=600&q=80",
          isFavorite = false,
          lastPlayedEpisode = 10
        ),
        DramaEntity(
          id = "xianzunrushi",
          title = "仙尊入世",
          year = "2025",
          region = "中国",
          episodesCount = 40,
          description = "讲述了仙界至尊在面对浩劫时选择转世修行，重回人间。在历经无数爱恨情仇和血雨风腥之后，顿悟仙道真谛，重整三界，还天下太平的荡气回肠故事。",
          imageUrl = "https://images.unsplash.com/photo-1534447677768-be436bb09401?w=600&q=80",
          isFavorite = true,
          lastPlayedEpisode = 3
        ),
        DramaEntity(
          id = "taiguzhizun",
          title = "太古至尊",
          year = "2025",
          region = "中国",
          episodesCount = 50,
          description = "在一个强者为尊、神魔并立的浩瀚圣界，少年叶鸿因血脉废弃惨遭家族抛弃。在一块神秘太古荒碑的指引下，开创神魔双修，横扫诸天神域。",
          imageUrl = "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=600&q=80",
          isFavorite = false,
          lastPlayedEpisode = 1
        ),
        DramaEntity(
          id = "jiuxiaohanyewan",
          title = "九霄寒夜暖",
          year = "2024",
          region = "中国",
          episodesCount = 36,
          description = "古风悬疑探案大剧。讲述了乾国古怪巡卫苏玖儿与冷峻乾少帅寒狰在一起桩桩离奇诡异的命案中携手并肩，共同解开两族宿命纠葛的甜蜜探案物语。",
          imageUrl = "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=600&q=80",
          isFavorite = true,
          lastPlayedEpisode = 18
        )
      )
      dramaDao.insertDramas(defaultList)
    }
  }
}
