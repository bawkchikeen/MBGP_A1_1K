package com.nyp.scaffoldingapp.ui.pages

//import android.R
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
//import androidx.compose.material3.not
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel

/**
 * Week 4 practice — the Weekly Planner from Week 3, made to work.
 *
 *  ┌────────────────────────────────────────────┐
 *  │   ┌────────┬────────┐                      │  stats: counted from the list
 *  │   │   1    │   2    │                      │
 *  │   │  done  │ active │                      │
 *  │   └────────┴────────┘                      │
 *  │                                            │
 *  │  Today                                     │
 *  │  ────────────────────────────────────────  │
 *  │  ○  Submit A1 draft            4 Dec        │  tap a row: ○ becomes ●
 *  │  ●  Read the rubric            2 Dec        │
 *  │  ○  Set up the emulator        1 Dec        │
 *  │                                            │
 *  │  [             Add task             ]      │
 *  └────────────────────────────────────────────┘
 *
 *
 * Do the TODOs in order. Run it on the emulator after each one.
 */

/** One task. A data class, so copy() can make a changed version of it. */
data class Task(val id: Int, val title: String, val due: String, val done: Boolean = false)

private val sampleTasks = listOf(
    Task(1, "Submit A1 draft", "4 Dec"),
    Task(2, "Read the rubric", "2 Dec", done = true),
    Task(3, "Set up the emulator", "1 Dec")
)

class PlannerViewModel : ViewModel() {
    val tasks = sampleTasks.toMutableStateList()
    fun toggle(task: Task){
        tasks[tasks.indexOf(task)] = task.copy(done = !task.done)
    }

    fun add(title: String){
        tasks.add(Task(tasks.size+1,title,"5 Dec"))
    }
}


@Composable
fun PlannerScreen( modifier: Modifier = Modifier, vm: PlannerViewModel = viewModel()) {

    Column(modifier
        .fillMaxSize()
        .padding(16.dp)) {

        Row(Modifier.fillMaxWidth()) {
            PlannerStat(vm.tasks.count{it.done}.toString(), "done", Modifier.weight(1f))
            PlannerStat(vm.tasks.count{!it.done}.toString(), "active", Modifier.weight(1f))
        }

        Spacer(Modifier.height(24.dp))

        Text("Today", style = MaterialTheme.typography.titleMedium)
        HorizontalDivider(Modifier.padding(vertical = 8.dp))

        LazyColumn(Modifier.weight(1f)) {
            items(vm.tasks, key = { it.id }) {
                task -> PlannerTaskRow(task, onToggle = {vm.toggle(task)}
                , modifier = Modifier.animateItem()
                )
            }
        }

        Button(onClick = {vm.add("New Task")}, modifier = Modifier.fillMaxWidth()) { Text("Add task") }
    }
}

/** One statistic: a big number over a small label. */
@Composable
private fun PlannerStat(value: String, label: String, modifier: Modifier = Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.headlineSmall)
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun PlannerTaskRow(task: Task, modifier: Modifier = Modifier, onToggle: () -> Unit) {

    val dotColour by animateColorAsState(
        if (task.done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
    )
    Row(
        modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable { onToggle() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            if (task.done) "●" else "○",
            color = dotColour
        )
        Spacer(Modifier.width(12.dp))
        Text(task.title, Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(
            task.due,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PlannerScreenPreview() {
    MaterialTheme { PlannerScreen() }
}
