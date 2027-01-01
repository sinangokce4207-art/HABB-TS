package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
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
import com.example.ui.components.HabitatDialog
import com.example.ui.components.HabitatPillButton
import com.example.ui.components.HabitatTextField
import com.example.ui.components.tabular
import com.example.ui.theme.LocalHabitatColors
import com.example.util.DateUtils
import com.example.util.ImageUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

@Composable
private fun CoverPickerRow(
    coverBase64: String,
    isBook: Boolean,
    onCoverChanged: (String) -> Unit
) {
    val c = LocalHabitatColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val bitmap = remember(coverBase64) { ImageUtils.decodeBase64ToBitmap(coverBase64)?.asImageBitmap() }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val encoded = withContext(Dispatchers.IO) {
                    ImageUtils.encodeUriToCompressedBase64(context, uri, 240, 360, 74)
                }
                if (!encoded.isNullOrBlank()) onCoverChanged(encoded)
            }
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .width(56.dp)
                .height(80.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(c.bgElevated)
                .border(1.dp, c.borderStrong, RoundedCornerShape(8.dp))
                .clickable { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
            contentAlignment = Alignment.Center
        ) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap,
                    contentDescription = "Kapak görseli",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Icon(
                    imageVector = if (isBook) Icons.Outlined.AutoStories else Icons.Outlined.Movie,
                    contentDescription = null,
                    tint = c.textMuted,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "Kapak / Afiş Görseli (Opsiyonel)",
                style = MaterialTheme.typography.labelMedium,
                color = c.textSecondary
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HabitatPillButton(
                    text = if (coverBase64.isBlank()) "Görsel Seç" else "Değiştir",
                    onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.PhotoCamera,
                            contentDescription = null,
                            tint = c.accent,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                )
                if (coverBase64.isNotBlank()) {
                    HabitatPillButton(
                        text = "Kaldır",
                        onClick = { onCoverChanged("") }
                    )
                }
            }
        }
    }
}

