package com.palone.paloneapp.timetable.domain

import com.palone.paloneapp.substitutions.data.models.SubstitutionDataEntry
import com.palone.paloneapp.timetable.data.models.TimetableDataEntry

enum class LessonChangeType { CANCELLED, MOVED, SUBSTITUTION, ROOM_CHANGE }

data class LessonChange(
    val type: LessonChangeType,
    val oldSubject: String? = null,
    val newSubject: String? = null,
    val oldTeacher: String? = null,
    val newTeacher: String? = null,
    val oldRoom: String? = null,
    val newRoom: String? = null,
    val subjectLabel: String = "",
    val movedFrom: Int? = null,
    val movedTo: Int? = null,
    val person: String? = null,
    val note: String? = null
)

data class ChangeMatch(
    val byEntry: Map<TimetableDataEntry, LessonChange>,
    val unmatched: List<LessonChange>
)

object LessonChangeParser {
    private val arrows = listOf("➔", "→", "->")
    private val cancelledWords = listOf("anulowano", "odwołan", "odwolan")

    private val movedRegexes = listOf(
        Regex("""moved\s+(from|to)\s+period:?\s*(\d+)""", RegexOption.IGNORE_CASE),
        Regex("""przeniesion\w*\s+(z|na)\s+(?:lekcj\w*)?:?\s*(\d+)""", RegexOption.IGNORE_CASE)
    )
    private val teacherLabel = Regex("""nauczyciel:""", RegexOption.IGNORE_CASE)
    private val edgeJunk = Regex("""^[\s,;:·]+|[\s,;:·]+$""")

    private val fixedSubjectNames = mapOf("gw" to "Godzina z Wychowawcą")

    fun normalize(s: String) = s.lowercase().replace(".", "").replace(" ", "").trim()

    private fun split(raw: String): Pair<String?, String?> {
        val text = raw.trim()
        if (text.isEmpty()) return null to null
        for (arrow in arrows) {
            if (text.contains(arrow)) {
                return text.substringBefore(arrow).trim().ifBlank { null } to
                        text.substringAfter(arrow).trim().ifBlank { null }
            }
        }
        return null to text
    }

    private fun stripMoved(s: String): String {
        var out = s
        movedRegexes.forEach { out = out.replace(it, " ") }
        return out.replace(teacherLabel, " ").replace(edgeJunk, "").trim()
    }

    fun parse(entry: SubstitutionDataEntry): LessonChange {
        val all = "${entry.subject} ${entry.teacherReplacement} ${entry.roomChange}"
        val cancelled = cancelledWords.any { all.contains(it, ignoreCase = true) }

        var movedFrom: Int? = null
        var movedTo: Int? = null
        if (!cancelled) {
            for (regex in movedRegexes) {
                val m = regex.find(all) ?: continue
                val number = m.groupValues[2].toIntOrNull()
                val direction = m.groupValues[1].lowercase()
                if (direction == "from" || direction == "z") movedFrom = number else movedTo = number
                break
            }
        }
        val moved = movedFrom != null || movedTo != null ||
                (!cancelled && all.contains("przenie", ignoreCase = true))

        val (subjectOld, subjectNew) = split(entry.subject)
        val (teacherOld, teacherNew) = split(entry.teacherReplacement)
        val roomText = if (entry.roomChange.contains("anulowano", ignoreCase = true)) ""
        else entry.roomChange.substringAfter(':', entry.roomChange)
        val (roomOld, roomNew) = split(roomText)

        val subjectChanged = subjectOld != null && subjectNew != null
        val teacherChanged = teacherOld != null && teacherNew != null
        val roomChanged = roomNew != null

        val type = when {
            cancelled -> LessonChangeType.CANCELLED
            moved -> LessonChangeType.MOVED
            subjectChanged || teacherChanged -> LessonChangeType.SUBSTITUTION
            roomChanged -> LessonChangeType.ROOM_CHANGE
            else -> LessonChangeType.SUBSTITUTION
        }

        val subjectLabel = stripMoved((subjectNew ?: entry.subject)).substringBefore(':').trim()
        val person = if (moved) stripMoved(entry.teacherReplacement).ifBlank { null } else null

        val movedUnparsed = moved && movedFrom == null && movedTo == null
        val nothingParsed = !cancelled && !moved && !subjectChanged && !teacherChanged && !roomChanged
        val note = if (movedUnparsed || nothingParsed)
            listOf(entry.subject, entry.teacherReplacement, entry.roomChange)
                .filter { it.isNotBlank() }.joinToString(" · ").ifBlank { null }
        else null

        return LessonChange(
            type = type,
            oldSubject = if (subjectChanged) subjectOld else null,
            newSubject = if (subjectChanged) subjectNew else null,
            oldTeacher = if (teacherChanged) teacherOld else null,
            newTeacher = if (teacherChanged) teacherNew else null,
            oldRoom = if (roomChanged) roomOld else null,
            newRoom = if (roomChanged) roomNew else null,
            subjectLabel = subjectLabel,
            movedFrom = movedFrom,
            movedTo = movedTo,
            person = person,
            note = note
        )
    }

    private fun sameSubject(entry: TimetableDataEntry, key: String): Boolean {
        if (key.length < 3) return false
        return listOf(entry.subjectShortName, entry.subjectName).map { normalize(it) }
            .any { it.length >= 3 && (it.startsWith(key) || key.startsWith(it)) }
    }


    fun match(entries: List<TimetableDataEntry>, changes: List<LessonChange>): ChangeMatch {
        val byEntry = linkedMapOf<TimetableDataEntry, LessonChange>()
        val unmatched = mutableListOf<LessonChange>()
        changes.forEach { change ->
            if (change.movedFrom != null) {
                unmatched.add(change)
                return@forEach
            }
            val key = normalize(change.oldSubject ?: change.subjectLabel)
            val target = entries.firstOrNull { it !in byEntry && sameSubject(it, key) }
                ?: entries.singleOrNull()?.takeIf { it !in byEntry }
            if (target != null) byEntry[target] = change else unmatched.add(change)
        }
        return ChangeMatch(byEntry, unmatched)
    }

    fun subjectNameMap(entries: List<TimetableDataEntry>): Map<String, String> =
        entries.flatMap {
            listOf(
                normalize(it.subjectShortName) to it.subjectName,
                normalize(it.subjectName) to it.subjectName
            )
        }.filter { it.first.isNotEmpty() && it.second.isNotBlank() }.toMap()

    fun expandSubject(short: String, known: Map<String, String>): String {
        val key = normalize(short)
        if (key.isEmpty()) return short
        fixedSubjectNames[key]?.let { return it }
        known[key]?.let { return it }
        if (key.length >= 3) known.entries.firstOrNull { it.key.startsWith(key) }?.let { return it.value }
        return short
    }


    fun findSourceEntry(candidates: List<TimetableDataEntry>, change: LessonChange): TimetableDataEntry? {
        val key = normalize(change.subjectLabel)
        return candidates.firstOrNull { sameSubject(it, key) }
    }
}