package com.carvolf.carvolfbms.app.services

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carvolf.carvolfbms.app.create.BoundTextField
import com.carvolf.carvolfbms.app.ghostm.GmIcons
import com.carvolf.carvolfbms.app.ghostm.components.ButtonVariant
import com.carvolf.carvolfbms.app.ghostm.components.GmAlert
import com.carvolf.carvolfbms.app.ghostm.components.GmButton
import com.carvolf.carvolfbms.app.ghostm.components.GmCard
import com.carvolf.carvolfbms.app.ghostm.components.GmConfirmDialog
import com.carvolf.carvolfbms.app.ghostm.components.GmDialog
import com.carvolf.carvolfbms.app.ghostm.components.GmDivider
import com.carvolf.carvolfbms.app.ghostm.components.GmEmptyState
import com.carvolf.carvolfbms.app.ghostm.components.GmErrorState
import com.carvolf.carvolfbms.app.ghostm.components.GmFab
import com.carvolf.carvolfbms.app.ghostm.components.GmFabClearance
import com.carvolf.carvolfbms.app.ghostm.components.GmListRow
import com.carvolf.carvolfbms.app.ghostm.components.GmListSkeleton
import com.carvolf.carvolfbms.app.ghostm.components.GmMenuItem
import com.carvolf.carvolfbms.app.ghostm.components.GmOverflowMenu
import com.carvolf.carvolfbms.app.ghostm.components.GmPage
import com.carvolf.carvolfbms.app.ghostm.components.GmSearchField
import com.carvolf.carvolfbms.app.ghostm.components.GmTopBar
import com.carvolf.carvolfbms.app.ghostm.components.LocalGmBottomBarClearance
import com.carvolf.carvolfbms.app.ghostm.tokens.GmSpacing
import com.carvolf.carvolfbms.app.ghostm.tokens.Tone
import com.carvolf.carvolfbms.app.modules.AppScope
import com.carvolf.carvolfbms.app.ui.StatusBadge
import com.carvolf.carvolfbms.app.ui.Statuses
import com.carvolf.carvolfbms.app.ui.formatDuration
import com.carvolf.carvolfbms.shared.api.GarageService
import com.carvolf.carvolfbms.shared.api.rights
import com.carvolf.carvolfbms.shared.auth.AuthRepository
import com.carvolf.carvolfbms.shared.create.searchServices
import com.carvolf.carvolfbms.shared.create.serviceCategories
import com.carvolf.carvolfbms.shared.create.servicesByCategory
import com.carvolf.carvolfbms.shared.format.formatRupees
import com.carvolf.carvolfbms.shared.format.plural
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

internal const val NO_CATEGORY = "Other Services"

