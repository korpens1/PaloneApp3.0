package com.palone.paloneapp.timetable.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.palone.paloneapp.R
import com.palone.paloneapp.substitutions.data.models.SubstitutionDataEntry
import com.palone.paloneapp.timetable.data.models.BellPeriod
import com.palone.paloneapp.timetable.data.models.TimetableDataEntry
import com.palone.paloneapp.timetable.domain.LessonChange
import com.palone.paloneapp.timetable.domain.LessonChangeParser
import com.palone.paloneapp.timetable.domain.LessonChangeType


@Composable
fun TimetableElement(
    data: List<TimetableDataEntry>,
    modifier: Modifier = Modifier,
    lessonNumber: Int,
    showSchoolClass: Boolean = false,
    currentLesson: Float,
    todayDayInWeek: Int,
    substitutions: List<SubstitutionDataEntry> = emptyList(),
    areSubstitutionsForTomorrow: Boolean = false,
    lessonProgress: Float,
    subjectNames: Map<String, String> = emptyMap(),
    lessonEntries: Map<Int, List<TimetableDataEntry>> = emptyMap()
) {
    if (data.isEmpty()) return

    val colors = MaterialTheme.colors
    val isNow =
        data[0].dayInt == todayDayInWeek - 1 && lessonNumber.toFloat() - currentLesson == 0.0f
    val isRightAfter =
        data[0].dayInt == todayDayInWeek - 1 && lessonNumber.toFloat() - currentLesson == -0.5f
    val isRightBefore =
        data[0].dayInt == todayDayInWeek - 1 && lessonNumber.toFloat() - currentLesson == 0.5f
    val bellsPeriods = listOf(
        BellPeriod(0, "07:05", "07:50"),
        BellPeriod(1, "07:55", "08:40"),
        BellPeriod(2, "08:45", "09:30"),
        BellPeriod(3, "09:35", "10:20"),
        BellPeriod(4, "10:25", "11:10"),
        BellPeriod(5, "11:25", "12:10"),
        BellPeriod(6, "12:15", "13:00"),
        BellPeriod(7, "13:05", "13:50"),
        BellPeriod(8, "13:55", "14:40"),
        BellPeriod(9, "14:45", "15:30"),
        BellPeriod(10, "15:35", "16:20")
    )//todo wrzucić do view model
    val period = bellsPeriods.find { it.id == lessonNumber }

    val changes = remember(substitutions) { substitutions.map { LessonChangeParser.parse(it) } }
    val match = remember(data, changes) { LessonChangeParser.match(data, changes) }
    val tileChange = changes.minByOrNull { it.type.ordinal }
    val accent = tileChange?.type?.color()

    val border: BorderStroke? = when {
        isNow -> BorderStroke(2.dp, colors.surface)
        isRightBefore -> BorderStroke(
            2.dp, Brush.verticalGradient(listOf(colors.surface, colors.primaryVariant))
        )
        isRightAfter -> BorderStroke(
            2.dp, Brush.verticalGradient(listOf(colors.primaryVariant, colors.surface))
        )
        else -> null
    }

    val rows: List<Pair<TimetableDataEntry?, LessonChange?>> =
        data.sortedBy { it.groupName }.map { it to match.byEntry[it] } +
                match.unmatched.map { null to it }
    val ordered = rows.sortedBy { (_, change) ->
        when {
            change?.movedFrom != null -> 0
            change?.type == LessonChangeType.CANCELLED -> 2
            else -> 1
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(),
        shape = RoundedCornerShape(16.dp),
        backgroundColor = colors.primaryVariant,
        border = border
    ) {
        Box {
            Row(
                modifier = Modifier
                    .background(accent?.copy(alpha = 0.07f) ?: Color.Transparent)
                    .drawBehind {
                        if (accent != null)
                            drawRect(color = accent, size = Size(5.dp.toPx(), size.height))
                    }
                    .padding(
                        start = if (accent != null) 17.dp else 12.dp,
                        end = 12.dp,
                        top = 12.dp,
                        bottom = if (isNow) 16.dp else 12.dp
                    ),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LessonNumberBadge(
                    number = lessonNumber,
                    start = period?.starttime ?: "00:00",
                    end = period?.endtime ?: "00:00",
                    isNow = isNow
                )
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    ordered.forEach { (entry, change) ->
                        LessonEntryBlock(
                            entry = entry,
                            change = change,
                            subjectNames = subjectNames,
                            showSchoolClass = showSchoolClass,
                            sourceEntry = change?.movedFrom?.let { from ->
                                LessonChangeParser.findSourceEntry(
                                    lessonEntries[from].orEmpty(), change
                                )
                            }
                        )
                    }
                }
            }

            if (isNow) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .height(4.dp)
                        .background(colors.surface.copy(alpha = 0.25f))
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth((lessonProgress / 100f).coerceIn(0f, 1f))
                        .height(4.dp)
                        .background(colors.surface)
                )
            }
        }
    }
}


