package me.ash.reader.ui.page.books

import me.ash.reader.ui.theme.PillShape
import me.ash.reader.ui.theme.NestedShape
import me.ash.reader.ui.component.base.ScreenTitleStyle
import me.ash.reader.ui.component.base.AppIconButton
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.background
import me.ash.reader.ui.component.reader.isPhoneLandscape
import java.io.File
import androidx.compose.material3.FloatingActionButtonDefaults
import android.net.Uri
import androidx.compose.ui.draw.clip
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import me.ash.reader.R
import me.ash.reader.infrastructure.book.Book
import me.ash.reader.ui.component.base.DialogButton
import me.ash.reader.ui.component.base.RYDialog
import me.ash.reader.ui.ext.collectAsStateValue
import me.ash.reader.ui.ext.showToast
import me.ash.reader.ui.theme.SmoothCornerShape

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun LibraryPage(
    /** A book handed over by another app. */
    importUri: String?,
    onBack: () -> Unit,
    onOpenBook: (String) -> Unit,
    viewModel: LibraryViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val books = viewModel.books.collectAsStateValue()
    val importing = viewModel.importingFlow.collectAsStateValue()
    val error = viewModel.errorFlow.collectAsStateValue()
    val toOpen = viewModel.openFlow.collectAsStateValue()
    var toDelete by remember { mutableStateOf<Book?>(null) }
    var options by remember { mutableStateOf<Book?>(null) }
    // Saved, since the app can be dropped while the pictures are open.
    var coverFor by rememberSaveable { mutableStateOf<String?>(null) }
    var cropping by remember { mutableStateOf<Uri?>(null) }
    var imported by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(importUri) {
        if (importUri != null && !imported) {
            imported = true
            viewModel.import(importUri.toUri())
        }
    }
    LaunchedEffect(toOpen) {
        if (toOpen != null) {
            viewModel.opened()
            onOpenBook(toOpen)
        }
    }
    LaunchedEffect(error) {
        if (error != null) {
            context.showToast(context.getString(error))
            viewModel.errorShown()
        }
    }

    val picker =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            uri?.let(viewModel::import)
        }

    val coverPicker =
        rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null && coverFor != null) cropping = uri
        }

    // The system's file browser, which hands over only the one file picked.
    val coverFilePicker =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null && coverFor != null) cropping = uri
        }

    val addBook = {
        // Some providers know an EPUB only as a stream of bytes.
        if (!importing) {
            picker.launch(arrayOf("application/epub+zip", "application/octet-stream"))
        }
    }

    if (isPhoneLandscape()) {
        Shelf(
            books = books,
            importing = importing,
            coverFile = viewModel::coverFile,
            onBack = onBack,
            onAdd = addBook,
            onOpenBook = onOpenBook,
            onOptions = { options = it },
        )
    } else
    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        floatingActionButton = {
            FloatingActionButton(
                elevation = FloatingActionButtonDefaults.elevation(0.dp, 0.dp, 0.dp, 0.dp),
                shape = PillShape,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                onClick = addBook,
            ) {
                Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.add_book))
            }
        },
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppIconButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    description = stringResource(R.string.back),
                    onClick = onBack,
                )
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = stringResource(R.string.books),
                        style = ScreenTitleStyle,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    books?.let {
                        Text(
                            text = pluralStringResource(R.plurals.book_count, it.size, it.size),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            if (importing) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    LoadingIndicator()
                }
            }

            if (books?.isEmpty() == true && !importing) {
                Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                    Text(
                        text = stringResource(R.string.no_books),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Adaptive(150.dp),
                modifier = Modifier.fillMaxSize(),
                contentPadding =
                    PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        bottom = padding.calculateBottomPadding() + 88.dp,
                    ),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                items(books.orEmpty(), key = { it.id }) { book ->
                    BookOnShelf(
                        book = book,
                        coverFile = viewModel::coverFile,
                        onOpen = { onOpenBook(book.id) },
                        onOptions = { options = book },
                        modifier = Modifier.animateItem(),
                    )
                }
            }
        }
    }

    cropping?.let { uri ->
        CoverCropDialog(
            uri = uri,
            onCrop = { picture ->
                coverFor?.let { viewModel.setCover(it, picture) }
                cropping = null
            },
            onFailed = {
                viewModel.coverFailed()
                cropping = null
            },
            onDismiss = { cropping = null },
        )
    }

    options?.let { book ->
        BookOptionsSheet(
            book = book,
            canReset = viewModel.hasCustomCover(book),
            onChangeCover = {
                options = null
                coverFor = book.id
                coverPicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            onCoverFromFile = {
                options = null
                coverFor = book.id
                coverFilePicker.launch(arrayOf("image/*"))
            },
            onResetCover = {
                options = null
                viewModel.resetCover(book)
            },
            onDelete = {
                options = null
                toDelete = book
            },
            onDismiss = { options = null },
        )
    }

    RYDialog(
        visible = toDelete != null,
        onDismissRequest = { toDelete = null },
        icon = { Icon(Icons.Rounded.Delete, contentDescription = null) },
        title = { Text(stringResource(R.string.delete_book)) },
        text = { Text(toDelete?.title.orEmpty()) },
        confirmButton = {
            DialogButton(
                onClick = {
                    toDelete?.let(viewModel::delete)
                    toDelete = null
                }
            ) {
                Text(stringResource(R.string.delete))
            }
        },
        dismissButton = {
            DialogButton(onClick = { toDelete = null }) { Text(stringResource(R.string.cancel)) }
        },
    )
}

