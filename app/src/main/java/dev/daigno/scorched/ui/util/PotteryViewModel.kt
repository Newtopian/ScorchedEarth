package dev.daigno.scorched.ui.util

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import dev.daigno.scorched.PotteryLogbookApp

/** No DI framework for the MVP - repositories come straight off the Application. */
@Composable
inline fun <reified VM : ViewModel> potteryViewModel(crossinline create: (PotteryLogbookApp) -> VM): VM {
    val app = LocalContext.current.applicationContext as PotteryLogbookApp
    return viewModel(factory = viewModelFactory {
        initializer { create(app) }
    })
}
