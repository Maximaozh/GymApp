package com.maximaozh.gymapp.ui.nav

import android.widget.Toast
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.maximaozh.gymapp.AppDependencies
import com.maximaozh.gymapp.core.AuthEvent
import com.maximaozh.gymapp.core.Roles
import com.maximaozh.gymapp.core.Session
import com.maximaozh.gymapp.ui.components.StubScreen
import com.maximaozh.gymapp.ui.screens.clients.ClientDetailsScreen
import com.maximaozh.gymapp.ui.screens.clients.ClientDetailsViewModel
import com.maximaozh.gymapp.ui.screens.clients.ClientsScreen
import com.maximaozh.gymapp.ui.screens.clients.ClientsViewModel
import com.maximaozh.gymapp.ui.screens.clients.CreateClientScreen
import com.maximaozh.gymapp.ui.screens.clients.CreateClientViewModel
import com.maximaozh.gymapp.ui.screens.home.HomeScreen
import com.maximaozh.gymapp.ui.screens.home.HomeViewModel
import com.maximaozh.gymapp.ui.screens.history.HistoryScreen
import com.maximaozh.gymapp.ui.screens.history.HistoryViewModel
import com.maximaozh.gymapp.ui.screens.notes.NotesScreen
import com.maximaozh.gymapp.ui.screens.notes.NotesViewModel
import com.maximaozh.gymapp.ui.screens.login.ForgotPasswordScreen
import com.maximaozh.gymapp.ui.screens.login.ForgotPasswordViewModel
import com.maximaozh.gymapp.ui.screens.login.LoginScreen
import com.maximaozh.gymapp.ui.screens.login.LoginViewModel
import com.maximaozh.gymapp.ui.screens.memberships.CreateMembershipScreen
import com.maximaozh.gymapp.ui.screens.memberships.CreateMembershipViewModel
import com.maximaozh.gymapp.ui.screens.memberships.MembershipsScreen
import com.maximaozh.gymapp.ui.screens.memberships.MembershipsViewModel
import com.maximaozh.gymapp.ui.screens.profile.ProfileScreen
import com.maximaozh.gymapp.ui.screens.profile.ProfileViewModel
import com.maximaozh.gymapp.ui.screens.visits.MyVisitsScreen
import com.maximaozh.gymapp.ui.screens.visits.MyVisitsViewModel
import com.maximaozh.gymapp.ui.screens.visits.VisitsJournalScreen
import com.maximaozh.gymapp.ui.screens.visits.VisitsJournalViewModel
import com.maximaozh.gymapp.ui.screens.requests.ResetRequestsScreen
import com.maximaozh.gymapp.ui.screens.requests.ResetRequestsViewModel
import kotlinx.coroutines.launch

@Composable
fun AppNav(deps: AppDependencies) {
    val session by deps.authRepository.session.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(deps.authRepository) {
        deps.authRepository.events.collect { event ->
            val text = when (event) {
                AuthEvent.LoggedOut -> "Вы вышли из аккаунта"
                AuthEvent.SessionExpired -> "Сессия истекла — войдите снова"
            }
            Toast.makeText(context, text, Toast.LENGTH_SHORT).show()
        }
    }

    val current = session
    if (current == null) {
        AuthNav(deps)
    } else {
        MainNav(deps, current)
    }
}

@Composable
private fun AuthNav(deps: AppDependencies) {
    val backStack = rememberNavBackStack(LoginKey)

    NavDisplay(
        backStack = backStack,
        onBack = { if (backStack.size > 1) backStack.removeLastOrNull() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator<NavKey>(),
            rememberViewModelStoreNavEntryDecorator<NavKey>(),
        ),
        entryProvider = entryProvider<NavKey> {
            entry<LoginKey> {
                val viewModel: LoginViewModel = viewModel {
                    LoginViewModel(deps.authRepository, deps.serverConfig)
                }
                val state by viewModel.state.collectAsStateWithLifecycle()
                LoginScreen(
                    state = state,
                    onServerUrlChange = viewModel::onServerUrlChange,
                    onLoginChange = viewModel::onLoginChange,
                    onPasswordChange = viewModel::onPasswordChange,
                    onSubmit = viewModel::submit,
                    onForgotPassword = { backStack.add(ForgotPasswordKey) },
                )
            }

            entry<ForgotPasswordKey> {
                val viewModel: ForgotPasswordViewModel = viewModel {
                    ForgotPasswordViewModel(deps.passwordRepository)
                }
                val state by viewModel.state.collectAsStateWithLifecycle()
                ForgotPasswordScreen(
                    state = state,
                    onLoginChange = viewModel::onLoginChange,
                    onSubmit = viewModel::submit,
                    onBack = { backStack.removeLastOrNull() },
                )
            }
        },
    )
}

