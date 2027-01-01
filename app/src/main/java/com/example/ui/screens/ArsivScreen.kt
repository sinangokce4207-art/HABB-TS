package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BookItem
import com.example.data.model.BookStatus
import com.example.data.model.EnglishWordItem
import com.example.data.model.JournalEntry
import com.example.data.model.LatinTermItem
import com.example.data.model.MediaStatus
import com.example.data.model.MediaType
import com.example.data.model.MovieItem
import com.example.data.model.ProductivityTag
import com.example.data.stats.StatsCalculator
import com.example.ui.components.FlashcardSource
import com.example.ui.components.FlashcardStudyModal
import com.example.ui.components.HabitatCard
import com.example.ui.components.HabitatPillButton
import com.example.ui.components.HabitatTextField
import com.example.ui.components.tabular
import com.example.ui.theme.LocalHabitatColors
import com.example.ui.viewmodel.ArchiveTab
import com.example.ui.viewmodel.ConceptsSubMode
import com.example.ui.viewmodel.HabitatUiState
import com.example.util.DateUtils
import com.example.util.ImageUtils
import java.util.Locale
import kotlin.math.roundToInt

private enum class CultureFilter(val labelBook: String, val labelMovie: String) {
    ALL("Tümü", "Tümü"),
    IN_PROGRESS("Okunuyor", "İzleniyor"),
    FINISHED("Bitti", "Bitti")
}

