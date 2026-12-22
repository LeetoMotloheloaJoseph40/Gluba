package org.gluba.app.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.gluba.app.R
import org.gluba.app.domain.search.*

@Composable
fun HomeScreen() {
    var text by rememberSaveable { mutableStateOf("") }
    var type by rememberSaveable { mutableStateOf(SearchType.SONG) }
    var recents by rememberSaveable { mutableStateOf(listOf<String>()) }
    var submitted by rememberSaveable { mutableStateOf<String?>(null) }
    val focus = LocalFocusManager.current
    val query = SearchQuery.from(text, type)

    fun search() {
        val q = query ?: return
        recents = addRecent(recents, q.text)
        submitted = "Online search isn’t connected yet. Saved “${q.text}” to recent searches."
        focus.clearFocus()
    }

    Column(Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = 20.dp)) {
        Row(Modifier.padding(vertical = 24.dp), verticalAlignment = Alignment.CenterVertically) {
            Image(painterResource(R.drawable.gluba_logo), contentDescription = null, Modifier.size(48.dp))
            Spacer(Modifier.width(12.dp))
            Text("GLUBA", fontSize = 28.sp, fontWeight = FontWeight.Black, letterSpacing = 3.sp)
        }
        OutlinedTextField(
            value = text,
            onValueChange = { text = it; submitted = null },
            label = { Text("Search by ${type.label.lowercase()}") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { search() }),
            modifier = Modifier.fillMaxWidth(),
        )
        Row(Modifier.padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SearchType.entries.forEach {
                FilterChip(selected = it == type, onClick = { type = it; submitted = null }, label = { Text(it.label) })
            }
        }
        Button(onClick = ::search, enabled = query != null, modifier = Modifier.fillMaxWidth()) {
            Text("Search")
        }
        submitted?.let { Text(it, Modifier.padding(top = 12.dp)) }
        Text("Recent searches", Modifier.padding(top = 24.dp, bottom = 4.dp), fontWeight = FontWeight.Bold)
        if (recents.isEmpty()) Text("Your searches will appear here.")
        LazyColumn {
            items(recents) { item ->
                Text(item, Modifier.fillMaxWidth().clickable { text = item; submitted = null }.padding(vertical = 14.dp))
            }
        }
    }
}