/**
 * Settings → Services, as on the web: the garage's own services by category, with search. People the server lets edit
 * ([com.carvolf.carvolfbms.shared.api.GarageServices.canEdit]) add, edit, switch and delete them; others only read.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServicesScreen(onBack: () -> Unit, viewModel: ServicesViewModel = koinViewModel()) {
    val remote by viewModel.services.collectAsStateWithLifecycle()
    val busy by viewModel.busy.collectAsStateWithLifecycle()
    val rename by viewModel.rename.collectAsStateWithLifecycle()
    val me by koinInject<AuthRepository>().current.collectAsStateWithLifecycle()
    val toasts = remember { SnackbarHostState() }
    LaunchedEffect(viewModel) { viewModel.messages.collect { toasts.showSnackbar(it) } }
    val search = rememberTextFieldState()
    // By id and name, so an open form or question survives rotation. "" is a new service.
    var editing by rememberSaveable { mutableStateOf<String?>(null) }
    var removing by rememberSaveable { mutableStateOf<String?>(null) }
    var removingCategory by rememberSaveable { mutableStateOf<String?>(null) }

    // Switched off, or no longer allowed, while this was open: drop the list too.
    val allowed = me?.rights?.let(AppScope::canSeeServices) != false
    val data = remote.data?.takeIf { allowed }
    val canEdit = data?.canEdit == true
    GmPage(
        toasts = toasts,
        systemBarInsets = false,
        topBar = { GmTopBar("Services", onBack = onBack, showTitle = true) },
        floatingActionButton = { if (canEdit) GmFab("Add service", onClick = { editing = "" }) },
    ) {
        Column(Modifier.fillMaxSize()) {
            if (data != null && data.services.isNotEmpty()) {
                GmSearchField(search, "Service, category or SAC", Modifier.padding(start = GmSpacing.page, end = GmSpacing.page, top = GmSpacing.page))
            }
            PullToRefreshBox(isRefreshing = remote.refreshing, onRefresh = viewModel::refresh, modifier = Modifier.weight(1f)) {
                val query = search.text.toString()
                val groups = remember(data, query) { servicesByCategory(searchServices(data?.services.orEmpty(), query)) }
                when {
                    !allowed -> GmEmptyState(
                        remote.error ?: "Services aren't turned on for this garage. Ask CarVolf to turn them on.",
                        title = "Services aren't available", icon = GmIcons.Lock,
                    )
                    data == null && remote.error != null && !remote.loading -> GmErrorState(remote.error.orEmpty(), onRetry = viewModel::refresh)
                    data == null -> GmListSkeleton()
                    data.services.isEmpty() && remote.error == null -> GmEmptyState(
                        if (canEdit) "Add the services your garage offers with the + button. They can then be picked on job cards, estimates and invoices."
                        else "A Garage Admin adds the services your garage offers.",
                        title = "No services yet", icon = GmIcons.Wrench,
                    )
                    groups.isEmpty() && remote.error == null -> GmEmptyState("Try another name, category or SAC.", title = "No services match", icon = GmIcons.Wrench)
                    else -> LazyColumn(
                        Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = GmSpacing.page, top = GmSpacing.page, end = GmSpacing.page,
                            bottom = (if (canEdit) GmFabClearance else GmSpacing.page) + LocalGmBottomBarClearance.current,
                        ),
                        verticalArrangement = Arrangement.spacedBy(GmSpacing.section),
                    ) {
                        remote.error?.let { item { GmAlert(it, tone = Tone.Error) } }
                        items(groups, key = { (category, _) -> category ?: "" }) { (category, services) ->
                            CategoryCard(
                                category, services, canEdit, busy,
                                onEdit = { editing = it.id },
                                onSwitch = { viewModel.setActive(it, !it.isActive) },
                                onDelete = { removing = it.id },
                                onRename = { category?.let(viewModel::openRename) },
                                onDeleteCategory = { removingCategory = category },
                            )
                        }
                    }
                }
            }
        }
    }

    if (data == null || !canEdit) return
    val service = data.services.firstOrNull { it.id == editing }
    if (editing == "" || service != null) EditServiceSheet(
        service, serviceCategories(data.services),
        onDismiss = { editing = null },
        onSaved = { editing = null; viewModel.saved(it) },
    )
    data.services.firstOrNull { it.id == removing }?.let { s ->
        GmConfirmDialog(
            title = "Delete ${s.name}?",
            description = "It leaves this list and can't be picked any more. Job cards, estimates and invoices that use it stay as they are.",
            confirmLabel = "Delete Service", destructive = true,
            onConfirm = { removing = null; viewModel.delete(s) }, onDismiss = { removing = null },
        )
    }
    removingCategory?.let { c ->
        GmConfirmDialog(
            title = "Delete $c?", description = "Its services stay, under $NO_CATEGORY.",
            confirmLabel = "Delete Category", destructive = true,
            onConfirm = { removingCategory = null; viewModel.deleteCategory(c) }, onDismiss = { removingCategory = null },
        )
    }
    rename?.let { r ->
        GmDialog("Rename ${r.from}", onDismiss = viewModel::closeRename, buttons = {
            GmButton("Cancel", onClick = viewModel::closeRename, variant = ButtonVariant.Outline, enabled = !r.saving)
            GmButton("Save Category", onClick = viewModel::saveRename, loading = r.saving)
        }) {
            BoundTextField(r.to, viewModel::typeRename, label = "Name", id = r.from, required = true, enabled = !r.saving, error = r.error)
        }
    }
}

@Composable
private fun CategoryCard(
    category: String?,
    services: List<GarageService>,
    canEdit: Boolean,
    busy: Boolean,
    onEdit: (GarageService) -> Unit,
    onSwitch: (GarageService) -> Unit,
    onDelete: (GarageService) -> Unit,
    onRename: () -> Unit,
    onDeleteCategory: () -> Unit,
) {
    GmCard(
        title = category ?: NO_CATEGORY,
        description = plural(services.size, "service"),
        contentPadding = false,
        headerAction = if (canEdit && category != null) ({
            GmOverflowMenu("Actions for category $category") { close ->
                GmMenuItem("Rename Category", onClick = { close(); onRename() }, leadingIcon = GmIcons.Pencil, enabled = !busy)
                GmMenuItem("Delete Category", onClick = { close(); onDeleteCategory() }, leadingIcon = GmIcons.Trash, destructive = true, enabled = !busy)
            }
        }) else null,
    ) {
        services.forEachIndexed { i, s ->
            if (i > 0) GmDivider()
            GmListRow(
                s.name,
                description = "${formatRupees(s.price)} · ${formatDuration(s.minutes)} · GST ${s.taxRate / 100}%",
                meta = listOfNotNull(s.sacCode?.let { "SAC $it" }, s.parts.size.takeIf { it > 0 }?.let { plural(it, "part") }).joinToString(" · ").ifEmpty { null },
                trailing = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(GmSpacing.xs)) {
                        StatusBadge(Statuses.switchState, if (s.isActive) "on" else "off")
                        if (canEdit) GmOverflowMenu("Actions for ${s.name}") { close ->
                            GmMenuItem("Edit Service", onClick = { close(); onEdit(s) }, leadingIcon = GmIcons.Pencil)
                            GmMenuItem(if (s.isActive) "Turn Off" else "Turn On", onClick = { close(); onSwitch(s) }, leadingIcon = if (s.isActive) GmIcons.EyeOff else GmIcons.Eye, enabled = !busy)
                            GmMenuItem("Delete Service", onClick = { close(); onDelete(s) }, leadingIcon = GmIcons.Trash, destructive = true, enabled = !busy)
                        }
                    }
                },
                onClick = if (canEdit) ({ onEdit(s) }) else null,
            )
        }
    }
}