@Composable
private fun MainNav(deps: AppDependencies, session: Session) {
    val tabs = remember(session.role) { tabsForRole(session.role) }
    val backStack = rememberNavBackStack(tabs.first().key)
    val scope = rememberCoroutineScope()

    Scaffold(
        bottomBar = {
            NavigationBar {
                val rootKey = backStack.firstOrNull()
                tabs.forEach { tab ->
                    NavigationBarItem(
                        selected = rootKey == tab.key,
                        onClick = {
                            if (backStack.firstOrNull() != tab.key) {
                                backStack.clear()
                                backStack.add(tab.key)
                            }
                        },
                        icon = {
                            Icon(imageVector = tab.icon, contentDescription = tab.label)
                        },
                        label = { Text(tab.label) },
                    )
                }
            }
        },
    ) { innerPadding ->
        NavDisplay(
            backStack = backStack,
            modifier = Modifier.padding(innerPadding),
            onBack = { if (backStack.size > 1) backStack.removeLastOrNull() },
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator<NavKey>(),
                rememberViewModelStoreNavEntryDecorator<NavKey>(),
            ),
            entryProvider = entryProvider<NavKey> {
                entry<HomeKey> {
                    val viewModel: HomeViewModel = viewModel {
                        HomeViewModel(
                            userId = session.userId,
                            userRepository = deps.userRepository,
                            membershipRepository = deps.membershipRepository,
                            authRepository = deps.authRepository,
                        )
                    }
                    val state by viewModel.state.collectAsStateWithLifecycle()
                    HomeScreen(state = state, onRefresh = viewModel::refresh)
                }

                entry<MyVisitsKey> {
                    val viewModel: MyVisitsViewModel = viewModel {
                        MyVisitsViewModel(
                            userId = session.userId,
                            visitRepository = deps.visitRepository,
                            authRepository = deps.authRepository,
                        )
                    }
                    val state by viewModel.state.collectAsStateWithLifecycle()
                    MyVisitsScreen(
                        state = state,
                        onLoadMore = viewModel::loadMore,
                        onRefresh = viewModel::refresh,
                    )
                }

                entry<ClientsKey> {
                    val viewModel: ClientsViewModel = viewModel {
                        ClientsViewModel(deps.userRepository, deps.authRepository)
                    }
                    val state by viewModel.state.collectAsStateWithLifecycle()
                    ClientsScreen(
                        state = state,
                        onSearchChange = viewModel::onSearchChange,
                        onFilterChange = viewModel::onFilterChange,
                        onLoadMore = viewModel::loadMore,
                        onRefresh = viewModel::refresh,
                        onClientClick = { userId -> backStack.add(ClientDetailsKey(userId)) },
                        onCreateClient = { backStack.add(CreateClientKey) },
                    )
                }

                entry<ClientDetailsKey> { key ->
                    val viewModel: ClientDetailsViewModel = viewModel {
                        ClientDetailsViewModel(
                            userId = key.userId,
                            userRepository = deps.userRepository,
                            membershipRepository = deps.membershipRepository,
                            dictionaryRepository = deps.dictionaryRepository,
                            visitRepository = deps.visitRepository,
                            actorUserId = session.userId,
                            localDataRepository = deps.localDataRepository,
                            authRepository = deps.authRepository,
                        )
                    }
                    val state by viewModel.state.collectAsStateWithLifecycle()
                    ClientDetailsScreen(
                        state = state,
                        events = viewModel.events,
                        isAdmin = session.isAdmin,
                        onBack = { backStack.removeLastOrNull() },
                        onRefresh = viewModel::refresh,
                        onCheckIn = viewModel::checkIn,
                        onCreateMembership = { backStack.add(CreateMembershipKey(key.userId)) },
                        onChangeRole = viewModel::changeRole,
                        onToggleStatus = viewModel::changeStatus,
                        onConfirmContacts = viewModel::confirmContacts,
                        onAddNote = viewModel::addNote,
                        onDeleteNote = viewModel::deleteNote,
                    )
                }


                entry<CreateClientKey> {
                    val viewModel: CreateClientViewModel = viewModel {
                        CreateClientViewModel(deps.userRepository, deps.authRepository)
                    }
                    val state by viewModel.state.collectAsStateWithLifecycle()
                    CreateClientScreen(
                        state = state,
                        onBack = { backStack.removeLastOrNull() },
                        onFieldChange = viewModel::onFieldChange,
                        onSubmit = viewModel::submit,
                        onCreated = { backStack.removeLastOrNull() },
                    )
                }

                entry<MembershipsKey> {
                    val viewModel: MembershipsViewModel = viewModel {
                        MembershipsViewModel(deps.membershipRepository, deps.authRepository)
                    }
                    val state by viewModel.state.collectAsStateWithLifecycle()
                    MembershipsScreen(
                        state = state,
                        events = viewModel.events,
                        onSearchChange = viewModel::onSearchChange,
                        onFilterChange = viewModel::onFilterChange,
                        onLoadMore = viewModel::loadMore,
                        onRefresh = viewModel::refresh,
                        onExtend = viewModel::extend,
                    )
                }

                entry<CreateMembershipKey> { key ->
                    val viewModel: CreateMembershipViewModel = viewModel {
                        CreateMembershipViewModel(
                            userId = key.userId,
                            membershipRepository = deps.membershipRepository,
                            dictionaryRepository = deps.dictionaryRepository,
                            authRepository = deps.authRepository,
                        )
                    }
                    val state by viewModel.state.collectAsStateWithLifecycle()
                    CreateMembershipScreen(
                        state = state,
                        onBack = { backStack.removeLastOrNull() },
                        onTypeSelected = viewModel::onTypeSelected,
                        onDateSelected = viewModel::onDateSelected,
                        onLimitChange = viewModel::onLimitChange,
                        onSubmit = viewModel::submit,
                        onCreated = { backStack.removeLastOrNull() },
                    )
                }

                entry<VisitsKey> {
                    val viewModel: VisitsJournalViewModel = viewModel {
                        VisitsJournalViewModel(
                            visitRepository = deps.visitRepository,
                            dictionaryRepository = deps.dictionaryRepository,
                            authRepository = deps.authRepository,
                        )
                    }
                    val state by viewModel.state.collectAsStateWithLifecycle()
                    VisitsJournalScreen(
                        state = state,
                        onSearchChange = viewModel::onSearchChange,
                        onCoachSelected = viewModel::onCoachSelected,
                        onLoadMore = viewModel::loadMore,
                        onRefresh = viewModel::refresh,
                    )
                }


                entry<ResetRequestsKey> {
                    val viewModel: ResetRequestsViewModel = viewModel {
                        ResetRequestsViewModel(
                            passwordRepository = deps.passwordRepository,
                            authRepository = deps.authRepository,
                        )
                    }
                    val state by viewModel.state.collectAsStateWithLifecycle()
                    ResetRequestsScreen(
                        state = state,
                        events = viewModel.events,
                        onFilterChange = viewModel::onFilterChange,
                        onLoadMore = viewModel::loadMore,
                        onRefresh = viewModel::refresh,
                        onSetPassword = viewModel::setPassword,
                    )
                }


                entry<ProfileKey> {
                    val viewModel: ProfileViewModel = viewModel {
                        ProfileViewModel(
                            userId = session.userId,
                            userRepository = deps.userRepository,
                            localDataRepository = deps.localDataRepository,
                            authRepository = deps.authRepository,
                        )
                    }
                    val state by viewModel.state.collectAsStateWithLifecycle()
                    ProfileScreen(
                        state = state,
                        events = viewModel.events,
                        serverUrl = deps.serverConfig.serverUrl,
                        onRefresh = viewModel::refresh,
                        onUpdateFullName = viewModel::updateFullName,
                        onUpdateContacts = viewModel::updateContacts,
                        onOpenNotes = { backStack.add(NotesKey) },
                        onOpenHistory = { backStack.add(HistoryKey) },
                        onClearLocalData = viewModel::clearLocalData,
                        onLogout = { scope.launch { deps.authRepository.logout() } },
                    )
                }

                entry<NotesKey> {
                    val viewModel: NotesViewModel = viewModel {
                        NotesViewModel(session.userId, deps.localDataRepository)
                    }
                    val state by viewModel.state.collectAsStateWithLifecycle()
                    NotesScreen(
                        state = state,
                        onBack = { backStack.removeLastOrNull() },
                        onSearchChange = viewModel::onSearchChange,
                        onAdd = viewModel::addNote,
                        onUpdate = viewModel::updateNote,
                        onTogglePin = viewModel::togglePinned,
                        onDelete = viewModel::deleteNote,
                    )
                }

                entry<HistoryKey> {
                    val viewModel: HistoryViewModel = viewModel {
                        HistoryViewModel(session.userId, deps.localDataRepository)
                    }
                    val state by viewModel.state.collectAsStateWithLifecycle()
                    HistoryScreen(
                        state = state,
                        onBack = { backStack.removeLastOrNull() },
                    )
                }
            },
        )
    }
}