@Composable
private fun LessonNumberBadge(number: Int, start: String, end: String, isNow: Boolean) {
    val colors = MaterialTheme.colors
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .width(58.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (isNow) colors.surface else colors.background)
            .padding(vertical = 8.dp)
    ) {
        Text(
            text = number.toString(),
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = if (isNow) colors.onBackground else colors.secondary
        )
        val timeColor = if (isNow) colors.onBackground.copy(alpha = 0.85f) else colors.primary
        Text(text = start, fontSize = 11.sp, color = timeColor)
        Text(text = end, fontSize = 11.sp, color = timeColor)
    }
}


@Composable
private fun LessonEntryBlock(
    entry: TimetableDataEntry?,
    change: LessonChange?,
    subjectNames: Map<String, String>,
    showSchoolClass: Boolean,
    sourceEntry: TimetableDataEntry?
) {
    val colors = MaterialTheme.colors
    val statusColor = change?.type?.color() ?: colors.surface
    val cancelled = change?.type == LessonChangeType.CANCELLED
    val leaving = change?.movedTo != null          // lekcja z tego slotu wyjebana gdzie indziej
    val arriving = change?.movedFrom != null       // nowa lekcja wjebana w ten slot
    val struck = cancelled || leaving
    val strike = if (struck) TextDecoration.LineThrough else TextDecoration.None
    val dim = if (struck) 0.7f else 1f

    val subjectChanged =
        change != null && !struck && change.oldSubject != null && change.newSubject != null
    val teacherChanged =
        change != null && !struck && change.oldTeacher != null && change.newTeacher != null
    val roomChanged = change != null && !struck && change.newRoom != null

    val base = entry ?: sourceEntry
    val group = base?.groupName.orEmpty()
    val room = base?.classroomsName.orEmpty()

    val subjectText = when {
        subjectChanged -> LessonChangeParser.expandSubject(change?.newSubject.orEmpty(), subjectNames)
        entry != null -> entry.subjectName
        change != null -> LessonChangeParser.expandSubject(change.subjectLabel, subjectNames)
        else -> ""
    }

    val movedTo = change?.movedTo
    val movedFrom = change?.movedFrom
    val classNames = if (showSchoolClass && entry != null) entry.schoolClassNames else emptyList()

    val hasTeacherLine = teacherChanged ||
            (arriving && !change?.person.isNullOrBlank()) ||
            (!arriving && !entry?.teacherShortName.isNullOrBlank()) ||
            movedTo != null || movedFrom != null
    val hasInfoLine = group.isNotBlank() || roomChanged || room.isNotBlank() || classNames.isNotEmpty()

    Column(verticalArrangement = Arrangement.spacedBy(7.dp), modifier = Modifier.fillMaxWidth()) {
        if (change != null) ChangeBadge(change.type)

        if (subjectText.isNotBlank())
            FitText(
                text = subjectText,
                color = if (subjectChanged) statusColor else colors.secondary,
                strike = struck,
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(dim)
            )

        if (hasTeacherLine)
            ChipFlow(modifier = Modifier.alpha(dim)) {
                when {
                    teacherChanged -> InfoChip(
                        text = change?.newTeacher.orEmpty(),
                        icon = Icons.Default.Person,
                        highlight = statusColor
                    )
                    arriving && !change?.person.isNullOrBlank() -> InfoChip(
                        text = change?.person.orEmpty(),
                        icon = Icons.Default.Person,
                        highlight = statusColor
                    )
                    !arriving && !entry?.teacherShortName.isNullOrBlank() -> InfoChip(
                        text = entry?.teacherShortName.orEmpty(),
                        icon = Icons.Default.Person,
                        bold = true,
                        strike = struck
                    )
                }
                if (movedTo != null)
                    InfoChip(
                        text = stringResource(R.string.tt_moved_to, movedTo),
                        icon = Icons.Default.ArrowForward,
                        highlight = statusColor
                    )
                else if (movedFrom != null)
                    InfoChip(
                        text = stringResource(R.string.tt_moved_from, movedFrom),
                        icon = Icons.Default.ArrowForward,
                        highlight = statusColor
                    )
            }

        if (hasInfoLine)
            ChipFlow(modifier = Modifier.alpha(dim)) {
                if (group.isNotBlank())
                    InfoChip(text = group, icon = Icons.Default.Group, strike = struck)
                if (roomChanged)
                    ChangeChip(
                        old = change?.oldRoom ?: room.ifBlank { null },
                        new = change?.newRoom.orEmpty(),
                        color = statusColor,
                        icon = Icons.Default.Place
                    )
                else if (room.isNotBlank())
                    InfoChip(text = room, icon = Icons.Default.Place, strike = struck)
                classNames.forEach { InfoChip(text = it, icon = Icons.Default.School) }
            }

        if (change?.note != null)
            Text(text = change.note, fontSize = 14.sp, color = colors.primary)
    }
}

