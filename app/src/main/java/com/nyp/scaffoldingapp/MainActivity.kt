package com.nyp.scaffoldingapp
import android.app.Activity
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.ExperimentalMaterial3Api
import kotlinx.coroutines.launch

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.annotation.DrawableRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nyp.scaffoldingapp.ui.fruit.FruitDetail
import com.nyp.scaffoldingapp.ui.fruit.FruitOfTheDay
import com.nyp.scaffoldingapp.ui.fruit.FruitRankings
import com.nyp.scaffoldingapp.ui.login.LoginScreen
import com.nyp.scaffoldingapp.ui.pages.*
import com.nyp.scaffoldingapp.ui.theme.ScaffoldingTheme
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nyp.scaffoldingapp.ui.fruit.FruitViewModel
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import com.nyp.scaffoldingapp.ui.forum.ForumScreen
import com.nyp.scaffoldingapp.ui.forum.ForumViewModel

/**
 * The four bottom tabs. An enum keeps the list in one place — add a tab here
 * and the navigation bar updates itself.
 */
enum class Tab(
    val label: String,
    @DrawableRes val icon: Int? = null,
    val vector: ImageVector? = null
) {
    PAGE1("Fruit Of The Day", R.drawable.ic_star),
    PAGE2("Fruit Rankings", R.drawable.ic_list),
    PAGE3("Fruit Forums", R.drawable.ic_home),
    PAGE4("Pre-register", R.drawable.ic_email),
    PAGE5("Settings", vector = Icons.Default.Settings),
}
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ScaffoldingTheme {
                AppScaffold()
            }
        }
    }
}

@Preview(showBackground = true)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppScaffold() {
    var selectedTab by rememberSaveable { mutableStateOf(Tab.PAGE1) }
    val fruitViewModel: FruitViewModel = viewModel()
    val forumViewModel: ForumViewModel = viewModel()
    var selectedFruitId by rememberSaveable { mutableStateOf<Int?>(null) }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val context = LocalContext.current
    BackHandler {
        when (selectedTab) {
            Tab.PAGE1 -> {(context as? Activity)?.finish()}
            Tab.PAGE2 -> selectedTab = Tab.PAGE1
            Tab.PAGE3 -> selectedTab = Tab.PAGE1
            Tab.PAGE4 -> selectedTab = Tab.PAGE1
            Tab.PAGE5 -> selectedTab = Tab.PAGE1
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(modifier = Modifier.width(260.dp)) {
                Text(
                    "Menu",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(24.dp)
                )
                Tab.entries.forEach { tab ->
                    NavigationDrawerItem(
                        selected = selectedTab == tab,
                        onClick = {
                            selectedTab = tab
                            selectedFruitId = null
                            scope.launch { drawerState.close() }
                        },
                        icon = { TabIcon(tab) },
                        label = { Text(tab.label) },
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    expandedHeight = 52.dp,
                    title = { Text(selectedTab.label, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Open menu")
                        }
                    },
                    //Refresh Button
                    actions = {
                        IconButton(
                            onClick = {
                                when (selectedTab)
                                {
                                    Tab.PAGE1, Tab.PAGE2 -> fruitViewModel.load()
                                    Tab.PAGE3 -> forumViewModel.load()
                                    else -> { }
                                }
                            }
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                        }
                    }
                )
            }
        ) { padding ->
            Box(Modifier.padding(padding).fillMaxSize()) {
                when (selectedTab) {
                    Tab.PAGE1 -> FruitOfTheDay(viewModel = fruitViewModel)
                    Tab.PAGE2 -> {
                        val id = selectedFruitId
                        if (id == null) {
                            FruitRankings(onFruitClick = { selectedFruitId = it }, viewModel = fruitViewModel)
                        } else {
                            FruitDetail(fruitId = id, onBack = { selectedFruitId = null }, viewModel = fruitViewModel)
                        }
                    }
                    Tab.PAGE3 -> ForumScreen(viewModel = forumViewModel)
                    Tab.PAGE4 -> LoginScreen()
                    Tab.PAGE5 -> Page5()
                }
            }
        }
    }
}

@Composable
private fun TabIcon(tab: Tab) {
    if (tab.vector != null) {
        Icon(imageVector = tab.vector, contentDescription = tab.label, modifier = Modifier.size(24.dp))
    } else {
        Icon(painter = painterResource(tab.icon!!), contentDescription = tab.label, modifier = Modifier.size(24.dp))
    }
}
