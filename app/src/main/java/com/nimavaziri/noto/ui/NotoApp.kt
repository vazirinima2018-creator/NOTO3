package com.nimavaziri.noto.ui
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Interests
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WbSunny
import com.nimavaziri.noto.reminder.TaskReminderScheduler
import java.time.LocalTime
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nimavaziri.noto.R
import com.nimavaziri.noto.data.local.NoteEntity
import com.nimavaziri.noto.data.local.ProjectEntity
import com.nimavaziri.noto.data.local.TaskEntity
import com.nimavaziri.noto.data.preferences.UserPreferences
import com.nimavaziri.noto.data.repository.UnifiedSearchResult
import com.nimavaziri.noto.domain.link.LinkCandidate
import com.nimavaziri.noto.domain.link.SuggestedLinkMatcher
import com.nimavaziri.noto.domain.text.PersianNormalizer
import com.nimavaziri.noto.domain.time.JalaliCalendar
import com.nimavaziri.noto.domain.time.RecurrenceRule
import com.nimavaziri.noto.online.OnlineGateway
import java.time.LocalDate
enum class TopTab { TODAY, TASKS, NOTES, INTERESTS, MORE }
enum class TasksSubView { INBOX, TODAY, UPCOMING }
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun NotoApp(
    viewModel: NotoViewModel,
    onlineGateway: OnlineGateway
) {
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val notes by viewModel.notes.collectAsStateWithLifecycle()
    val recentNotes by viewModel.recentNotes.collectAsStateWithLifecycle()
    val projects by viewModel.projects.collectAsStateWithLifecycle()
    val interests by viewModel.interests.collectAsStateWithLifecycle()
    val financeTransactions by viewModel.financeTransactions.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
    val isPersian = prefs.languageTag.startsWith("fa")
    val todayIso = remember { viewModel.todayIso() }
    var currentTab by rememberSaveable { mutableStateOf(TopTab.TODAY) }
    var moreSubRoute by rememberSaveable { mutableStateOf<MoreDestination?>(null) }
    var showAddChooser by rememberSaveable { mutableStateOf(false) }
    var showSearchSheet by rememberSaveable { mutableStateOf(false) }
    var showProfileSheet by rememberSaveable { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<TaskEntity?>(null) }
    var creatingNewTask by rememberSaveable { mutableStateOf(false) }
    var editingNote by remember { mutableStateOf<NoteEntity?>(null) }
    var creatingNewNote by rememberSaveable { mutableStateOf(false) }
    var starterPrefillTitle by rememberSaveable { mutableStateOf("") }
    var starterPrefillBody by rememberSaveable { mutableStateOf("") }
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(R.drawable.ic_noto_lockup),
                            contentDescription = stringResource(R.string.app_name),
                            modifier = Modifier.height(28.dp),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.app_subtitle),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    TextButton(
                        onClick = { showProfileSheet = true },
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        FantasyVectorAvatar(
                            avatarId = prefs.userAvatarId,
                            auraId = prefs.userAuraId,
                            size = 32.dp
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(prefs.userFullName, style = MaterialTheme.typography.labelLarge)
                    }
                    val searchDesc = stringResource(R.string.action_search)
                    IconButton(
                        onClick = { showSearchSheet = true },
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .semantics { contentDescription = searchDesc }
                    ) {
                        Icon(Icons.Rounded.Search, contentDescription = null)
                    }
                }
            )
        },
        floatingActionButton = {
            if (currentTab != TopTab.INTERESTS && (currentTab != TopTab.MORE || moreSubRoute == null)) {
                ExtendedFloatingActionButton(
                    onClick = { showAddChooser = true },
                    icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                    text = { Text(stringResource(R.string.fab_add)) },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            }
        },
        bottomBar = {
            NavigationBar(tonalElevation = 0.dp) {
                NavigationBarItem(
                    selected = currentTab == TopTab.TODAY,
                    onClick = { currentTab = TopTab.TODAY; moreSubRoute = null },
                    icon = { Icon(Icons.Rounded.WbSunny, contentDescription = null) },
                    label = { Text(stringResource(R.string.nav_today)) }
                )
                NavigationBarItem(
                    selected = currentTab == TopTab.TASKS,
                    onClick = { currentTab = TopTab.TASKS; moreSubRoute = null },
                    icon = { Icon(Icons.Rounded.CheckCircleOutline, contentDescription = null) },
                    label = { Text(stringResource(R.string.nav_tasks)) }
                )
                NavigationBarItem(
                    selected = currentTab == TopTab.NOTES,
                    onClick = { currentTab = TopTab.NOTES; moreSubRoute = null },
                    icon = { Icon(Icons.Rounded.Description, contentDescription = null) },
                    label = { Text(stringResource(R.string.nav_notes)) }
                )
                NavigationBarItem(
                    selected = currentTab == TopTab.INTERESTS,
                    onClick = { currentTab = TopTab.INTERESTS; moreSubRoute = null },
                    icon = { Icon(Icons.Rounded.Interests, contentDescription = null) },
                    label = { Text(stringResource(R.string.nav_interests)) }
                )
                NavigationBarItem(
                    selected = currentTab == TopTab.MORE,
                    onClick = { currentTab = TopTab.MORE; moreSubRoute = null },
                    icon = { Icon(Icons.Rounded.MoreHoriz, contentDescription = null) },
                    label = { Text(stringResource(R.string.nav_more)) }
                )
            }
        }
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                BoxBannerWrapper(
                    prefs = prefs,
                    isPersian = isPersian,
                    currentTab = currentTab,
                    onEditProfile = { showProfileSheet = true }
                )
            when {
                creatingNewNote || editingNote != null -> {
                    NoteEditorScreen(
                        existing = editingNote,
                        initialTitle = starterPrefillTitle,
                        initialBody = starterPrefillBody,
                        projects = projects,
                        allTasks = tasks,
                        onSave = { id, title, body, pid ->
                            viewModel.saveNote(id, title, body, pid)
                            creatingNewNote = false
                            editingNote = null
                            starterPrefillTitle = ""
                            starterPrefillBody = ""
                        },
                        onDelete = { id ->
                            viewModel.deleteNote(id)
                            creatingNewNote = false
                            editingNote = null
                        },
                        onLinkTask = { taskId, noteId -> viewModel.linkTaskToNote(taskId, noteId) },
                        onCancel = {
                            creatingNewNote = false
                            editingNote = null
                            starterPrefillTitle = ""
                            starterPrefillBody = ""
                        }
                    )
                }
                currentTab == TopTab.TODAY -> {
                    TodayScreen(
                        todayIso = todayIso,
                        isPersian = isPersian,
                        tasks = tasks,
                        recentNotes = recentNotes,
                        notesById = notes.associateBy { it.id },
                        showPodcastShortcut = prefs.showPodcastShortcutOnToday,
                        onQuickAdd = viewModel::quickAddTodayTask,
                        onToggleTask = viewModel::toggleTaskCompleted,
                        onEditTask = { editingTask = it },
                        onOpenNote = { editingNote = it },
                        onOpenPodcast = {
                            currentTab = TopTab.MORE
                            moreSubRoute = MoreDestination.PODCAST
                        }
                    )
                }
                currentTab == TopTab.TASKS -> {
                    TasksScreen(
                        todayIso = todayIso,
                        isPersian = isPersian,
                        tasks = tasks,
                        projects = projects,
                        notesById = notes.associateBy { it.id },
                        onToggleTask = viewModel::toggleTaskCompleted,
                        onEditTask = { editingTask = it },
                        onNewTask = { creatingNewTask = true },
                        onCreateProject = { name -> viewModel.saveProject(name, "#286B5D") }
                    )
                }
                currentTab == TopTab.NOTES -> {
                    NotesScreen(
                        notes = notes,
                        projectsById = projects.associateBy { it.id },
                        onNewNote = {
                            starterPrefillTitle = ""
                            starterPrefillBody = ""
                            creatingNewNote = true
                        },
                        onPickStarter = { t, b ->
                            starterPrefillTitle = t
                            starterPrefillBody = b
                            creatingNewNote = true
                        },
                        onOpenNote = { editingNote = it },
                        onOpenSearch = { showSearchSheet = true }
                    )
                }
                currentTab == TopTab.INTERESTS -> {
                    InterestsHubScreen(
                        todayIso = todayIso,
                        isPersian = isPersian,
                        interests = interests,
                        transactions = financeTransactions,
                        onAddInterest = viewModel::addInterest,
                        onCycleStatus = viewModel::cycleInterestStatus,
                        onUpdateRating = viewModel::updateInterestRating,
                        onDeleteInterest = viewModel::deleteInterest,
                        onAddTransaction = viewModel::addFinanceTransaction,
                        onDeleteTransaction = viewModel::deleteFinanceTransaction
                    )
                }
                currentTab == TopTab.MORE -> {
                    MoreContainerScreen(
                        destination = moreSubRoute,
                        onSelectDestination = { moreSubRoute = it },
                        viewModel = viewModel,
                        onlineGateway = onlineGateway
                    )
                }
            }
            }
        }
    }
    if (showProfileSheet) {
        ProfileEditorSheet(
            prefs = prefs,
            isPersian = isPersian,
            onDismiss = { showProfileSheet = false },
            onSave = { fullName, roleTitle, city, bioMotto, avatarId, auraId ->
                viewModel.updateUserProfile(fullName, roleTitle, city, bioMotto, avatarId, auraId)
                showProfileSheet = false
            }
        )
    }
    // Prominent "+" button opens ONLY two clear actions: New Task | New Note
    if (showAddChooser) {
        ModalBottomSheet(onDismissRequest = { showAddChooser = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(R.string.fab_choose_title),
                    style = MaterialTheme.typography.titleMedium
                )
                Button(
                    onClick = {
                        showAddChooser = false
                        creatingNewTask = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 52.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Rounded.CheckCircleOutline, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.action_new_task))
                }
                OutlinedButton(
                    onClick = {
                        showAddChooser = false
                        starterPrefillTitle = ""
                        starterPrefillBody = ""
                        creatingNewNote = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 52.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Rounded.Description, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.action_new_note))
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
    if (creatingNewTask || editingTask != null) {
        TaskEditorSheet(
            existing = editingTask,
            todayIso = todayIso,
            isPersian = isPersian,
            projects = projects,
            notes = notes,
            onDismiss = {
                creatingNewTask = false
                editingTask = null
            },
            onSave = { id, title, dueIso, remHour, remMin, exact, rec, pid, nid ->
                viewModel.saveTask(id, title, dueIso, remHour, remMin, exact, rec, pid, nid)
                creatingNewTask = false
                editingTask = null
            },
            onDelete = { id ->
                viewModel.deleteTask(id)
                creatingNewTask = false
                editingTask = null
            }
        )
    }
    if (showSearchSheet) {
        ModalBottomSheet(onDismissRequest = { showSearchSheet = false }) {
            UnifiedSearchSheet(
                query = searchQuery,
                results = searchResults,
                onQueryChange = viewModel::updateSearchQuery,
                onSelectTask = {
                    showSearchSheet = false
                    editingTask = it
                },
                onSelectNote = {
                    showSearchSheet = false
                    editingNote = it
                }
            )
        }
    }
}
@Composable
private fun TodayScreen(
    todayIso: String,
    isPersian: Boolean,
    tasks: List<TaskEntity>,
    recentNotes: List<NoteEntity>,
    notesById: Map<Long, NoteEntity>,
    showPodcastShortcut: Boolean,
    onQuickAdd: (String) -> Unit,
    onToggleTask: (TaskEntity) -> Unit,
    onEditTask: (TaskEntity) -> Unit,
    onOpenNote: (NoteEntity) -> Unit,
    onOpenPodcast: () -> Unit
) {
    var quickTitle by rememberSaveable { mutableStateOf("") }
    val overdue = remember(tasks, todayIso) {
        tasks.filter { !it.isCompleted && it.dueDateIso != null && it.dueDateIso < todayIso }
    }
    val dueToday = remember(tasks, todayIso) {
        tasks.filter { !it.isCompleted && it.dueDateIso == todayIso }
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.nav_today),
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = JalaliCalendar.formatForDisplay(todayIso, isPersian),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (showPodcastShortcut) {
            item {
                OutlinedButton(
                    onClick = onOpenPodcast,
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Rounded.Headphones, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.nav_podcast))
                }
            }
        }
        // Quick Task Capture
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = quickTitle,
                    onValueChange = { quickTitle = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text(stringResource(R.string.today_quick_hint)) },
                    shape = RoundedCornerShape(16.dp)
                )
                Button(
                    onClick = {
                        if (quickTitle.isNotBlank()) {
                            onQuickAdd(quickTitle)
                            quickTitle = ""
                        }
                    },
                    enabled = quickTitle.isNotBlank(),
                    modifier = Modifier.defaultMinSize(minHeight = 52.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(stringResource(R.string.today_add_btn))
                }
            }
        }
        if (overdue.isNotEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.section_overdue),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }
            items(overdue, key = { "ov_${it.id}" }) { task ->
                TaskRowCard(
                    task = task,
                    todayIso = todayIso,
                    isPersian = isPersian,
                    relatedNote = task.relatedNoteId?.let { notesById[it] },
                    onToggle = { onToggleTask(task) },
                    onEdit = { onEditTask(task) }
                )
            }
        }
        if (dueToday.isNotEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.section_due_today),
                    style = MaterialTheme.typography.titleMedium
                )
            }
            items(dueToday, key = { "td_${it.id}" }) { task ->
                TaskRowCard(
                    task = task,
                    todayIso = todayIso,
                    isPersian = isPersian,
                    relatedNote = task.relatedNoteId?.let { notesById[it] },
                    onToggle = { onToggleTask(task) },
                    onEdit = { onEditTask(task) }
                )
            }
        }
        if (overdue.isEmpty() && dueToday.isEmpty()) {
            item {
                OutlinedCard(
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = stringResource(R.string.empty_today_body),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
        }
        if (recentNotes.isNotEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.section_recent_notes),
                    style = MaterialTheme.typography.titleMedium
                )
            }
            items(recentNotes, key = { "rn_${it.id}" }) { note ->
                OutlinedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenNote(note) },
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = note.title.ifBlank { note.body.lineSequence().firstOrNull().orEmpty() },
                            style = MaterialTheme.typography.titleMedium
                        )
                        if (note.body.isNotBlank()) {
                            Text(
                                text = note.body.replace('\n', ' ').take(100),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(72.dp)) }
    }
}
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TasksScreen(
    todayIso: String,
    isPersian: Boolean,
    tasks: List<TaskEntity>,
    projects: List<ProjectEntity>,
    notesById: Map<Long, NoteEntity>,
    onToggleTask: (TaskEntity) -> Unit,
    onEditTask: (TaskEntity) -> Unit,
    onNewTask: () -> Unit,
    onCreateProject: (String) -> Unit
) {
    var subView by rememberSaveable { mutableStateOf(TasksSubView.INBOX) }
    var selectedProjectId by rememberSaveable { mutableStateOf<Long?>(null) }
    var showNewProjectDialog by rememberSaveable { mutableStateOf(false) }
    var newProjectName by rememberSaveable { mutableStateOf("") }
    val filtered = remember(tasks, subView, selectedProjectId, todayIso) {
        tasks.filter { t ->
            val projectMatch = selectedProjectId == null || t.projectId == selectedProjectId
            val viewMatch = when (subView) {
                TasksSubView.INBOX -> t.dueDateIso == null
                TasksSubView.TODAY -> t.dueDateIso != null && t.dueDateIso <= todayIso
                TasksSubView.UPCOMING -> t.dueDateIso != null && t.dueDateIso > todayIso
            }
            projectMatch && viewMatch
        }
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = subView == TasksSubView.INBOX,
                    onClick = { subView = TasksSubView.INBOX },
                    label = { Text(stringResource(R.string.tab_inbox)) }
                )
                FilterChip(
                    selected = subView == TasksSubView.TODAY,
                    onClick = { subView = TasksSubView.TODAY },
                    label = { Text(stringResource(R.string.tab_today)) }
                )
                FilterChip(
                    selected = subView == TasksSubView.UPCOMING,
                    onClick = { subView = TasksSubView.UPCOMING },
                    label = { Text(stringResource(R.string.tab_upcoming)) }
                )
            }
        }
        item {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = selectedProjectId == null,
                    onClick = { selectedProjectId = null },
                    label = { Text(stringResource(R.string.filter_all_projects)) }
                )
                projects.forEach { proj ->
                    FilterChip(
                        selected = selectedProjectId == proj.id,
                        onClick = { selectedProjectId = proj.id },
                        label = { Text(proj.name) }
                    )
                }
                TextButton(
                    onClick = { showNewProjectDialog = true },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(stringResource(R.string.action_new_project))
                }
            }
        }
        if (filtered.isEmpty()) {
            item {
                OutlinedCard(shape = RoundedCornerShape(16.dp)) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(stringResource(R.string.empty_tasks_body))
                        Button(
                            onClick = onNewTask,
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text(stringResource(R.string.action_new_task))
                        }
                    }
                }
            }
        } else {
            items(filtered, key = { it.id }) { task ->
                TaskRowCard(
                    task = task,
                    todayIso = todayIso,
                    isPersian = isPersian,
                    relatedNote = task.relatedNoteId?.let { notesById[it] },
                    onToggle = { onToggleTask(task) },
                    onEdit = { onEditTask(task) }
                )
            }
        }
        item { Spacer(Modifier.height(72.dp)) }
    }
    if (showNewProjectDialog) {
        AlertDialog(
            onDismissRequest = { showNewProjectDialog = false },
            title = { Text(stringResource(R.string.action_new_project)) },
            text = {
                OutlinedTextField(
                    value = newProjectName,
                    onValueChange = { newProjectName = it },
                    label = { Text(stringResource(R.string.project_name_label)) },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newProjectName.isNotBlank()) {
                            onCreateProject(newProjectName)
                            newProjectName = ""
                            showNewProjectDialog = false
                        }
                    }
                ) { Text(stringResource(R.string.action_save)) }
            },
            dismissButton = {
                TextButton(onClick = { showNewProjectDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TaskRowCard(
    task: TaskEntity,
    todayIso: String,
    isPersian: Boolean,
    relatedNote: NoteEntity?,
    onToggle: () -> Unit,
    onEdit: () -> Unit
) {
    val isOverdue = !task.isCompleted && task.dueDateIso != null && task.dueDateIso < todayIso
    val toggleDesc = stringResource(if (task.isCompleted) R.string.mark_incomplete else R.string.mark_complete)
    val editDesc = stringResource(R.string.action_edit)
    OutlinedCard(
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            1.dp,
            if (isOverdue) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onToggle,
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .semantics { contentDescription = toggleDesc }
            ) {
                Icon(
                    imageVector = if (task.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = null,
                    tint = if (task.isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onEdit() }
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.bodyLarge,
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (isOverdue) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "${stringResource(R.string.status_overdue)} • ${JalaliCalendar.formatShort(task.dueDateIso!!, isPersian)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    } else if (task.dueDateIso != null) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.Event,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = JalaliCalendar.formatShort(task.dueDateIso, isPersian),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (task.reminderLocalHour != null && task.reminderLocalMinute != null) {
                        val hh = "%02d:%02d".format(task.reminderLocalHour, task.reminderLocalMinute)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (isPersian) PersianNormalizer.toPersianDigits(hh) else hh,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (relatedNote != null) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.Link,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = relatedNote.title.ifBlank { stringResource(R.string.search_type_note) },
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
            TextButton(
                onClick = onEdit,
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .semantics { contentDescription = editDesc }
            ) {
                Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text(stringResource(R.string.action_edit))
            }
        }
    }
}
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun TaskEditorSheet(
    existing: TaskEntity?,
    todayIso: String,
    isPersian: Boolean,
    projects: List<ProjectEntity>,
    notes: List<NoteEntity>,
    onDismiss: () -> Unit,
    onSave: (Long, String, String?, Int?, Int?, Boolean, RecurrenceRule, Long?, Long?) -> Unit,
    onDelete: (Long) -> Unit
) {
    val context = LocalContext.current
    var title by rememberSaveable(existing?.id) { mutableStateOf(existing?.title.orEmpty()) }
    var dueDateIso by rememberSaveable(existing?.id) { mutableStateOf(existing?.dueDateIso) }
    var remHour by rememberSaveable(existing?.id) { mutableStateOf(existing?.reminderLocalHour) }
    var remMinute by rememberSaveable(existing?.id) { mutableStateOf(existing?.reminderLocalMinute) }
    var exactAlarm by rememberSaveable(existing?.id) { mutableStateOf(existing?.requestExactAlarm ?: true) }
    var recurrence by rememberSaveable(existing?.id) {
        mutableStateOf(RecurrenceRule.fromStorage(existing?.recurrenceRule))
    }
    var projectId by rememberSaveable(existing?.id) { mutableStateOf(existing?.projectId) }
    var relatedNoteId by rememberSaveable(existing?.id) { mutableStateOf(existing?.relatedNoteId) }
    var showMoreOptions by rememberSaveable { mutableStateOf(existing != null) }
    var showNotifRationale by rememberSaveable { mutableStateOf(false) }
    val notifPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* Scheduled either way; system displays notification if granted */ }
    val tomorrowIso = remember(todayIso) { LocalDate.parse(todayIso).plusDays(1).toString() }
    val suggestedNotes = remember(title, projectId, relatedNoteId, notes) {
        SuggestedLinkMatcher.suggestNotesForTask(
            taskTitle = title,
            taskProjectId = projectId,
            currentlyLinkedNoteId = relatedNoteId,
            allNotes = notes.map { LinkCandidate(it.id, it.title, it.body, it.projectId) }
        )
    }
    ModalBottomSheet(onDismissRequest = onDismiss) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.task_title_label)) },
                    shape = RoundedCornerShape(16.dp)
                )
            }
            // Easy optional Due Date
            item {
                Text(stringResource(R.string.task_due_date), style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = dueDateIso == todayIso,
                        onClick = { dueDateIso = todayIso },
                        label = { Text(stringResource(R.string.task_set_today)) }
                    )
                    FilterChip(
                        selected = dueDateIso == tomorrowIso,
                        onClick = { dueDateIso = tomorrowIso },
                        label = { Text(stringResource(R.string.task_set_tomorrow)) }
                    )
                    if (dueDateIso != null) {
                        FilterChip(
                            selected = false,
                            onClick = { dueDateIso = null },
                            label = { Text(stringResource(R.string.task_clear_date)) }
                        )
                    }
                }
                if (dueDateIso != null) {
                    Text(
                        text = JalaliCalendar.formatForDisplay(dueDateIso!!, isPersian),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            // Rich & Reliable Local Notification Reminder Picker (Custom HH:mm + Quick Presets + Instant Test)
            item {
                Text(stringResource(R.string.task_reminder), style = MaterialTheme.typography.labelLarge)
                val requestNotifIfNeeded = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                        ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.POST_NOTIFICATIONS
                        ) != PackageManager.PERMISSION_GRANTED
                    ) {
                        showNotifRationale = true
                    }
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = false,
                        onClick = {
                            val plus10 = LocalTime.now().plusMinutes(10)
                            remHour = plus10.hour; remMinute = plus10.minute
                            if (dueDateIso == null) dueDateIso = todayIso
                            requestNotifIfNeeded()
                        },
                        label = { Text(if (isPersian) "۱۰ دقیقه دیگر" else "In 10 min") }
                    )
                    FilterChip(
                        selected = remHour == 9 && remMinute == 0,
                        onClick = {
                            remHour = 9; remMinute = 0
                            if (dueDateIso == null) dueDateIso = todayIso
                            requestNotifIfNeeded()
                        },
                        label = { Text(stringResource(R.string.task_set_reminder_9am)) }
                    )
                    FilterChip(
                        selected = remHour == 14 && remMinute == 0,
                        onClick = {
                            remHour = 14; remMinute = 0
                            if (dueDateIso == null) dueDateIso = todayIso
                            requestNotifIfNeeded()
                        },
                        label = { Text(if (isPersian) "ساعت ۱۴:۰۰" else "14:00") }
                    )
                    FilterChip(
                        selected = remHour == 18 && remMinute == 0,
                        onClick = {
                            remHour = 18; remMinute = 0
                            if (dueDateIso == null) dueDateIso = todayIso
                            requestNotifIfNeeded()
                        },
                        label = { Text(stringResource(R.string.task_set_reminder_6pm)) }
                    )
                    FilterChip(
                        selected = remHour == 21 && remMinute == 0,
                        onClick = {
                            remHour = 21; remMinute = 0
                            if (dueDateIso == null) dueDateIso = todayIso
                            requestNotifIfNeeded()
                        },
                        label = { Text(if (isPersian) "ساعت ۲۱:۰۰" else "21:00") }
                    )
                    FilterChip(
                        selected = remHour == null,
                        onClick = { remHour = null; remMinute = null },
                        label = { Text(stringResource(R.string.task_clear_reminder)) }
                    )
                }
                if (remHour != null && remMinute != null) {
                    val formattedTime = "%02d:%02d".format(remHour, remMinute)
                    OutlinedCard(
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.padding(top = 6.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (isPersian) "زمان دقیق اعلان: ${PersianNormalizer.toPersianDigits(formattedTime)}"
                                    else "Notification time: $formattedTime",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                OutlinedButton(
                                    onClick = {
                                        val sent = TaskReminderScheduler.sendImmediateTestNotification(
                                            context,
                                            title.ifBlank { if (isPersian) "تست اعلان یادآور کار" else "Task reminder test" }
                                        )
                                        if (!sent) showNotifRationale = true
                                    }
                                ) {
                                    Icon(Icons.Rounded.NotificationsActive, null, Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(if (isPersian) "تست اعلان" else "Test Alert")
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = { remHour = ((remHour ?: 9) + 23) % 24 }) {
                                        Icon(Icons.Rounded.Remove, contentDescription = "-1h")
                                    }
                                    Text(if (isPersian) "ساعت" else "Hour", style = MaterialTheme.typography.labelMedium)
                                    IconButton(onClick = { remHour = ((remHour ?: 9) + 1) % 24 }) {
                                        Icon(Icons.Rounded.Add, contentDescription = "+1h")
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = { remMinute = ((remMinute ?: 0) + 55) % 60 }) {
                                        Icon(Icons.Rounded.Remove, contentDescription = "-5m")
                                    }
                                    Text(if (isPersian) "دقیقه (۵±)" else "Min (±5)", style = MaterialTheme.typography.labelMedium)
                                    IconButton(onClick = { remMinute = ((remMinute ?: 0) + 5) % 60 }) {
                                        Icon(Icons.Rounded.Add, contentDescription = "+5m")
                                    }
                                }
                            }
                        }
                    }
                }
            }
            // Progressive disclosure: "More options"
            item {
                TextButton(
                    onClick = { showMoreOptions = !showMoreOptions },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(
                        stringResource(
                            if (showMoreOptions) R.string.task_hide_options else R.string.task_more_options
                        )
                    )
                }
            }
            if (showMoreOptions) {
                if (remHour != null) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stringResource(R.string.task_exact_alarm),
                                modifier = Modifier.weight(1f)
                            )
                            Switch(checked = exactAlarm, onCheckedChange = { exactAlarm = it })
                        }
                    }
                }
                item {
                    Text(stringResource(R.string.task_recurrence), style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            RecurrenceRule.NONE to R.string.rec_none,
                            RecurrenceRule.DAILY to R.string.rec_daily,
                            RecurrenceRule.WEEKDAYS to R.string.rec_weekdays,
                            RecurrenceRule.WEEKLY to R.string.rec_weekly,
                            RecurrenceRule.MONTHLY to R.string.rec_monthly
                        ).forEach { (rule, labelRes) ->
                            FilterChip(
                                selected = recurrence == rule,
                                onClick = { recurrence = rule },
                                label = { Text(stringResource(labelRes)) }
                            )
                        }
                    }
                }
                if (projects.isNotEmpty()) {
                    item {
                        Text(stringResource(R.string.task_project_optional), style = MaterialTheme.typography.labelLarge)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = projectId == null,
                                onClick = { projectId = null },
                                label = { Text(stringResource(R.string.project_none)) }
                            )
                            projects.forEach { p ->
                                FilterChip(
                                    selected = projectId == p.id,
                                    onClick = { projectId = p.id },
                                    label = { Text(p.name) }
                                )
                            }
                        }
                    }
                }
                // Related Note section (explicit user approval required)
                if (notes.isNotEmpty()) {
                    item {
                        Text(stringResource(R.string.related_section), style = MaterialTheme.typography.labelLarge)
                        val currentLinked = notes.firstOrNull { it.id == relatedNoteId }
                        if (currentLinked != null) {
                            OutlinedCard(shape = RoundedCornerShape(12.dp)) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = currentLinked.title.ifBlank { stringResource(R.string.search_type_note) },
                                        modifier = Modifier.weight(1f)
                                    )
                                    TextButton(onClick = { relatedNoteId = null }) {
                                        Text(stringResource(R.string.action_unlink))
                                    }
                                }
                            }
                        } else if (suggestedNotes.isNotEmpty()) {
                            Text(
                                text = stringResource(R.string.suggested_notes),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            suggestedNotes.forEach { cand ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(cand.title, modifier = Modifier.weight(1f))
                                    OutlinedButton(onClick = { relatedNoteId = cand.id }) {
                                        Text(stringResource(R.string.action_link))
                                    }
                                }
                            }
                        }
                    }
                }
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (existing != null) {
                        OutlinedButton(
                            onClick = { onDelete(existing.id) },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error)
                        }
                    }
                    Button(
                        onClick = {
                            onSave(
                                existing?.id ?: 0L,
                                title,
                                dueDateIso,
                                remHour,
                                remMinute,
                                exactAlarm,
                                recurrence,
                                projectId,
                                relatedNoteId
                            )
                        },
                        enabled = title.isNotBlank(),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(stringResource(R.string.action_save))
                    }
                }
                Spacer(Modifier.height(20.dp))
            }
        }
    }
    if (showNotifRationale && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        AlertDialog(
            onDismissRequest = { showNotifRationale = false },
            title = { Text(stringResource(R.string.task_reminder)) },
            text = { Text(stringResource(R.string.notif_permission_rationale)) },
            confirmButton = {
                Button(onClick = {
                    showNotifRationale = false
                    notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }) { Text(stringResource(R.string.action_done)) }
            },
            dismissButton = {
                TextButton(onClick = { showNotifRationale = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NotesScreen(
    notes: List<NoteEntity>,
    projectsById: Map<Long, ProjectEntity>,
    onNewNote: () -> Unit,
    onPickStarter: (String, String) -> Unit,
    onOpenNote: (NoteEntity) -> Unit,
    onOpenSearch: () -> Unit
) {
    val dailyTitle = stringResource(R.string.starter_daily_title)
    val dailyBody = stringResource(R.string.starter_daily_body)
    val shopTitle = stringResource(R.string.starter_shopping_title)
    val shopBody = stringResource(R.string.starter_shopping_body)
    val meetTitle = stringResource(R.string.starter_meeting_title)
    val meetBody = stringResource(R.string.starter_meeting_body)
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenSearch,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Rounded.Search, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.search_placeholder))
                }
                Button(
                    onClick = onNewNote,
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(stringResource(R.string.action_new_note))
                }
            }
        }
        // Helpful starting points instead of a confusing blank page
        item {
            Text(stringResource(R.string.starter_heading), style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(6.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { onPickStarter(dailyTitle, dailyBody) }) { Text(dailyTitle) }
                OutlinedButton(onClick = { onPickStarter(shopTitle, shopBody) }) { Text(shopTitle) }
                OutlinedButton(onClick = { onPickStarter(meetTitle, meetBody) }) { Text(meetTitle) }
            }
        }
        if (notes.isEmpty()) {
            item {
                OutlinedCard(shape = RoundedCornerShape(16.dp)) {
                    Text(
                        text = stringResource(R.string.empty_notes_body),
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(notes, key = { it.id }) { note ->
                OutlinedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenNote(note) },
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = note.title.ifBlank { note.body.lineSequence().firstOrNull().orEmpty() },
                            style = MaterialTheme.typography.titleMedium
                        )
                        note.projectId?.let { pid ->
                            projectsById[pid]?.let { proj ->
                                Text(
                                    text = proj.name,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        if (note.body.isNotBlank()) {
                            Text(
                                text = note.body.replace('\n', ' ').take(120),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(72.dp)) }
    }
}
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NoteEditorScreen(
    existing: NoteEntity?,
    initialTitle: String,
    initialBody: String,
    projects: List<ProjectEntity>,
    allTasks: List<TaskEntity>,
    onSave: (Long, String, String, Long?) -> Unit,
    onDelete: (Long) -> Unit,
    onLinkTask: (Long, Long?) -> Unit,
    onCancel: () -> Unit
) {
    var title by rememberSaveable(existing?.id) { mutableStateOf(existing?.title ?: initialTitle) }
    var body by rememberSaveable(existing?.id) { mutableStateOf(existing?.body ?: initialBody) }
    var projectId by rememberSaveable(existing?.id) { mutableStateOf(existing?.projectId) }
    val relatedTasks = remember(existing?.id, allTasks) {
        if (existing == null) emptyList() else allTasks.filter { it.relatedNoteId == existing.id }
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onCancel,
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(stringResource(R.string.action_cancel))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (existing != null) {
                        OutlinedButton(
                            onClick = { onDelete(existing.id) },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        ) {
                            Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error)
                        }
                    }
                    Button(
                        onClick = { onSave(existing?.id ?: 0L, title, body, projectId) },
                        enabled = title.isNotBlank() || body.isNotBlank(),
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(stringResource(R.string.action_done))
                    }
                }
            }
        }
        item {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.note_title_label)) },
                shape = RoundedCornerShape(16.dp)
            )
        }
        // Basic formatting helpers (plain text headings, lists, checklists — never a complex block editor)
        item {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { body = if (body.isEmpty()) "# " else "$body\n# " }) {
                    Text(stringResource(R.string.fmt_heading))
                }
                OutlinedButton(onClick = { body = if (body.isEmpty()) "- " else "$body\n- " }) {
                    Text(stringResource(R.string.fmt_bullet))
                }
                OutlinedButton(onClick = { body = if (body.isEmpty()) "- [ ] " else "$body\n- [ ] " }) {
                    Text(stringResource(R.string.fmt_checklist))
                }
            }
        }
        item {
            OutlinedTextField(
                value = body,
                onValueChange = { body = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 220.dp),
                label = { Text(stringResource(R.string.note_body_label)) },
                shape = RoundedCornerShape(16.dp)
            )
        }
        if (projects.isNotEmpty()) {
            item {
                Text(stringResource(R.string.task_project_optional), style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = projectId == null,
                        onClick = { projectId = null },
                        label = { Text(stringResource(R.string.project_none)) }
                    )
                    projects.forEach { p ->
                        FilterChip(
                            selected = projectId == p.id,
                            onClick = { projectId = p.id },
                            label = { Text(p.name) }
                        )
                    }
                }
            }
        }
        if (existing != null) {
            item {
                Text(stringResource(R.string.related_section), style = MaterialTheme.typography.titleMedium)
            }
            items(relatedTasks, key = { "rel_${it.id}" }) { t ->
                OutlinedCard(shape = RoundedCornerShape(12.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(t.title, modifier = Modifier.weight(1f))
                        TextButton(onClick = { onLinkTask(t.id, null) }) {
                            Text(stringResource(R.string.action_unlink))
                        }
                    }
                }
            }
        }
    }
}
@Composable
private fun UnifiedSearchSheet(
    query: String,
    results: List<UnifiedSearchResult>,
    onQueryChange: (String) -> Unit,
    onSelectTask: (TaskEntity) -> Unit,
    onSelectNote: (NoteEntity) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(stringResource(R.string.search_placeholder)) },
            shape = RoundedCornerShape(16.dp)
        )
        if (query.isNotBlank() && results.isEmpty()) {
            Text(stringResource(R.string.search_empty), color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(results, key = { "${it::class.simpleName}_${it.id}" }) { hit ->
                    OutlinedCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                when (hit) {
                                    is UnifiedSearchResult.TaskHit -> onSelectTask(hit.task)
                                    is UnifiedSearchResult.NoteHit -> onSelectNote(hit.note)
                                }
                            },
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = stringResource(
                                        when (hit) {
                                            is UnifiedSearchResult.TaskHit -> R.string.search_type_task
                                            is UnifiedSearchResult.NoteHit -> R.string.search_type_note
                                        }
                                    ),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(hit.title, style = MaterialTheme.typography.titleMedium)
                                if (hit.subtitle.isNotBlank()) {
                                    Text(
                                        hit.subtitle,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(20.dp))
    }
}
@Composable
private fun BoxBannerWrapper(
    prefs: UserPreferences,
    isPersian: Boolean,
    currentTab: TopTab,
    onEditProfile: () -> Unit
) {
    val label = when (currentTab) {
        TopTab.TODAY -> if (isPersian) "سلام،" else "Hello,"
        TopTab.TASKS -> if (isPersian) "میز کارِ" else "Workspace of"
        TopTab.NOTES -> if (isPersian) "دفتر یادداشتِ" else "Notebook of"
        TopTab.INTERESTS -> if (isPersian) "دنیای علاقه‌مندی‌های" else "Interests & Finance of"
        TopTab.MORE -> if (isPersian) "پروفایلِ" else "Profile:"
    }
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        UserProfileBannerCard(
            prefs = prefs,
            isPersian = isPersian,
            pageContextLabel = label,
            onEditClick = onEditProfile
        )
    }
}