private data class TabItem(
    val key: NavKey,
    val label: String,
    val icon: ImageVector,
)

private fun tabsForRole(role: String): List<TabItem> = when (role) {
    Roles.ADMIN -> listOf(
        TabItem(ClientsKey, "Клиенты", Icons.Filled.Person),
        TabItem(MembershipsKey, "Абонементы", Icons.Filled.Star),
        TabItem(VisitsKey, "Посещения", Icons.Filled.DateRange),
        TabItem(ResetRequestsKey, "Заявки", Icons.Filled.Lock),
        TabItem(ProfileKey, "Профиль", Icons.Filled.AccountCircle),
    )

    Roles.STAFF -> listOf(
        TabItem(ClientsKey, "Клиенты", Icons.Filled.Person),
        TabItem(MembershipsKey, "Абонементы", Icons.Filled.Star),
        TabItem(VisitsKey, "Посещения", Icons.Filled.DateRange),
        TabItem(ProfileKey, "Профиль", Icons.Filled.AccountCircle),
    )

    else -> listOf(
        TabItem(HomeKey, "Главная", Icons.Filled.Home),
        TabItem(MyVisitsKey, "Посещения", Icons.Filled.DateRange),
        TabItem(ProfileKey, "Профиль", Icons.Filled.AccountCircle),
    )
}
