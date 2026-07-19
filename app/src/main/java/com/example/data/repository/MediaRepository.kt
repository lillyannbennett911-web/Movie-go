package com.example.data.repository

import android.content.Context
import com.example.data.local.DownloadDao
import com.example.data.local.DownloadEntity
import com.example.data.model.CaptionLine
import com.example.data.model.MediaItem
import com.example.data.model.MediaType
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

class MediaRepository(private val downloadDao: DownloadDao) {

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val captionListType = Types.newParameterizedType(List::class.java, CaptionLine::class.java)
    private val captionListAdapter = moshi.adapter<List<CaptionLine>>(captionListType)

    // --- Preloaded Global Media Catalog ---
    val preloadedCatalog: List<MediaItem> = listOf(
        // Movies
        MediaItem(
            id = "movie_paris_romance",
            title = "The Paris Romance",
            type = MediaType.MOVIE,
            description = "A heartwarming tale of an artist and a traveler who meet unexpectedly on the banks of the River Seine in autumn.",
            language = "French",
            languageCode = "fr",
            duration = "1h 45m",
            year = "2024",
            genre = "Romance, Drama",
            country = "France",
            primaryColorHex = "#FF4E3629", // Warm copper/brown
            secondaryColorHex = "#FF1A100C",
            originalCaptions = listOf(
                CaptionLine(1, 1000, 4000, "Bonjour mon amour, comment tu vas?"),
                CaptionLine(2, 6000, 10000, "Je t'attendais près du fleuve Seine."),
                CaptionLine(3, 12000, 17000, "Regarde ces lumières de la Tour Eiffel, c'est magnifique."),
                CaptionLine(4, 19000, 24000, "Promets-moi que nous reviendrons ici un jour.")
            )
        ),
        MediaItem(
            id = "movie_tokyo_neon",
            title = "Tokyo Neon Dreams",
            type = MediaType.MOVIE,
            description = "In a futuristic, cyber-holographic Tokyo, a rebel hacker must uncover a truth locked inside the city's main terminal.",
            language = "Japanese",
            languageCode = "ja",
            duration = "2h 10m",
            year = "2025",
            genre = "Sci-Fi, Cyberpunk",
            country = "Japan",
            primaryColorHex = "#FF1A0033", // Royal Violet
            secondaryColorHex = "#FF080014",
            originalCaptions = listOf(
                CaptionLine(1, 1000, 4000, "この街のネオンは眠らないね。"),
                CaptionLine(2, 6000, 10000, "約束の場所で待っているよ、急いで。"),
                CaptionLine(3, 12000, 17000, "未来は自分たちの手で変えられる。"),
                CaptionLine(4, 19000, 24000, "ありがとう、君がいてくれてよかった。")
            )
        ),
        MediaItem(
            id = "movie_andean_mystics",
            title = "Andean Mystics",
            type = MediaType.MOVIE,
            description = "A stunning visual documentary exploring the ancient, hidden trails and spiritual secrets of the Peruvian Andes.",
            language = "Spanish",
            languageCode = "es",
            duration = "1h 15m",
            year = "2023",
            genre = "Documentary, Nature",
            country = "Peru",
            primaryColorHex = "#FF1C352D", // Forest emerald
            secondaryColorHex = "#FF0B1411",
            originalCaptions = listOf(
                CaptionLine(1, 1000, 4000, "El viento sopla fuerte sobre las montañas sagradas."),
                CaptionLine(2, 6000, 10000, "Los ancestros nos guían a través de la tormenta."),
                CaptionLine(3, 12000, 17000, "Debemos proteger el secreto del templo dorado."),
                CaptionLine(4, 19000, 24000, "Mira el cóndor volar, es libre al fin.")
            )
        ),

        // TV Shows
        MediaItem(
            id = "show_seoul_food",
            title = "Seoul Street Odyssey",
            type = MediaType.SHOW,
            description = "Discover the vibrant culinary night markets of South Korea, from sizzling tteokbokki to crispy hotteok.",
            language = "Korean",
            languageCode = "ko",
            duration = "45m / Ep",
            year = "2024",
            genre = "Food, Travel",
            country = "South Korea",
            primaryColorHex = "#FF5C1D24", // Crimson Rose
            secondaryColorHex = "#FF1C090B",
            originalCaptions = listOf(
                CaptionLine(1, 1000, 4000, "서울 밤시장에 오신 것을 환영합니다!"),
                CaptionLine(2, 6000, 10000, "여기 이 떡볶이는 정말 맵고 맛있어요."),
                CaptionLine(3, 12000, 17000, "음식은 사람들을 하나로 묶는 마법이 있습니다.")
            )
        ),
        MediaItem(
            id = "show_berlin_synth",
            title = "Berlin Synth Underground",
            type = MediaType.SHOW,
            description = "Three young music producers struggle to launch their revolutionary synthesizer beats in Berlin's iconic concrete club scene.",
            language = "German",
            languageCode = "de",
            duration = "50m / Ep",
            year = "2025",
            genre = "Music, Drama",
            country = "Germany",
            primaryColorHex = "#FF2D3142", // Industrial steel
            secondaryColorHex = "#FF0F1116",
            originalCaptions = listOf(
                CaptionLine(1, 1000, 4000, "Der Beat muss perfekt mit dem Bass vibrieren."),
                CaptionLine(2, 6000, 10000, "Wir haben heute Abend die ganze Tanzfläche gemietet."),
                CaptionLine(3, 12000, 17000, "In diesem Club ist jeder frei, er selbst zu sein.")
            )
        ),

        // Live Streams
        MediaItem(
            id = "live_global_news",
            title = "Global News HD",
            type = MediaType.LIVESTREAM,
            description = "24/7 International news broadcast, streaming live breaking alerts, financial trends, and current affairs from across the globe.",
            language = "English",
            languageCode = "en",
            duration = "Live",
            year = "Live",
            genre = "News, Live",
            country = "United States",
            isLive = true,
            primaryColorHex = "#001A3E", // Deep News Blue
            secondaryColorHex = "#000B1B",
            originalCaptions = listOf(
                CaptionLine(1, 1000, 4500, "Welcome to the Global News network live from San Francisco."),
                CaptionLine(2, 5000, 9500, "Breaking: Heavy rains hit the coastline of northern California."),
                CaptionLine(3, 10000, 14500, "Local authorities advise citizens to secure their homes.")
            )
        ),
        MediaItem(
            id = "live_euro_sports",
            title = "Euro Sports LIVE",
            type = MediaType.LIVESTREAM,
            description = "Live premium sports commentary, matches, interviews, and tournament analytics representing soccer, cycling, and motorsports.",
            language = "Spanish",
            languageCode = "es",
            duration = "Live",
            year = "Live",
            genre = "Sports, Live",
            country = "Spain",
            isLive = true,
            primaryColorHex = "#400D00", // Athletics Brick/Rust
            secondaryColorHex = "#140400",
            originalCaptions = listOf(
                CaptionLine(1, 1000, 4000, "¡Bienvenidos a la transmisión en vivo de la gran final de copa!"),
                CaptionLine(2, 6000, 10000, "El delantero estrella se prepara para lanzar el penal decisivo."),
                CaptionLine(3, 12000, 17000, "La afición ruge en el estadio con una pasión inigualable.")
            )
        )
    )