@Composable
private fun BookOnShelf(
    book: Book,
    coverFile: (Book) -> File?,
    onOpen: () -> Unit,
    onOptions: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        BookCover(
            id = book.id,
            title = book.title.ifBlank { stringResource(R.string.untitled_book) },
            author = book.author,
            file = coverFile(book),
            modifier =
                Modifier.fillMaxWidth()
                    .aspectRatio(CoverRatio)
                    // Clipped here too, so the press does not show square corners.
                    .clip(NestedShape)
                    .combinedClickable(onClick = onOpen, onLongClick = onOptions),
        )
        Spacer(Modifier.height(10.dp))
        BookProgress(book.progress, Modifier.padding(horizontal = 8.dp))
        Text(
            text =
                if (book.openedAt == 0L) stringResource(R.string.not_started)
                else "${(book.progress * 100).toInt()}%",
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private const val CoverRatio = 0.7f

/** The library on a phone on its side: one row of covers as tall as the screen allows. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun Shelf(
    books: List<Book>?,
    importing: Boolean,
    coverFile: (Book) -> File?,
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onOpenBook: (String) -> Unit,
    onOptions: (Book) -> Unit,
) {
    Column(
        modifier =
            Modifier.fillMaxSize()
                .background(MaterialTheme.colorScheme.surface)
                .statusBarsPadding()
                .windowInsetsPadding(
                    WindowInsets.navigationBars.union(WindowInsets.displayCutout)
                        .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
                )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppIconButton(
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                description = stringResource(R.string.back),
                onClick = onBack,
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = stringResource(R.string.books),
                style = ScreenTitleStyle,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.width(12.dp))
            books?.let {
                Text(
                    text = pluralStringResource(R.plurals.book_count, it.size, it.size),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.weight(1f))
            if (importing) {
                LoadingIndicator()
            } else {
                AppIconButton(
                    icon = Icons.Rounded.Add,
                    description = stringResource(R.string.add_book),
                    container = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    onClick = onAdd,
                )
            }
        }

        if (books?.isEmpty() == true && !importing) {
            Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                Text(
                    text = stringResource(R.string.no_books),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }

        BoxWithConstraints(Modifier.fillMaxSize().padding(top = 8.dp)) {
            // What the progress line and the percentage take under the cover.
            val width = (maxHeight - 48.dp) * CoverRatio
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(books.orEmpty(), key = { it.id }) { book ->
                    BookOnShelf(
                        book = book,
                        coverFile = coverFile,
                        onOpen = { onOpenBook(book.id) },
                        onOptions = { onOptions(book) },
                        modifier = Modifier.width(width).animateItem(),
                    )
                }
            }
        }
    }
}
