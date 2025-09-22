package com.memestream.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.memestream.app.ui.MemeViewModel
import com.memestream.app.ui.ViewModelFactory
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                val vm: MemeViewModel = viewModel(factory = ViewModelFactory())
                val uiState by vm.uiState.collectAsState()
                val scope = rememberCoroutineScope()

                Scaffold(
                    topBar = {
                        TopAppBar(title = { Text("MemeStream – Offline Mode") })
                    },
                    floatingActionButton = {
                        ExtendedFloatingActionButton(
                            onClick = { scope.launch { vm.refresh() } },
                            text = { Text("Refresh") }
                        )
                    }
                ) { padding ->
                    Column(Modifier.padding(padding)) {
                        if (uiState.isSyncing) {
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        }
                        LazyColumn(Modifier.fillMaxSize()) {
                            items(uiState.memes) { meme ->
                                Card(Modifier
                                    .padding(12.dp)) {
                                    Column(Modifier.padding(12.dp)) {
                                        Text(meme.caption, style = MaterialTheme.typography.titleMedium)
                                        Spacer(Modifier.height(8.dp))
                                        AsyncImage(
                                            model = meme.imageUrl,
                                            contentDescription = meme.caption,
                                            modifier = Modifier.fillMaxWidth().height(200.dp)
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        Text(if (meme.isSynced) "Synced" else "Pending Sync", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}