@Composable
fun ArsivScreen(
    state: HabitatUiState,
    onSelectSubTab: (ArchiveTab) -> Unit,
    onSelectConceptsSubMode: (ConceptsSubMode) -> Unit,
    onSaveBook: (String?, String, String, Int, Int, BookStatus, String, Float?, String, String, String) -> Unit,
    onDeleteBook: (String) -> Unit,
    onSaveMovie: (String?, String, String, MediaType, MediaStatus, String, Float?, String, String, String) -> Unit,
    onDeleteMovie: (String) -> Unit,
    onSaveWord: (String?, String, String, String, String) -> Unit,
    onDeleteWord: (String) -> Unit,
    onSaveLatinTerm: (String?, String, String, String, String, String) -> Unit,
    onDeleteLatinTerm: (String) -> Unit,
    onSelectPlanWeek: (String) -> Unit,
    onSaveWeeklyPlan: (String, String, String, String, String, ProductivityTag, String, Boolean) -> Unit,
    onSaveJournal: (String, String) -> Unit,
    onSaveYearlyGoals: (Int, Int) -> Unit,
    onRecordFlashcardReview: (Boolean, String, Boolean) -> Unit,
    onCompleteFlashcardSession: (Int, Int) -> Unit,
    onSaveTimeCapsule: (String?, String, String, String) -> Unit,
    onOpenTimeCapsule: (String) -> Unit,
    onDeleteTimeCapsule: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalHabitatColors.current
    var searchQuery by remember { mutableStateOf("") }
    var showCreateBook by remember { mutableStateOf(false) }
    var editingBook by remember { mutableStateOf<BookItem?>(null) }
    var viewingBook by remember { mutableStateOf<BookItem?>(null) }

    var showCreateMovie by remember { mutableStateOf(false) }
    var editingMovie by remember { mutableStateOf<MovieItem?>(null) }
    var viewingMovie by remember { mutableStateOf<MovieItem?>(null) }

    var showCreateWord by remember { mutableStateOf(false) }
    var editingWord by remember { mutableStateOf<EnglishWordItem?>(null) }

    var showCreateLatin by remember { mutableStateOf(false) }
    var editingLatin by remember { mutableStateOf<LatinTermItem?>(null) }

    var showGoalDialog by remember { mutableStateOf(false) }
    var showFlashcardModal by remember { mutableStateOf(false) }
    var showCreateCapsule by remember { mutableStateOf(false) }

    val primaryAddLabel = when (state.archiveTab) {
        ArchiveTab.BOOKS -> "Yeni Kitap Ekle"
        ArchiveTab.MOVIES -> "Yeni Film / Dizi"
        ArchiveTab.CONCEPTS -> if (state.conceptsSubMode == ConceptsSubMode.ENGLISH_WORDS) "Yeni Kelime" else "Yeni Terim"
        ArchiveTab.WEEKLY_PLAN -> null
        ArchiveTab.JOURNAL -> null
        ArchiveTab.TIME_CAPSULE -> "Yeni Kapsül"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Header Row (Title + Search + Primary Add CTA)
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val isWideHeader = maxWidth >= 680.dp
            if (isWideHeader) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "ARŞİV & KÜLTÜR",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp
                        ),
                        color = c.textPrimary
                    )
                    Spacer(Modifier.weight(0.25f))
                    HabitatTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = "",
                        placeholder = "Kitap, film, dizi veya kelime ara...",
                        modifier = Modifier.weight(1f)
                    )
                    if (primaryAddLabel != null) {
                        HabitatPillButton(
                            text = primaryAddLabel,
                            solidAccent = true,
                            onClick = {
                                when (state.archiveTab) {
                                    ArchiveTab.BOOKS -> showCreateBook = true
                                    ArchiveTab.MOVIES -> showCreateMovie = true
                                    ArchiveTab.CONCEPTS -> {
                                        if (state.conceptsSubMode == ConceptsSubMode.ENGLISH_WORDS) showCreateWord = true
                                        else showCreateLatin = true
                                    }
                                    ArchiveTab.TIME_CAPSULE -> showCreateCapsule = true
                                    else -> Unit
                                }
                            },
                            modifier = Modifier.testTag("archive_primary_add_button"),
                            leadingIcon = {
                                Icon(Icons.Default.Add, contentDescription = null, tint = c.onAccent, modifier = Modifier.size(16.dp))
                            }
                        )
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "ARŞİV & KÜLTÜR",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.6.sp
                            ),
                            color = c.textPrimary
                        )
                        if (primaryAddLabel != null) {
                            HabitatPillButton(
                                text = primaryAddLabel,
                                solidAccent = true,
                                onClick = {
                                    when (state.archiveTab) {
                                        ArchiveTab.BOOKS -> showCreateBook = true
                                        ArchiveTab.MOVIES -> showCreateMovie = true
                                        ArchiveTab.CONCEPTS -> {
                                            if (state.conceptsSubMode == ConceptsSubMode.ENGLISH_WORDS) showCreateWord = true
                                            else showCreateLatin = true
                                        }
                                        ArchiveTab.TIME_CAPSULE -> showCreateCapsule = true
                                        else -> Unit
                                    }
                                },
                                modifier = Modifier.testTag("archive_primary_add_button"),
                                leadingIcon = {
                                    Icon(Icons.Default.Add, contentDescription = null, tint = c.onAccent, modifier = Modifier.size(16.dp))
                                }
                            )
                        }
                    }
                    if (state.archiveTab != ArchiveTab.WEEKLY_PLAN) {
                        HabitatTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            label = "",
                            placeholder = "Ara..."
                        )
                    }
                }
            }
        }

        // 5 Sub-Tabs Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ArchiveTab.entries.forEach { subTab ->
                val selected = subTab == state.archiveTab
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (selected) c.accentTint else c.bgCardSubtle)
                        .border(1.dp, if (selected) c.accent else c.border, RoundedCornerShape(8.dp))
                        .clickable { onSelectSubTab(subTab) }
                        .testTag("archive_subtab_${subTab.name.lowercase()}")
                        .padding(horizontal = 13.dp, vertical = 9.dp)
                ) {
                    Text(
                        text = subTab.labelTr,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                        ),
                        color = if (selected) c.accent else c.textSecondary
                    )
                }
            }
        }

        // Main Content Body
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            when (state.archiveTab) {
                ArchiveTab.BOOKS -> BooksCultureShelfSection(
                    books = state.books,
                    query = searchQuery,
                    yearlyGoal = state.uiPrefs.yearlyBookGoal,
                    onOpenDetail = { viewingBook = it },
                    onEditGoal = { showGoalDialog = true }
                )
                ArchiveTab.MOVIES -> MoviesCultureShelfSection(
                    movies = state.movies,
                    query = searchQuery,
                    yearlyGoal = state.uiPrefs.yearlyMovieGoal,
                    onOpenDetail = { viewingMovie = it },
                    onEditGoal = { showGoalDialog = true }
                )
                ArchiveTab.CONCEPTS -> ConceptsArchiveSection(
                    subMode = state.conceptsSubMode,
                    onSelectSubMode = onSelectConceptsSubMode,
                    words = state.words,
                    latinTerms = state.latinTerms,
                    query = searchQuery,
                    onOpenFlashcards = { showFlashcardModal = true },
                    onEditWord = { editingWord = it },
                    onDeleteWord = onDeleteWord,
                    onEditLatin = { editingLatin = it },
                    onDeleteLatin = onDeleteLatinTerm
                )
                ArchiveTab.WEEKLY_PLAN -> WeeklyPlanArchiveSection(
                    state = state,
                    onSelectWeek = onSelectPlanWeek,
                    onSavePlan = onSaveWeeklyPlan
                )
                ArchiveTab.JOURNAL -> JournalArchiveSection(
                    journals = state.journals,
                    todayKey = state.todayKey,
                    query = searchQuery,
                    onSaveJournal = onSaveJournal
                )
                ArchiveTab.TIME_CAPSULE -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {
                    TimeCapsuleSection(
                        capsules = state.timeCapsules,
                        todayKey = state.todayKey,
                        onCreateNew = { showCreateCapsule = true },
                        onOpenCapsule = { cap -> onOpenTimeCapsule(cap.id) },
                        onDeleteCapsule = onDeleteTimeCapsule
                    )
                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    }

    // Dialogs & Detail Modals
    viewingBook?.let { b ->
        BookDetailModal(
            book = b,
            onEdit = {
                viewingBook = null
                editingBook = b
            },
            onDelete = {
                onDeleteBook(b.id)
                viewingBook = null
            },
            onDismiss = { viewingBook = null }
        )
    }

    if (showCreateBook || editingBook != null) {
        BookFormDialog(
            initial = editingBook,
            todayKey = state.todayKey,
            onDismiss = {
                showCreateBook = false
                editingBook = null
            },
            onSave = onSaveBook
        )
    }

    viewingMovie?.let { m ->
        MovieDetailModal(
            movie = m,
            onEdit = {
                viewingMovie = null
                editingMovie = m
            },
            onDelete = {
                onDeleteMovie(m.id)
                viewingMovie = null
            },
            onDismiss = { viewingMovie = null }
        )
    }

    if (showCreateMovie || editingMovie != null) {
        MovieFormDialog(
            initial = editingMovie,
            todayKey = state.todayKey,
            onDismiss = {
                showCreateMovie = false
                editingMovie = null
            },
            onSave = onSaveMovie
        )
    }

    if (showCreateWord || editingWord != null) {
        WordFormDialog(
            initial = editingWord,
            todayKey = state.todayKey,
            onDismiss = {
                showCreateWord = false
                editingWord = null
            },
            onSave = onSaveWord
        )
    }

    if (showCreateLatin || editingLatin != null) {
        LatinTermFormDialog(
            initial = editingLatin,
            todayKey = state.todayKey,
            onDismiss = {
                showCreateLatin = false
                editingLatin = null
            },
            onSave = onSaveLatinTerm
        )
    }

    if (showGoalDialog) {
        CultureGoalDialog(
            currentBookGoal = state.uiPrefs.yearlyBookGoal,
            currentMovieGoal = state.uiPrefs.yearlyMovieGoal,
            onDismiss = { showGoalDialog = false },
            onSave = onSaveYearlyGoals
        )
    }

    if (showFlashcardModal) {
        val defaultSource = when {
            state.words.isNotEmpty() && state.latinTerms.isNotEmpty() -> FlashcardSource.MIXED
            state.conceptsSubMode == ConceptsSubMode.LATIN_TERMS -> FlashcardSource.LATIN
            else -> FlashcardSource.ENGLISH
        }
        FlashcardStudyModal(
            words = state.words,
            latinTerms = state.latinTerms,
            initialSource = defaultSource,
            onRecordReview = onRecordFlashcardReview,
            onCompleteSession = onCompleteFlashcardSession,
            onDismiss = { showFlashcardModal = false }
        )
    }

    if (showCreateCapsule) {
        CreateTimeCapsuleDialog(
            todayKey = state.todayKey,
            onDismiss = { showCreateCapsule = false },
            onSave = { title, content, unlockDateKey ->
                onSaveTimeCapsule(null, title, content, unlockDateKey)
            }
        )
    }
}