    // --- Local Downloads Flow via Room ---

    val allDownloads: Flow<List<MediaItem>> = downloadDao.getAllDownloads().map { entities ->
        entities.map { entity ->
            val cachedCaptions = try {
                if (entity.cachedCaptionsJson.isNotEmpty()) {
                    captionListAdapter.fromJson(entity.cachedCaptionsJson) ?: emptyList()
                } else {
                    emptyList()
                }
            } catch (e: Exception) {
                emptyList()
            }

            MediaItem(
                id = entity.id,
                title = entity.title,
                type = MediaType.valueOf(entity.type),
                posterUrl = entity.posterUrl,
                videoUrl = entity.videoUrl,
                description = entity.description,
                language = entity.language,
                languageCode = entity.languageCode,
                duration = entity.duration,
                year = entity.year,
                genre = entity.genre,
                isLive = false,
                country = "Downloaded",
                originalCaptions = cachedCaptions,
                primaryColorHex = entity.primaryColorHex,
                secondaryColorHex = entity.secondaryColorHex
            )
        }
    }

    /**
     * Checks if a specific media item is currently downloaded.
     */
    fun isDownloadedFlow(id: String): Flow<Boolean> = downloadDao.isDownloadedFlow(id)

    /**
     * Simulates downloading a media item, emitting a progress percentage (0 to 100).
     * Once it reaches 100%, the item is persisted to the local Room database with a simulated size.
     */
    fun startSimulatedDownload(item: MediaItem) = flow {
        emit(0)
        val mockSteps = listOf(15, 30, 48, 65, 82, 95, 100)
        for (step in mockSteps) {
            delay(400) // Simulates download network activity
            emit(step)
        }

        // Complete! Serialize current captions & save
        val captionsJson = try {
            captionListAdapter.toJson(item.originalCaptions)
        } catch (e: Exception) {
            ""
        }

        val entity = DownloadEntity(
            id = item.id,
            title = item.title,
            type = item.type.name,
            posterUrl = item.posterUrl,
            videoUrl = "file:///android_asset/local_downloads/${item.id}.mp4", // Simulated offline storage path
            description = item.description,
            language = item.language,
            languageCode = item.languageCode,
            duration = item.duration,
            year = item.year,
            genre = item.genre,
            primaryColorHex = item.primaryColorHex,
            secondaryColorHex = item.secondaryColorHex,
            fileSize = when (item.type) {
                MediaType.MOVIE -> "420 MB"
                MediaType.SHOW -> "210 MB"
                MediaType.LIVESTREAM -> "0 MB" // Not downloadable generally
            },
            localFilePath = "/data/user/0/com.aistudio.globeflix/files/downloads/${item.id}.mp4",
            cachedCaptionsJson = captionsJson
        )

        downloadDao.insertDownload(entity)
    }

    /**
     * Removes a downloaded item from local storage.
     */
    suspend fun removeDownload(id: String) {
        downloadDao.deleteDownloadById(id)
    }
}