@Composable
internal fun FitText(
    text: String,
    color: Color,
    strike: Boolean,
    modifier: Modifier = Modifier,
    maxSize: TextUnit = 20.sp,
    minSize: TextUnit = 15.sp
) {
    val size = remember(text) { mutableStateOf(maxSize) }
    Text(
        text = text,
        fontSize = size.value,
        fontWeight = FontWeight.Bold,
        color = color,
        textDecoration = if (strike) TextDecoration.LineThrough else TextDecoration.None,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Ellipsis,
        onTextLayout = { result ->
            if (result.hasVisualOverflow && size.value.value > minSize.value)
                size.value = (size.value.value - 1f).coerceAtLeast(minSize.value).sp
        },
        modifier = modifier
    )
}

@Composable
internal fun InfoChip(
    text: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    highlight: Color? = null,
    bold: Boolean = false,
    strike: Boolean = false
) {
    val colors = MaterialTheme.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(highlight?.copy(alpha = 0.16f) ?: colors.background)
            .padding(horizontal = 9.dp, vertical = 4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = highlight ?: colors.surface,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = text,
            fontSize = 14.sp,
            fontWeight = if (bold || highlight != null) FontWeight.Bold else FontWeight.Normal,
            color = highlight ?: colors.primary,
            textDecoration = if (strike) TextDecoration.LineThrough else TextDecoration.None
        )
    }
}

@Composable
internal fun ChangeChip(old: String?, new: String, color: Color, icon: ImageVector) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.16f))
            .padding(horizontal = 9.dp, vertical = 4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(5.dp))
        if (!old.isNullOrBlank()) {
            Text(
                text = old,
                fontSize = 14.sp,
                color = MaterialTheme.colors.primary.copy(alpha = 0.7f),
                textDecoration = TextDecoration.LineThrough
            )
            Icon(
                imageVector = Icons.Default.ArrowForward,
                contentDescription = null,
                tint = color,
                modifier = Modifier
                    .padding(horizontal = 3.dp)
                    .size(14.dp)
            )
        }
        Text(text = new, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = color)
    }
}

@Composable
internal fun ChangeBadge(type: LessonChangeType) {
    val color = type.color()
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.18f))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Icon(
            imageVector = type.icon(),
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(13.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = stringResource(type.labelRes()),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp,
            color = color,
            maxLines = 1
        )
    }
}

@Composable
internal fun ChipFlow(
    modifier: Modifier = Modifier,
    spacing: Dp = 6.dp,
    content: @Composable () -> Unit
) {
    Layout(content = content, modifier = modifier) { measurables, constraints ->
        val gap = spacing.roundToPx()
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val placeables = measurables.map { it.measure(loose) }

        val rows = mutableListOf<MutableList<Placeable>>()
        var current = mutableListOf<Placeable>()
        var currentWidth = 0
        placeables.forEach { p ->
            val needed = if (current.isEmpty()) p.width else currentWidth + gap + p.width
            if (current.isNotEmpty() && needed > constraints.maxWidth) {
                rows.add(current)
                current = mutableListOf()
                currentWidth = 0
            }
            currentWidth = if (current.isEmpty()) p.width else currentWidth + gap + p.width
            current.add(p)
        }
        if (current.isNotEmpty()) rows.add(current)

        val rowHeights = rows.map { row -> row.maxOf { it.height } }
        val height = rowHeights.sum() + gap * (rows.size - 1).coerceAtLeast(0)
        val width = rows.maxOfOrNull { row -> row.sumOf { it.width } + gap * (row.size - 1) } ?: 0

        layout(
            width.coerceIn(constraints.minWidth, constraints.maxWidth),
            height.coerceIn(constraints.minHeight, constraints.maxHeight)
        ) {
            var y = 0
            rows.forEachIndexed { index, row ->
                var x = 0
                row.forEach { p ->
                    p.placeRelative(x, y + (rowHeights[index] - p.height) / 2)
                    x += p.width + gap
                }
                y += rowHeights[index] + gap
            }
        }
    }
}

internal fun LessonChangeType.color(): Color = when (this) {
    LessonChangeType.CANCELLED -> Color(0xFFDC2626)     // czerwony
    LessonChangeType.MOVED -> Color(0xFF2563EB)         // niebieski
    LessonChangeType.SUBSTITUTION -> Color(0xFFD97706)  // bursztynowy
    LessonChangeType.ROOM_CHANGE -> Color(0xFF0D9488)   // morski
}

internal fun LessonChangeType.icon(): ImageVector = when (this) {
    LessonChangeType.CANCELLED -> Icons.Default.EventBusy
    LessonChangeType.MOVED -> Icons.Default.ArrowForward
    LessonChangeType.SUBSTITUTION -> Icons.Default.SwapHoriz
    LessonChangeType.ROOM_CHANGE -> Icons.Default.Place
}

internal fun LessonChangeType.labelRes(): Int = when (this) {
    LessonChangeType.CANCELLED -> R.string.tt_badge_cancelled
    LessonChangeType.MOVED -> R.string.tt_badge_moved
    LessonChangeType.SUBSTITUTION -> R.string.tt_badge_substitution
    LessonChangeType.ROOM_CHANGE -> R.string.tt_badge_room
}