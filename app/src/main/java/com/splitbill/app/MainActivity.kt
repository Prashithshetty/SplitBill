package com.splitbill.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()) { App() }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun App() {
    val people = remember { mutableStateListOf<String>() }
    val items = remember { mutableStateListOf<Item>() }
    val picked = remember { mutableStateListOf<String>() } // people ticked for the next item
    var pName by remember { mutableStateOf("") }
    var iName by remember { mutableStateOf("") }
    var iPrice by remember { mutableStateOf("") }
    var extra by remember { mutableStateOf("") }
    val money = KeyboardOptions(keyboardType = KeyboardType.Decimal)
    val extraCents = parseCents(extra) ?: 0L
    val totals = split(people, items, extraCents)
    val priceCents = parseCents(iPrice)
    val newPerson = pName.trim()

    Scaffold { pad ->
        LazyColumn(
            Modifier.padding(pad).imePadding(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item { Text("1. People", style = MaterialTheme.typography.titleMedium) }
            item {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(pName, { pName = it }, Modifier.weight(1f), label = { Text("Name") }, singleLine = true)
                    Button(
                        onClick = { people.add(newPerson); picked.add(newPerson); pName = "" },
                        enabled = newPerson.isNotEmpty() && newPerson !in people,
                    ) { Text("Add") }
                }
            }
            item {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    people.toList().forEach { p ->
                        InputChip(false, {
                            people.remove(p); picked.remove(p)
                            items.indices.forEach { items[it] = items[it].copy(sharers = items[it].sharers - p) }
                        }, label = { Text("$p  ✕") })
                    }
                }
            }

            item { Text("2. Items", style = MaterialTheme.typography.titleMedium) }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(iName, { iName = it }, Modifier.weight(1f), label = { Text("Item") }, singleLine = true)
                    OutlinedTextField(
                        iPrice, { iPrice = it }, Modifier.weight(0.6f), label = { Text("Price") },
                        singleLine = true, keyboardOptions = money, isError = iPrice.isNotEmpty() && priceCents == null,
                    )
                }
            }
            item {
                Text("Who shared it?", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    people.toList().forEach { p ->
                        FilterChip(p in picked, { if (p in picked) picked.remove(p) else picked.add(p) }, label = { Text(p) })
                    }
                }
            }
            item {
                Button(
                    onClick = {
                        items.add(Item(iName.trim().ifEmpty { "Item ${items.size + 1}" }, priceCents!!, picked.toSet()))
                        iName = ""; iPrice = ""
                    },
                    enabled = priceCents != null && priceCents > 0 && picked.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Add item") }
            }
            itemsIndexed(items) { i, it ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "${it.name}  ${fmt(it.cents)}\n" + (if (it.sharers.isEmpty()) "nobody shares this (ignored)" else it.sharers.joinToString()),
                        Modifier.weight(1f),
                        color = if (it.sharers.isEmpty()) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                    )
                    TextButton({ items.removeAt(i) }) { Text("✕") }
                }
            }

            item {
                OutlinedTextField(
                    extra, { extra = it }, Modifier.fillMaxWidth(), label = { Text("3. Tax / tip (optional)") },
                    singleLine = true, keyboardOptions = money, isError = extra.isNotEmpty() && parseCents(extra) == null,
                )
            }

            item {
                Card(Modifier.fillMaxWidth()) {
                    androidx.compose.foundation.layout.Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Totals", style = MaterialTheme.typography.titleMedium)
                        people.forEachIndexed { i, p ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(p); Text(fmt(totals[i]))
                            }
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Bill total", fontWeight = FontWeight.Bold)
                            Text(fmt(totals.sum()), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
