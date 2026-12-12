package com.vrgames.minicase.content

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.Text
import com.vrgames.minicase.FILE_ID
import com.vrgames.minicase.core.Cases
import com.vrgames.minicase.game.Game

/** 卷宗: the cases (pick one), the case at hand with its people, a hint, and the table settings. */
@Composable
fun FileWindow() {
    com.vrgames.minicase.platform.AppExit.CloseWithStage(FILE_ID)
    @Suppress("UNUSED_VARIABLE") val v = Game.version
    val book = Game.book
    val inv = Game.inv
    Column(
        Modifier.fillMaxSize().background(WindowBg).padding(28.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        WindowHeader(FILE_ID, "Case files", Brass, 34.sp)
        for (c in Cases.all) {
            val open = book.open(c)
            val state = when {
                book.solved(c.id) -> "Solved"
                !open -> "Solve previous case"
                c.id == inv.case.id -> "Investigating"
                else -> "Unopened"
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Button(onClick = { Game.select(c.id) }, enabled = open && c.id != inv.case.id) {
                    Text("Case ${c.number} · ${c.title}", fontSize = 22.sp)
                }
                Text(state, fontSize = 19.sp, color = if (book.solved(c.id)) Jade else Dim)
            }
        }
        Text("Case ${inv.case.number} · ${inv.case.title}", fontSize = 27.sp, color = Brass)
        Text("${inv.case.place}　${inv.case.time}", fontSize = 19.sp, color = Dim)
        Text(inv.case.brief, fontSize = 20.sp, color = LabelInk)
        Text("People present", fontSize = 23.sp, color = Jade)
        for (p in inv.case.people) {
            Text("${p.name}（${p.role}${if (p.suspect) "" else " · Client"}）：${p.intro}", fontSize = 19.sp, color = LabelInk)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = { Game.askHint() }) { Text("Get a hint", fontSize = 22.sp) }
            Button(onClick = { Game.restartCase() }) { Text("Restart case", fontSize = 22.sp) }
        }
        Game.hint?.let { Text("Hint · " + hintText(it), fontSize = 21.sp, color = Jade) }
        Text("Table", fontSize = 23.sp, color = Dim)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Button(onClick = { Game.raiseTable(-0.05f) }) { Text("Lower", fontSize = 21.sp) }
            Button(onClick = { Game.raiseTable(0.05f) }) { Text("Raise", fontSize = 21.sp) }
            Text("Scene ${(Game.tableHeight * 100).toInt()} cm above floor", fontSize = 19.sp, color = Dim)
        }
        Button(onClick = { Game.toggleMusic() }) { Text(if (Game.musicOn) "Music on" else "Music off", fontSize = 21.sp) }
        Text(DISCLAIMER, fontSize = 16.sp, color = Dim)
    }
}