@Composable
private fun StarRatingPickerRow(
    rating: Float?,
    onRatingChange: (Float?) -> Unit
) {
    val c = LocalHabitatColors.current
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Puan (1.0 - 5.0)", style = MaterialTheme.typography.labelMedium, color = c.textSecondary)
            Text(
                text = rating?.let { String.format(Locale.US, "%.1f / 5.0", it) } ?: "Puanlanmadı",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold).tabular(),
                color = if (rating != null) c.accent else c.textMuted
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                for (star in 1..5) {
                    val filled = (rating ?: 0f) >= star.toFloat() - 0.25f
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(34.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (filled) c.accentTint else c.bgCardSubtle)
                            .border(1.dp, if (filled) c.accent.copy(alpha = 0.6f) else c.border, RoundedCornerShape(8.dp))
                            .clickable { onRatingChange(star.toFloat()) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (filled) Icons.Filled.Star else Icons.Outlined.StarBorder,
                            contentDescription = "$star yıldız",
                            tint = if (filled) c.accent else c.textMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            if (rating != null) {
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { onRatingChange(null) },
                    shape = RoundedCornerShape(6.dp),
                    color = c.bgElevated,
                    border = BorderStroke(1.dp, c.border)
                ) {
                    Text(
                        text = "Temizle",
                        style = MaterialTheme.typography.labelSmall,
                        color = c.textSecondary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun BookFormDialog(
    initial: BookItem?,
    todayKey: String,
    onDismiss: () -> Unit,
    onSave: (
        id: String?,
        title: String,
        author: String,
        totalPages: Int,
        readPages: Int,
        status: BookStatus,
        note: String,
        rating: Float?,
        genre: String,
        finishedDate: String,
        coverBase64: String
    ) -> Unit
) {
    val c = LocalHabitatColors.current
    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var author by remember { mutableStateOf(initial?.author.orEmpty()) }
    var genre by remember { mutableStateOf(initial?.genre.orEmpty()) }
    var totalPages by remember { mutableStateOf(initial?.totalPages?.takeIf { it > 0 }?.toString().orEmpty()) }
    var readPages by remember { mutableStateOf(initial?.readPages?.takeIf { it > 0 }?.toString().orEmpty()) }
    var status by remember { mutableStateOf(initial?.status ?: BookStatus.READING) }
    var rating by remember { mutableStateOf(initial?.rating) }
    var finishedDate by remember { mutableStateOf(initial?.finishedDate.orEmpty()) }
    var note by remember { mutableStateOf(initial?.note.orEmpty()) }
    var coverBase64 by remember { mutableStateOf(initial?.coverBase64.orEmpty()) }

    HabitatDialog(
        title = if (initial == null) "Yeni Kitap Ekle" else "Kitabı Düzenle",
        onDismiss = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CoverPickerRow(coverBase64 = coverBase64, isBook = true, onCoverChanged = { coverBase64 = it })
            HabitatTextField(value = title, onValueChange = { title = it }, label = "Kitap Adı *")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HabitatTextField(value = author, onValueChange = { author = it }, label = "Yazar", modifier = Modifier.weight(1f))
                HabitatTextField(value = genre, onValueChange = { genre = it }, label = "Tür (Tarih, Roman...)", modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HabitatTextField(
                    value = readPages,
                    onValueChange = { readPages = it.filter(Char::isDigit) },
                    label = "Okunan Sayfa",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                HabitatTextField(
                    value = totalPages,
                    onValueChange = { totalPages = it.filter(Char::isDigit) },
                    label = "Toplam Sayfa",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
            }
            Text("Durum", style = MaterialTheme.typography.labelMedium, color = c.textSecondary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BookStatus.entries.forEach { st ->
                    HabitatPillButton(
                        text = st.labelTr,
                        selected = status == st,
                        onClick = {
                            status = st
                            if (st == BookStatus.FINISHED && finishedDate.isBlank()) {
                                finishedDate = todayKey
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            if (status == BookStatus.FINISHED) {
                HabitatTextField(
                    value = finishedDate,
                    onValueChange = { finishedDate = it },
                    label = "Bitirme Tarihi (YYYY-AA-GG)",
                    placeholder = todayKey
                )
            }
            StarRatingPickerRow(rating = rating, onRatingChange = { rating = it })
            HabitatTextField(
                value = note,
                onValueChange = { note = it },
                label = "İnceleme / Kısa Not",
                singleLine = false,
                minLines = 2,
                maxLines = 4
            )
            Spacer(Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                HabitatPillButton(text = "İptal", onClick = onDismiss)
                Spacer(Modifier.width(8.dp))
                HabitatPillButton(
                    text = "Kaydet",
                    solidAccent = true,
                    enabled = title.isNotBlank(),
                    onClick = {
                        onSave(
                            initial?.id,
                            title,
                            author,
                            totalPages.toIntOrNull() ?: 0,
                            readPages.toIntOrNull() ?: 0,
                            status,
                            note,
                            rating,
                            genre,
                            finishedDate,
                            coverBase64
                        )
                        onDismiss()
                    }
                )
            }
        }
    }
}

@Composable
fun MovieFormDialog(
    initial: MovieItem?,
    todayKey: String,
    onDismiss: () -> Unit,
    onSave: (
        id: String?,
        title: String,
        director: String,
        mediaType: MediaType,
        status: MediaStatus,
        watchedDate: String,
        ratingOutOf5: Float?,
        genre: String,
        note: String,
        coverBase64: String
    ) -> Unit
) {
    val c = LocalHabitatColors.current
    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var director by remember { mutableStateOf(initial?.director.orEmpty()) }
    var genre by remember { mutableStateOf(initial?.genre.orEmpty()) }
    var mediaType by remember { mutableStateOf(initial?.mediaType ?: MediaType.MOVIE) }
    var status by remember { mutableStateOf(initial?.status ?: MediaStatus.FINISHED) }
    var watchedDate by remember { mutableStateOf(initial?.watchedDate ?: todayKey) }
    var ratingOutOf5 by remember { mutableStateOf(initial?.effectiveStarRating) }
    var note by remember { mutableStateOf(initial?.note.orEmpty()) }
    var coverBase64 by remember { mutableStateOf(initial?.coverBase64.orEmpty()) }

    HabitatDialog(
        title = if (initial == null) "Film / Dizi Ekle" else "Kaydı Düzenle",
        onDismiss = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CoverPickerRow(coverBase64 = coverBase64, isBook = false, onCoverChanged = { coverBase64 = it })
            HabitatTextField(value = title, onValueChange = { title = it }, label = "Film veya Dizi Adı *")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HabitatTextField(value = director, onValueChange = { director = it }, label = "Yönetmen / Yapım", modifier = Modifier.weight(1f))
                HabitatTextField(value = genre, onValueChange = { genre = it }, label = "Tür (Bilimkurgu, Dram...)", modifier = Modifier.weight(1f))
            }
            Text("Kategori & Durum", style = MaterialTheme.typography.labelMedium, color = c.textSecondary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MediaType.entries.forEach { t ->
                    HabitatPillButton(
                        text = t.labelTr,
                        selected = mediaType == t,
                        onClick = { mediaType = t },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MediaStatus.entries.forEach { st ->
                    HabitatPillButton(
                        text = st.labelTr,
                        selected = status == st,
                        onClick = { status = st },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            HabitatTextField(
                value = watchedDate,
                onValueChange = { watchedDate = it },
                label = "Tarih (YYYY-AA-GG)"
            )
            StarRatingPickerRow(rating = ratingOutOf5, onRatingChange = { ratingOutOf5 = it })
            HabitatTextField(
                value = note,
                onValueChange = { note = it },
                label = "Yorum / Kısa Değerlendirme",
                singleLine = false,
                minLines = 2,
                maxLines = 4
            )
            Spacer(Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                HabitatPillButton(text = "İptal", onClick = onDismiss)
                Spacer(Modifier.width(8.dp))
                HabitatPillButton(
                    text = "Kaydet",
                    solidAccent = true,
                    enabled = title.isNotBlank(),
                    onClick = {
                        onSave(
                            initial?.id,
                            title,
                            director,
                            mediaType,
                            status,
                            watchedDate,
                            ratingOutOf5,
                            genre,
                            note,
                            coverBase64
                        )
                        onDismiss()
                    }
                )
            }
        }
    }
}

@Composable
fun BookDetailModal(
    book: BookItem,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    val c = LocalHabitatColors.current
    val bitmap = remember(book.coverBase64) { ImageUtils.decodeBase64ToBitmap(book.coverBase64)?.asImageBitmap() }

    HabitatDialog(
        title = book.title,
        subtitle = buildList {
            if (book.author.isNotBlank()) add(book.author)
            if (book.genre.isNotBlank()) add(book.genre)
        }.joinToString(" • ").ifBlank { book.status.labelTr },
        onDismiss = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Box(
                    modifier = Modifier
                        .width(84.dp)
                        .height(120.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(c.bgElevated)
                        .border(1.dp, c.borderStrong, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (bitmap != null) {
                        Image(bitmap = bitmap, contentDescription = book.title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                    } else {
                        Icon(Icons.Outlined.AutoStories, contentDescription = null, tint = c.accent, modifier = Modifier.size(28.dp))
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = book.status.labelTr,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (book.status == BookStatus.FINISHED) c.accent else c.textPrimary
                    )
                    if (book.totalPages > 0) {
                        Text(
                            text = "${book.readPages} / ${book.totalPages} Sayfa",
                            style = MaterialTheme.typography.bodySmall.tabular(),
                            color = c.textSecondary
                        )
                    }
                    if (book.rating != null) {
                        Text(
                            text = "★ ${String.format(Locale.US, "%.1f", book.rating)} / 5.0",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold).tabular(),
                            color = c.accent
                        )
                    }
                    if (book.finishedDate.isNotBlank()) {
                        Text(
                            text = "Bitirme: ${DateUtils.formatFullDateTr(book.finishedDate)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = c.textMuted
                        )
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                color = c.bgCardSubtle,
                border = BorderStroke(1.dp, c.border)
            ) {
                Text(
                    text = book.note.ifBlank { "Bu kitap için henüz inceleme notu eklenmedi." },
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (book.note.isNotBlank()) c.textPrimary else c.textMuted,
                    modifier = Modifier.padding(12.dp)
                )
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                HabitatPillButton(text = "Sil", onClick = onDelete)
                Row {
                    HabitatPillButton(text = "Kapat", onClick = onDismiss)
                    Spacer(Modifier.width(8.dp))
                    HabitatPillButton(text = "Düzenle", solidAccent = true, onClick = onEdit)
                }
            }
        }
    }
}

@Composable
fun MovieDetailModal(
    movie: MovieItem,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    val c = LocalHabitatColors.current
    val bitmap = remember(movie.coverBase64) { ImageUtils.decodeBase64ToBitmap(movie.coverBase64)?.asImageBitmap() }

    HabitatDialog(
        title = movie.title,
        subtitle = buildList {
            add(movie.mediaType.labelTr)
            if (movie.director.isNotBlank()) add(movie.director)
            if (movie.genre.isNotBlank()) add(movie.genre)
        }.joinToString(" • "),
        onDismiss = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Box(
                    modifier = Modifier
                        .width(84.dp)
                        .height(120.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(c.bgElevated)
                        .border(1.dp, c.borderStrong, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (bitmap != null) {
                        Image(bitmap = bitmap, contentDescription = movie.title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                    } else {
                        Icon(Icons.Outlined.Movie, contentDescription = null, tint = c.accent, modifier = Modifier.size(28.dp))
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = movie.status.labelTr,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (movie.status == MediaStatus.FINISHED) c.accent else c.textPrimary
                    )
                    movie.effectiveStarRating?.let { stars ->
                        Text(
                            text = "★ ${String.format(Locale.US, "%.1f", stars)} / 5.0",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold).tabular(),
                            color = c.accent
                        )
                    }
                    Text(
                        text = DateUtils.formatFullDateTr(movie.watchedDate),
                        style = MaterialTheme.typography.labelSmall,
                        color = c.textMuted
                    )
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                color = c.bgCardSubtle,
                border = BorderStroke(1.dp, c.border)
            ) {
                Text(
                    text = movie.note.ifBlank { "Bu yapım için henüz yorum eklenmedi." },
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (movie.note.isNotBlank()) c.textPrimary else c.textMuted,
                    modifier = Modifier.padding(12.dp)
                )
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                HabitatPillButton(text = "Sil", onClick = onDelete)
                Row {
                    HabitatPillButton(text = "Kapat", onClick = onDismiss)
                    Spacer(Modifier.width(8.dp))
                    HabitatPillButton(text = "Düzenle", solidAccent = true, onClick = onEdit)
                }
            }
        }
    }
}

@Composable
fun CultureGoalDialog(
    currentBookGoal: Int,
    currentMovieGoal: Int,
    onDismiss: () -> Unit,
    onSave: (Int, Int) -> Unit
) {
    var bookGoal by remember { mutableStateOf(currentBookGoal.toString()) }
    var movieGoal by remember { mutableStateOf(currentMovieGoal.toString()) }

    HabitatDialog(
        title = "Yıllık Kültür Hedefleri",
        subtitle = "Kültür İstatistikleri ilerleme çubuğunu güncelle.",
        onDismiss = onDismiss
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            HabitatTextField(
                value = bookGoal,
                onValueChange = { bookGoal = it.filter(Char::isDigit).take(4) },
                label = "Yıllık Kitap Hedefi",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            HabitatTextField(
                value = movieGoal,
                onValueChange = { movieGoal = it.filter(Char::isDigit).take(4) },
                label = "Yıllık Film / Dizi Hedefi",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            Spacer(Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                HabitatPillButton(text = "İptal", onClick = onDismiss)
                Spacer(Modifier.width(8.dp))
                HabitatPillButton(
                    text = "Kaydet",
                    solidAccent = true,
                    onClick = {
                        onSave(
                            (bookGoal.toIntOrNull() ?: currentBookGoal).coerceAtLeast(1),
                            (movieGoal.toIntOrNull() ?: currentMovieGoal).coerceAtLeast(1)
                        )
                        onDismiss()
                    }
                )
            }
        }
    }
}

@Composable
fun WordFormDialog(
    initial: EnglishWordItem?,
    todayKey: String,
    onDismiss: () -> Unit,
    onSave: (id: String?, word: String, meaning: String, example: String, dateKey: String) -> Unit
) {
    var word by remember { mutableStateOf(initial?.word.orEmpty()) }
    var meaning by remember { mutableStateOf(initial?.meaning.orEmpty()) }
    var example by remember { mutableStateOf(initial?.exampleSentence.orEmpty()) }
    var dateKey by remember { mutableStateOf(initial?.dateKey ?: todayKey) }

    HabitatDialog(
        title = if (initial == null) "İngilizce Kelime Ekle" else "Kelimeyi Düzenle",
        onDismiss = onDismiss
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            HabitatTextField(value = word, onValueChange = { word = it }, label = "İngilizce Kelime *")
            HabitatTextField(value = meaning, onValueChange = { meaning = it }, label = "Türkçe Anlamı *")
            HabitatTextField(
                value = example,
                onValueChange = { example = it },
                label = "Örnek Cümle (opsiyonel)",
                singleLine = false,
                minLines = 2,
                maxLines = 3
            )
            HabitatTextField(value = dateKey, onValueChange = { dateKey = it }, label = "Tarih (YYYY-AA-GG)")
            Spacer(Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                HabitatPillButton(text = "İptal", onClick = onDismiss)
                Spacer(Modifier.width(8.dp))
                HabitatPillButton(
                    text = "Kaydet",
                    solidAccent = true,
                    enabled = word.isNotBlank() && meaning.isNotBlank(),
                    onClick = {
                        onSave(initial?.id, word, meaning, example, dateKey)
                        onDismiss()
                    }
                )
            }
        }
    }
}

@Composable
fun LatinTermFormDialog(
    initial: LatinTermItem?,
    todayKey: String,
    onDismiss: () -> Unit,
    onSave: (id: String?, term: String, meaning: String, category: String, note: String, dateKey: String) -> Unit
) {
    var term by remember { mutableStateOf(initial?.term.orEmpty()) }
    var meaning by remember { mutableStateOf(initial?.meaning.orEmpty()) }
    var category by remember { mutableStateOf(initial?.category.orEmpty()) }
    var note by remember { mutableStateOf(initial?.note.orEmpty()) }
    var dateKey by remember { mutableStateOf(initial?.dateKey ?: todayKey) }

    HabitatDialog(
        title = if (initial == null) "Latince Terim Ekle" else "Terimi Düzenle",
        onDismiss = onDismiss
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            HabitatTextField(value = term, onValueChange = { term = it }, label = "Latince Terim *")
            HabitatTextField(value = meaning, onValueChange = { meaning = it }, label = "Türkçe Anlamı *")
            HabitatTextField(
                value = category,
                onValueChange = { category = it },
                label = "Ders / Konu Etiketi (örn. Anatomi, Histoloji, Fizyoloji)"
            )
            HabitatTextField(
                value = note,
                onValueChange = { note = it },
                label = "Kısa Not (opsiyonel)",
                singleLine = false,
                minLines = 2,
                maxLines = 3
            )
            HabitatTextField(value = dateKey, onValueChange = { dateKey = it }, label = "Tarih (YYYY-AA-GG)")
            Spacer(Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                HabitatPillButton(text = "İptal", onClick = onDismiss)
                Spacer(Modifier.width(8.dp))
                HabitatPillButton(
                    text = "Kaydet",
                    solidAccent = true,
                    enabled = term.isNotBlank() && meaning.isNotBlank(),
                    onClick = {
                        onSave(initial?.id, term, meaning, category, note, dateKey)
                        onDismiss()
                    }
                )
            }
        }
    }
}

@Composable
fun JournalEditDialog(
    entry: JournalEntry,
    onDismiss: () -> Unit,
    onSave: (dateKey: String, content: String) -> Unit
) {
    var content by remember { mutableStateOf(entry.content) }

    HabitatDialog(
        title = "Günlüğü Düzenle",
        subtitle = DateUtils.formatFullDateTr(entry.dateKey),
        onDismiss = onDismiss
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            HabitatTextField(
                value = content,
                onValueChange = { content = it },
                label = "Günlük Metni",
                singleLine = false,
                minLines = 4,
                maxLines = 8
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                HabitatPillButton(text = "İptal", onClick = onDismiss)
                Spacer(Modifier.width(8.dp))
                HabitatPillButton(
                    text = "Kaydet",
                    solidAccent = true,
                    onClick = {
                        onSave(entry.dateKey, content)
                        onDismiss()
                    }
                )
            }
        }
    }
}