@Composable
private fun BooksCultureShelfSection(
    books: List<BookItem>,
    query: String,
    yearlyGoal: Int,
    onOpenDetail: (BookItem) -> Unit,
    onEditGoal: () -> Unit
) {
    val c = LocalHabitatColors.current
    var filter by remember { mutableStateOf(CultureFilter.ALL) }

    val filtered = remember(books, query, filter) {
        books.filter { b ->
            val matchFilter = when (filter) {
                CultureFilter.ALL -> true
                CultureFilter.IN_PROGRESS -> b.status == BookStatus.READING
                CultureFilter.FINISHED -> b.status == BookStatus.FINISHED
            }
            val matchQuery = query.isBlank() ||
                b.title.contains(query, ignoreCase = true) ||
                b.author.contains(query, ignoreCase = true) ||
                b.genre.contains(query, ignoreCase = true) ||
                b.note.contains(query, ignoreCase = true)
            matchFilter && matchQuery
        }
    }

    val finishedCount = remember(books) { books.count { it.status == BookStatus.FINISHED } }
    val totalPages = remember(books) {
        books.sumOf { if (it.status == BookStatus.FINISHED && it.totalPages > 0) it.totalPages else it.readPages }
    }
    val ratedBooks = remember(books) { books.mapNotNull { it.rating } }
    val avgRating = remember(ratedBooks) { if (ratedBooks.isEmpty()) null else ratedBooks.average().toFloat() }
    val genreBreakdown = remember(books) {
        val grouped = books.map { it.genre.ifBlank { "Genel" } }.groupingBy { it }.eachCount()
        val total = books.size.coerceAtLeast(1)
        grouped.entries.sortedByDescending { it.value }.take(4).map { (g, cnt) ->
            g to ((cnt * 100f) / total).roundToInt()
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 860.dp
        val shelfCols = if (maxWidth >= 600.dp) 2 else 1

        if (isWide) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(0.68f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CultureFilterBar(
                        filter = filter,
                        isBook = true,
                        totalCount = books.size,
                        onSelect = { filter = it }
                    )
                    if (filtered.isEmpty()) {
                        EmptyArchiveCard(if (query.isBlank()) "Henüz kitap eklenmedi. Yeni kitap ekleyerek kültür rafını oluştur." else "Aramayla eşleşen kitap bulunamadı.")
                    } else {
                        filtered.chunked(shelfCols).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                rowItems.forEach { book ->
                                    BookShelfCard(
                                        book = book,
                                        onClick = { onOpenDetail(book) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                repeat(shelfCols - rowItems.size) { Spacer(Modifier.weight(1f)) }
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }

                CultureStatsCard(
                    title = "KÜLTÜR İSTATİSTİKLERİ",
                    metric1Label = "Toplam Okunan",
                    metric1Value = "$finishedCount Kitap",
                    metric2Label = "Toplam Sayfa",
                    metric2Value = "$totalPages",
                    metric3Label = "Ortalama Puan",
                    metric3Value = avgRating?.let { "${String.format(Locale.US, "%.1f", it)} / 5" } ?: "—",
                    metric4Label = "Aktif Okunan",
                    metric4Value = "${books.count { it.status == BookStatus.READING }} Kitap",
                    recentTitle = "Son Kitaplar",
                    recentItems = books.take(3).map { it.title to (it.rating?.let { r -> "★ ${String.format(Locale.US, "%.1f", r)}" } ?: it.status.labelTr) },
                    genreBreakdown = genreBreakdown,
                    goalCurrent = finishedCount,
                    goalTarget = yearlyGoal,
                    goalUnit = "Kitap",
                    onEditGoal = onEditGoal,
                    modifier = Modifier
                        .weight(0.32f)
                        .fillMaxHeight()
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CultureFilterBar(filter = filter, isBook = true, totalCount = books.size, onSelect = { filter = it })
                if (filtered.isEmpty()) {
                    EmptyArchiveCard(if (query.isBlank()) "Henüz kitap eklenmedi." else "Eşleşen kitap bulunamadı.")
                } else {
                    filtered.forEach { book ->
                        BookShelfCard(book = book, onClick = { onOpenDetail(book) }, modifier = Modifier.fillMaxWidth())
                    }
                }
                CultureStatsCard(
                    title = "KÜLTÜR İSTATİSTİKLERİ",
                    metric1Label = "Toplam Okunan",
                    metric1Value = "$finishedCount Kitap",
                    metric2Label = "Toplam Sayfa",
                    metric2Value = "$totalPages",
                    metric3Label = "Ortalama Puan",
                    metric3Value = avgRating?.let { "${String.format(Locale.US, "%.1f", it)} / 5" } ?: "—",
                    metric4Label = "Aktif Okunan",
                    metric4Value = "${books.count { it.status == BookStatus.READING }} Kitap",
                    recentTitle = "Son Kitaplar",
                    recentItems = books.take(3).map { it.title to (it.rating?.let { r -> "★ ${String.format(Locale.US, "%.1f", r)}" } ?: it.status.labelTr) },
                    genreBreakdown = genreBreakdown,
                    goalCurrent = finishedCount,
                    goalTarget = yearlyGoal,
                    goalUnit = "Kitap",
                    onEditGoal = onEditGoal,
                    scrollable = false,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun MoviesCultureShelfSection(
    movies: List<MovieItem>,
    query: String,
    yearlyGoal: Int,
    onOpenDetail: (MovieItem) -> Unit,
    onEditGoal: () -> Unit
) {
    var filter by remember { mutableStateOf(CultureFilter.ALL) }

    val filtered = remember(movies, query, filter) {
        movies.filter { m ->
            val matchFilter = when (filter) {
                CultureFilter.ALL -> true
                CultureFilter.IN_PROGRESS -> m.status == MediaStatus.WATCHING
                CultureFilter.FINISHED -> m.status == MediaStatus.FINISHED
            }
            val matchQuery = query.isBlank() ||
                m.title.contains(query, ignoreCase = true) ||
                m.director.contains(query, ignoreCase = true) ||
                m.genre.contains(query, ignoreCase = true) ||
                m.note.contains(query, ignoreCase = true)
            matchFilter && matchQuery
        }
    }

    val finishedCount = remember(movies) { movies.count { it.status == MediaStatus.FINISHED } }
    val filmCount = remember(movies) { movies.count { it.mediaType == MediaType.MOVIE } }
    val seriesCount = remember(movies) { movies.count { it.mediaType == MediaType.SERIES } }
    val ratings = remember(movies) { movies.mapNotNull { it.effectiveStarRating } }
    val avgRating = remember(ratings) { if (ratings.isEmpty()) null else ratings.average().toFloat() }
    val genreBreakdown = remember(movies) {
        val grouped = movies.map { it.genre.ifBlank { it.mediaType.labelTr } }.groupingBy { it }.eachCount()
        val total = movies.size.coerceAtLeast(1)
        grouped.entries.sortedByDescending { it.value }.take(4).map { (g, cnt) ->
            g to ((cnt * 100f) / total).roundToInt()
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 860.dp
        val shelfCols = if (maxWidth >= 600.dp) 2 else 1

        if (isWide) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(0.68f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CultureFilterBar(filter = filter, isBook = false, totalCount = movies.size, onSelect = { filter = it })
                    if (filtered.isEmpty()) {
                        EmptyArchiveCard(if (query.isBlank()) "Henüz film veya dizi eklenmedi." else "Aramayla eşleşen kayıt yok.")
                    } else {
                        filtered.chunked(shelfCols).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                rowItems.forEach { movie ->
                                    MovieShelfCard(
                                        movie = movie,
                                        onClick = { onOpenDetail(movie) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                repeat(shelfCols - rowItems.size) { Spacer(Modifier.weight(1f)) }
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }

                CultureStatsCard(
                    title = "KÜLTÜR İSTATİSTİKLERİ",
                    metric1Label = "Toplam İzlenen",
                    metric1Value = "$finishedCount Yapım",
                    metric2Label = "Film / Dizi",
                    metric2Value = "$filmCount / $seriesCount",
                    metric3Label = "Ortalama Puan",
                    metric3Value = avgRating?.let { "${String.format(Locale.US, "%.1f", it)} / 5" } ?: "—",
                    metric4Label = "Devam Eden",
                    metric4Value = "${movies.count { it.status == MediaStatus.WATCHING }}",
                    recentTitle = "Son İzlenenler",
                    recentItems = movies.take(3).map { it.title to (it.effectiveStarRating?.let { r -> "★ ${String.format(Locale.US, "%.1f", r)}" } ?: it.mediaType.labelTr) },
                    genreBreakdown = genreBreakdown,
                    goalCurrent = finishedCount,
                    goalTarget = yearlyGoal,
                    goalUnit = "Yapım",
                    onEditGoal = onEditGoal,
                    modifier = Modifier
                        .weight(0.32f)
                        .fillMaxHeight()
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CultureFilterBar(filter = filter, isBook = false, totalCount = movies.size, onSelect = { filter = it })
                if (filtered.isEmpty()) {
                    EmptyArchiveCard(if (query.isBlank()) "Henüz film veya dizi eklenmedi." else "Eşleşen kayıt yok.")
                } else {
                    filtered.forEach { movie ->
                        MovieShelfCard(movie = movie, onClick = { onOpenDetail(movie) }, modifier = Modifier.fillMaxWidth())
                    }
                }
                CultureStatsCard(
                    title = "KÜLTÜR İSTATİSTİKLERİ",
                    metric1Label = "Toplam İzlenen",
                    metric1Value = "$finishedCount Yapım",
                    metric2Label = "Film / Dizi",
                    metric2Value = "$filmCount / $seriesCount",
                    metric3Label = "Ortalama Puan",
                    metric3Value = avgRating?.let { "${String.format(Locale.US, "%.1f", it)} / 5" } ?: "—",
                    metric4Label = "Devam Eden",
                    metric4Value = "${movies.count { it.status == MediaStatus.WATCHING }}",
                    recentTitle = "Son İzlenenler",
                    recentItems = movies.take(3).map { it.title to (it.effectiveStarRating?.let { r -> "★ ${String.format(Locale.US, "%.1f", r)}" } ?: it.mediaType.labelTr) },
                    genreBreakdown = genreBreakdown,
                    goalCurrent = finishedCount,
                    goalTarget = yearlyGoal,
                    goalUnit = "Yapım",
                    onEditGoal = onEditGoal,
                    scrollable = false,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun CultureFilterBar(
    filter: CultureFilter,
    isBook: Boolean,
    totalCount: Int,
    onSelect: (CultureFilter) -> Unit
) {
    val c = LocalHabitatColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            CultureFilter.entries.forEach { f ->
                val selected = f == filter
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(7.dp))
                        .clickable { onSelect(f) },
                    shape = RoundedCornerShape(7.dp),
                    color = if (selected) c.bgElevated else c.bgCardSubtle,
                    border = BorderStroke(1.dp, if (selected) c.accent else c.border)
                ) {
                    Text(
                        text = if (isBook) f.labelBook else f.labelMovie,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                        ),
                        color = if (selected) c.accent else c.textSecondary,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                    )
                }
            }
        }
        Text(
            text = "$totalCount kayıt",
            style = MaterialTheme.typography.labelSmall.tabular(),
            color = c.textMuted
        )
    }
}

@Composable
private fun CoverPosterBox(
    coverBase64: String,
    title: String,
    subtitle: String,
    isBook: Boolean
) {
    val c = LocalHabitatColors.current
    val bitmap = remember(coverBase64) { ImageUtils.decodeBase64ToBitmap(coverBase64)?.asImageBitmap() }

    Box(
        modifier = Modifier
            .width(74.dp)
            .height(108.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(c.bgElevated, c.bgCardSubtle)
                )
            )
            .border(1.dp, c.borderStrong, RoundedCornerShape(8.dp))
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(7.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.5.dp)
                        .clip(RoundedCornerShape(50))
                        .background(c.accent)
                )
                Icon(
                    imageVector = if (isBook) Icons.Outlined.AutoStories else Icons.Outlined.Movie,
                    contentDescription = null,
                    tint = c.accent.copy(alpha = 0.75f),
                    modifier = Modifier.size(18.dp)
                )
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 12.sp
                        ),
                        color = c.textPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (subtitle.isNotBlank()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                            color = c.textMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactStarRow(rating: Float?) {
    val c = LocalHabitatColors.current
    if (rating == null) return
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        val fullStars = rating.roundToInt().coerceIn(0, 5)
        for (i in 1..5) {
            Icon(
                imageVector = if (i <= fullStars) Icons.Filled.Star else Icons.Outlined.StarBorder,
                contentDescription = null,
                tint = if (i <= fullStars) c.accent else c.textMuted,
                modifier = Modifier.size(13.dp)
            )
        }
        Spacer(Modifier.width(4.dp))
        Text(
            text = String.format(Locale.US, "%.1f", rating),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold).tabular(),
            color = c.textPrimary
        )
    }
}

@Composable
private fun BookShelfCard(
    book: BookItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalHabitatColors.current
    val progress = if (book.totalPages > 0) {
        (book.readPages.toFloat() / book.totalPages.toFloat()).coerceIn(0f, 1f)
    } else if (book.status == BookStatus.FINISHED) 1f else 0f

    HabitatCard(
        modifier = modifier,
        contentPadding = PaddingValues(12.dp),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CoverPosterBox(
                coverBase64 = book.coverBase64,
                title = book.title,
                subtitle = book.author,
                isBook = true
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = book.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = c.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(6.dp))
                    Surface(
                        shape = RoundedCornerShape(5.dp),
                        color = if (book.status == BookStatus.FINISHED) c.accentTint else c.bgElevated,
                        border = BorderStroke(
                            1.dp,
                            if (book.status == BookStatus.FINISHED) c.accent.copy(alpha = 0.55f) else c.border
                        )
                    ) {
                        Text(
                            text = book.status.labelTr,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.SemiBold),
                            color = if (book.status == BookStatus.FINISHED) c.accent else c.textSecondary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                val metaLine = buildList {
                    if (book.author.isNotBlank()) add(book.author)
                    if (book.genre.isNotBlank()) add(book.genre)
                }.joinToString(" • ")
                if (metaLine.isNotBlank()) {
                    Text(
                        text = metaLine,
                        style = MaterialTheme.typography.labelSmall,
                        color = c.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                CompactStarRow(book.rating)

                if (book.totalPages > 0) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .weight(1f)
                                .height(4.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = c.accent,
                            trackColor = c.bgElevated
                        )
                        Text(
                            text = "${book.readPages}/${book.totalPages}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp).tabular(),
                            color = c.textMuted
                        )
                    }
                }

                if (book.note.isNotBlank()) {
                    Text(
                        text = book.note,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                        color = c.textMuted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun MovieShelfCard(
    movie: MovieItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalHabitatColors.current

    HabitatCard(
        modifier = modifier,
        contentPadding = PaddingValues(12.dp),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CoverPosterBox(
                coverBase64 = movie.coverBase64,
                title = movie.title,
                subtitle = movie.director,
                isBook = false
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = movie.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = c.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(6.dp))
                    Surface(
                        shape = RoundedCornerShape(5.dp),
                        color = if (movie.status == MediaStatus.FINISHED) c.accentTint else c.bgElevated,
                        border = BorderStroke(
                            1.dp,
                            if (movie.status == MediaStatus.FINISHED) c.accent.copy(alpha = 0.55f) else c.border
                        )
                    ) {
                        Text(
                            text = "${movie.mediaType.labelTr} • ${movie.status.labelTr}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.SemiBold),
                            color = if (movie.status == MediaStatus.FINISHED) c.accent else c.textSecondary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                val metaLine = buildList {
                    if (movie.director.isNotBlank()) add(movie.director)
                    if (movie.genre.isNotBlank()) add(movie.genre)
                }.joinToString(" • ")
                if (metaLine.isNotBlank()) {
                    Text(
                        text = metaLine,
                        style = MaterialTheme.typography.labelSmall,
                        color = c.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CompactStarRow(movie.effectiveStarRating)
                    Text(
                        text = DateUtils.formatShortDateTr(movie.watchedDate),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = c.textMuted
                    )
                }

                if (movie.note.isNotBlank()) {
                    Text(
                        text = movie.note,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                        color = c.textMuted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun CultureStatsCard(
    title: String,
    metric1Label: String,
    metric1Value: String,
    metric2Label: String,
    metric2Value: String,
    metric3Label: String,
    metric3Value: String,
    metric4Label: String,
    metric4Value: String,
    recentTitle: String,
    recentItems: List<Pair<String, String>>,
    genreBreakdown: List<Pair<String, Int>>,
    goalCurrent: Int,
    goalTarget: Int,
    goalUnit: String,
    onEditGoal: () -> Unit,
    scrollable: Boolean = true,
    modifier: Modifier = Modifier
) {
    val c = LocalHabitatColors.current
    val goalFraction = (goalCurrent.toFloat() / goalTarget.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

    HabitatCard(modifier = modifier, contentPadding = PaddingValues(14.dp)) {
        Column(
            modifier = if (scrollable) {
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            } else {
                Modifier.fillMaxWidth()
            },
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp
                ),
                color = c.textPrimary
            )

            // 2x2 Mini Stat Grid
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CultureMiniBox(metric1Label, metric1Value, Modifier.weight(1f))
                    CultureMiniBox(metric2Label, metric2Value, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CultureMiniBox(metric3Label, metric3Value, Modifier.weight(1f))
                    CultureMiniBox(metric4Label, metric4Value, Modifier.weight(1f))
                }
            }

            HorizontalDivider(color = c.border)

            // Recent list
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(recentTitle, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold), color = c.textPrimary)
                if (recentItems.isEmpty()) {
                    Text("Henüz kayıt yok.", style = MaterialTheme.typography.labelSmall, color = c.textMuted)
                } else {
                    recentItems.forEach { (itemTitle, badge) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "• $itemTitle",
                                style = MaterialTheme.typography.bodySmall,
                                color = c.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = badge,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold).tabular(),
                                color = c.accent
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = c.border)

            // Genre Distribution
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Tür Dağılımı", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold), color = c.textPrimary)
                if (genreBreakdown.isEmpty()) {
                    Text("Tür dağılımı için kayıt ekleyin.", style = MaterialTheme.typography.labelSmall, color = c.textMuted)
                } else {
                    genreBreakdown.forEach { (genre, pct) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = genre,
                                style = MaterialTheme.typography.labelSmall,
                                color = c.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.width(74.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(c.bgElevated)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth((pct / 100f).coerceIn(0.04f, 1f))
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(50))
                                        .background(c.accent)
                                )
                            }
                            Text(
                                text = "%$pct",
                                style = MaterialTheme.typography.labelSmall.tabular(),
                                color = c.textMuted
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = c.border)

            // Yearly Goal with edit icon
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Yıllık Hedef ($goalCurrent / $goalTarget $goalUnit)",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold).tabular(),
                        color = c.textPrimary
                    )
                    IconButton(onClick = onEditGoal, modifier = Modifier.testTag("edit_culture_goal_button")) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = "Hedefi düzenle",
                            tint = c.accent,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(50))
                        .background(c.bgElevated)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(goalFraction.coerceAtLeast(if (goalCurrent > 0) 0.04f else 0f))
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(50))
                            .background(c.accent)
                    )
                }
            }
        }
    }
}

@Composable
private fun CultureMiniBox(label: String, value: String, modifier: Modifier = Modifier) {
    val c = LocalHabitatColors.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = c.bgCardSubtle,
        border = BorderStroke(1.dp, c.border)
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp)) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold).tabular(),
                color = c.accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = c.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ConceptsArchiveSection(
    subMode: ConceptsSubMode,
    onSelectSubMode: (ConceptsSubMode) -> Unit,
    words: List<EnglishWordItem>,
    latinTerms: List<LatinTermItem>,
    query: String,
    onOpenFlashcards: () -> Unit,
    onEditWord: (EnglishWordItem) -> Unit,
    onDeleteWord: (String) -> Unit,
    onEditLatin: (LatinTermItem) -> Unit,
    onDeleteLatin: (String) -> Unit
) {
    val c = LocalHabitatColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ConceptsSubMode.entries.forEach { mode ->
                val count = if (mode == ConceptsSubMode.ENGLISH_WORDS) words.size else latinTerms.size
                HabitatPillButton(
                    text = "${mode.labelTr} ($count)",
                    selected = subMode == mode,
                    onClick = { onSelectSubMode(mode) }
                )
            }
            HabitatPillButton(
                text = "Flashcard ile Çalış",
                accentStyle = true,
                onClick = onOpenFlashcards,
                modifier = Modifier.testTag("open_flashcard_study_button"),
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Style,
                        contentDescription = null,
                        tint = c.accent,
                        modifier = Modifier.size(16.dp)
                    )
                }
            )
        }

        if (subMode == ConceptsSubMode.ENGLISH_WORDS) {
            val filtered = remember(words, query) {
                if (query.isBlank()) words
                else words.filter {
                    it.word.contains(query, ignoreCase = true) ||
                        it.meaning.contains(query, ignoreCase = true) ||
                        it.exampleSentence.contains(query, ignoreCase = true)
                }
            }
            if (filtered.isEmpty()) {
                EmptyArchiveCard(if (query.isBlank()) "Henüz İngilizce kelime eklenmedi." else "Eşleşen kelime bulunamadı.")
            } else {
                filtered.forEach { item ->
                    HabitatCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(item.word, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = c.accent)
                                    Text("— ${item.meaning}", style = MaterialTheme.typography.bodyMedium, color = c.textPrimary)
                                }
                                if (item.exampleSentence.isNotBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(item.exampleSentence, style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(DateUtils.formatShortDateTr(item.dateKey), style = MaterialTheme.typography.labelSmall, color = c.textMuted)
                            }
                            Row {
                                IconButton(onClick = { onEditWord(item) }) {
                                    Icon(Icons.Outlined.Edit, contentDescription = "Düzenle", tint = c.textSecondary, modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { onDeleteWord(item.id) }) {
                                    Icon(Icons.Outlined.Delete, contentDescription = "Sil", tint = c.textMuted, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        } else {
            val filtered = remember(latinTerms, query) {
                if (query.isBlank()) latinTerms
                else latinTerms.filter {
                    it.term.contains(query, ignoreCase = true) ||
                        it.meaning.contains(query, ignoreCase = true) ||
                        it.category.contains(query, ignoreCase = true) ||
                        it.note.contains(query, ignoreCase = true)
                }
            }
            if (filtered.isEmpty()) {
                EmptyArchiveCard(if (query.isBlank()) "Henüz Latince terim eklenmedi." else "Eşleşen terim bulunamadı.")
            } else {
                filtered.forEach { item ->
                    HabitatCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(item.term, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = c.accent)
                                    Text("— ${item.meaning}", style = MaterialTheme.typography.bodyMedium, color = c.textPrimary)
                                }
                                if (item.category.isNotBlank()) {
                                    Spacer(Modifier.height(3.dp))
                                    Text(item.category, style = MaterialTheme.typography.labelSmall, color = c.textSecondary)
                                }
                                if (item.note.isNotBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(item.note, style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(DateUtils.formatShortDateTr(item.dateKey), style = MaterialTheme.typography.labelSmall, color = c.textMuted)
                            }
                            Row {
                                IconButton(onClick = { onEditLatin(item) }) {
                                    Icon(Icons.Outlined.Edit, contentDescription = "Düzenle", tint = c.textSecondary, modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { onDeleteLatin(item.id) }) {
                                    Icon(Icons.Outlined.Delete, contentDescription = "Sil", tint = c.textMuted, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun WeeklyPlanArchiveSection(
    state: HabitatUiState,
    onSelectWeek: (String) -> Unit,
    onSavePlan: (String, String, String, String, String, ProductivityTag, String, Boolean) -> Unit
) {
    val c = LocalHabitatColors.current
    val thisWeek = state.currentWeekKey
    val prevWeek = remember(thisWeek) { DateUtils.addIsoWeeks(thisWeek, -1) }
    val nextWeek = remember(thisWeek) { DateUtils.addIsoWeeks(thisWeek, 1) }
    val selectedWeek = state.selectedPlanWeekKey

    val existingPlan = remember(state.weeklyPlans, selectedWeek) {
        state.weeklyPlans.find { it.weekKey == selectedWeek }
    }

    val weekAvgPercent = remember(selectedWeek, state.habits, state.logSet) {
        val days = DateUtils.getDateKeysInIsoWeek(selectedWeek)
        val pcts = days.map { StatsCalculator.computeDayProgress(state.habits, state.logSet, it).percentage }
        if (pcts.isEmpty()) 0 else pcts.average().roundToInt()
    }

    var studyFocus by remember(selectedWeek, existingPlan) { mutableStateOf(existingPlan?.studyFocus.orEmpty()) }
    var movieToWatch by remember(selectedWeek, existingPlan) { mutableStateOf(existingPlan?.movieToWatch.orEmpty()) }
    var bookToRead by remember(selectedWeek, existingPlan) { mutableStateOf(existingPlan?.bookToRead.orEmpty()) }
    var generalNotes by remember(selectedWeek, existingPlan) { mutableStateOf(existingPlan?.generalNotes.orEmpty()) }
    var productivityTag by remember(selectedWeek, existingPlan) { mutableStateOf(existingPlan?.productivityTag ?: ProductivityTag.NONE) }
    var sundayReviewNote by remember(selectedWeek, existingPlan) { mutableStateOf(existingPlan?.sundayReviewNote.orEmpty()) }

    LaunchedEffect(selectedWeek, existingPlan) {
        studyFocus = existingPlan?.studyFocus.orEmpty()
        movieToWatch = existingPlan?.movieToWatch.orEmpty()
        bookToRead = existingPlan?.bookToRead.orEmpty()
        generalNotes = existingPlan?.generalNotes.orEmpty()
        productivityTag = existingPlan?.productivityTag ?: ProductivityTag.NONE
        sundayReviewNote = existingPlan?.sundayReviewNote.orEmpty()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        HabitatCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                HabitatPillButton("Geçen Hafta", selected = selectedWeek == prevWeek, onClick = { onSelectWeek(prevWeek) }, modifier = Modifier.weight(1f))
                HabitatPillButton("Bu Hafta", selected = selectedWeek == thisWeek, onClick = { onSelectWeek(thisWeek) }, modifier = Modifier.weight(1f))
                HabitatPillButton("Gelecek Hafta", selected = selectedWeek == nextWeek, onClick = { onSelectWeek(nextWeek) }, modifier = Modifier.weight(1f))
            }

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = { onSelectWeek(DateUtils.addIsoWeeks(selectedWeek, -1)) }) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Önceki hafta", tint = c.textSecondary)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = DateUtils.getIsoWeekRangeLabel(selectedWeek),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold).tabular(),
                        color = c.accent
                    )
                    Text(
                        text = "$selectedWeek • Haftalık Başarı: %$weekAvgPercent",
                        style = MaterialTheme.typography.labelSmall.tabular(),
                        color = c.textMuted
                    )
                }
                IconButton(onClick = { onSelectWeek(DateUtils.addIsoWeeks(selectedWeek, 1)) }) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Sonraki hafta", tint = c.textSecondary)
                }
            }

            Spacer(Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("HAFTANIN AMACI", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = c.textPrimary)
                HabitatTextField(value = studyFocus, onValueChange = { studyFocus = it }, label = "Ders Odağı", placeholder = "Bu haftanın ana çalışma başlığı...")
                HabitatTextField(value = movieToWatch, onValueChange = { movieToWatch = it }, label = "İzlenecek Film", placeholder = "Haftanın film seçimi...")
                HabitatTextField(value = bookToRead, onValueChange = { bookToRead = it }, label = "Okunacak Kitap", placeholder = "Devam edilen veya başlanacak kitap...")
                HabitatTextField(
                    value = generalNotes,
                    onValueChange = { generalNotes = it },
                    label = "Genel Haftalık Notlar",
                    singleLine = false,
                    minLines = 2,
                    maxLines = 4
                )

                HorizontalDivider(color = c.border, modifier = Modifier.padding(vertical = 4.dp))

                Text("PAZAR DEĞERLENDİRMESİ", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = c.accent)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        ProductivityTag.VERIMLI,
                        ProductivityTag.DENGELI,
                        ProductivityTag.YORGUN,
                        ProductivityTag.GELISMELI
                    ).forEach { tag ->
                        HabitatPillButton(
                            text = tag.labelTr,
                            selected = productivityTag == tag,
                            onClick = { productivityTag = if (productivityTag == tag) ProductivityTag.NONE else tag },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                HabitatTextField(
                    value = sundayReviewNote,
                    onValueChange = { sundayReviewNote = it },
                    label = "Hafta Sonu Değerlendirme Notu",
                    placeholder = "Bu hafta ne iyi gitti, neyi geliştirebilirsin?",
                    singleLine = false,
                    minLines = 2,
                    maxLines = 4
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    HabitatPillButton(
                        text = "Plan ve Değerlendirmeyi Kaydet",
                        solidAccent = true,
                        onClick = {
                            onSavePlan(
                                selectedWeek,
                                studyFocus,
                                movieToWatch,
                                bookToRead,
                                generalNotes,
                                productivityTag,
                                sundayReviewNote,
                                productivityTag != ProductivityTag.NONE || sundayReviewNote.isNotBlank()
                            )
                        },
                        modifier = Modifier.testTag("save_weekly_plan_button"),
                        leadingIcon = { Icon(Icons.Default.Check, contentDescription = null, tint = c.onAccent, modifier = Modifier.size(16.dp)) }
                    )
                }
            }
        }

        // Saved Weekly Plans Archive History
        val savedHistory = remember(state.weeklyPlans) {
            state.weeklyPlans.filter { !it.isEmpty || it.hasSundayReview }.sortedByDescending { it.weekKey }
        }
        if (savedHistory.isNotEmpty()) {
            Text(
                text = "KAYITLI HAFTALAR (${savedHistory.size})",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = c.textSecondary
            )
            savedHistory.forEach { plan ->
                HabitatCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(12.dp),
                    borderColor = if (plan.weekKey == selectedWeek) c.accent else c.border,
                    onClick = { onSelectWeek(plan.weekKey) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${plan.weekKey} • ${DateUtils.getIsoWeekRangeLabel(plan.weekKey)}",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = c.textPrimary
                        )
                        if (plan.productivityTag != ProductivityTag.NONE) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = c.accentTint,
                                border = BorderStroke(1.dp, c.accent.copy(alpha = 0.55f))
                            ) {
                                Text(
                                    text = plan.productivityTag.labelTr,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = c.accent,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    val resolvedGoals = plan.resolvedGoals()
                    if (resolvedGoals.isNotEmpty()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = resolvedGoals.joinToString(" • ") { g ->
                                if (g.label.isNotBlank()) "${g.label}: ${g.value}" else g.value
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = c.textSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (plan.sundayReviewNote.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Pazar Notu: ${plan.sundayReviewNote}",
                            style = MaterialTheme.typography.labelSmall,
                            color = c.textMuted,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun JournalArchiveSection(
    journals: List<JournalEntry>,
    todayKey: String,
    query: String,
    onSaveJournal: (String, String) -> Unit
) {
    val c = LocalHabitatColors.current
    var editingEntry by remember { mutableStateOf<JournalEntry?>(null) }

    val filtered = remember(journals, query) {
        journals
            .filter { it.content.isNotBlank() }
            .filter {
                query.isBlank() ||
                    it.content.contains(query, ignoreCase = true) ||
                    DateUtils.formatFullDateTr(it.dateKey).contains(query, ignoreCase = true)
            }
            .sortedByDescending { it.dateKey }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "Yalnızca Bugün ve Dün düzenlenebilir; daha eski günlükler salt okunurdur.",
            style = MaterialTheme.typography.labelSmall,
            color = c.textMuted
        )

        if (filtered.isEmpty()) {
            EmptyArchiveCard(if (query.isBlank()) "Henüz yazılmış günlük yok." else "Aramayla eşleşen günlük yok.")
        } else {
            filtered.forEach { entry ->
                val editable = DateUtils.isEditableDate(entry.dateKey, todayKey)
                HabitatCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = DateUtils.formatFullDateTr(entry.dateKey),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = if (editable) c.accent else c.textSecondary
                        )
                        if (editable) {
                            IconButton(onClick = { editingEntry = entry }) {
                                Icon(Icons.Outlined.Edit, contentDescription = "Günlüğü Düzenle", tint = c.accent, modifier = Modifier.size(18.dp))
                            }
                        } else {
                            Text(
                                text = "Salt okunur",
                                style = MaterialTheme.typography.labelSmall,
                                color = c.textMuted
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = entry.content,
                        style = MaterialTheme.typography.bodyMedium,
                        color = c.textPrimary
                    )
                }
            }
        }
        Spacer(Modifier.height(10.dp))
    }

    editingEntry?.let { entry ->
        JournalEditDialog(
            entry = entry,
            onDismiss = { editingEntry = null },
            onSave = onSaveJournal
        )
    }
}

@Composable
private fun EmptyArchiveCard(message: String) {
    val c = LocalHabitatColors.current
    HabitatCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(20.dp)) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = c.textMuted
        )
    }
}
