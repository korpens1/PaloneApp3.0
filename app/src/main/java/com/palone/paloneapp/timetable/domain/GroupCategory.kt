package com.palone.paloneapp.timetable.domain

import com.palone.paloneapp.timetable.data.models.TimetableDataEntry

enum class GroupCategory(val id: String) {
    DIVISION("division"),
    ENGLISH("english"),
    GERMAN_RUSSIAN("german_russian"),
    RELIGION("religion");

    companion object {
        const val ALL = "*"
        const val NONE = "none"
        const val RELIGION_KEY = "religion"
        const val ETHICS_KEY = "ethics"
        const val GERMAN_KEY = "german"
        const val RUSSIAN_KEY = "russian"
        const val WHOLE_CLASS = "Cała klasa"
        private const val NO_DATA = "Brak danych"

        private val religionRegex = Regex("(^|[^\\p{L}])relig")
        private val ethicsRegex = Regex("(^|[^\\p{L}])etyk")

        private fun subjectText(entry: TimetableDataEntry) =
            (entry.subjectName + " " + entry.subjectShortName).lowercase()

        private fun fullText(entry: TimetableDataEntry) =
            subjectText(entry) + " " + entry.groupName.lowercase()

        fun classify(entry: TimetableDataEntry): GroupCategory {
            val group = entry.groupName.trim().lowercase()
            val text = fullText(entry)
            return when {
                religionRegex.containsMatchIn(text) || ethicsRegex.containsMatchIn(text) -> RELIGION
                group.startsWith("niem") || group.startsWith("ros") -> GERMAN_RUSSIAN
                group.startsWith("ang") -> ENGLISH
                else -> DIVISION
            }
        }

        fun optionKey(entry: TimetableDataEntry, category: GroupCategory): String =
            if (category == GERMAN_RUSSIAN) {
                if (entry.groupName.trim().lowercase().startsWith("niem")) GERMAN_KEY else RUSSIAN_KEY
            } else entry.groupName.trim()

        fun optionsFor(entries: List<TimetableDataEntry>, category: GroupCategory): List<String> {
            if (category == RELIGION) {
                return if (entries.any { classify(it) == RELIGION })
                    listOf(NONE, RELIGION_KEY, ETHICS_KEY) else emptyList()
            }
            return entries
                .filter {
                    classify(it) == category && it.groupName != WHOLE_CLASS && it.groupName != NO_DATA
                }
                .map { optionKey(it, category) }
                .filter { it.isNotBlank() }
                .distinct()
                .sorted()
        }

        fun teachersFor(
            entries: List<TimetableDataEntry>,
            category: GroupCategory,
            key: String
        ): List<String> = 
            entries
                .filter{classify(it) == category}
                .filter {
                    if (category == RELIGION) {
                        val (isReligion, isEthics) = religionFlags(it)
                        (key == RELIGION_KEY && isReligion) || (key == ETHICS_KEY && isEthics)
                    } else {
                        optionKey(it, category) == key
                    }
                }
                .map { it.teacherShortName.trim() }
                .filter { it.isNotBlank() }
                .distinct()
                .sorted()

        private fun religionFlags(entry: TimetableDataEntry): Pair<Boolean, Boolean> {
            val subject = subjectText(entry)
            val subRel = religionRegex.containsMatchIn(subject)
            val subEth = ethicsRegex.containsMatchIn(subject)
            if (subRel != subEth) return subRel to subEth
            val full = fullText(entry)
            return religionRegex.containsMatchIn(full) to ethicsRegex.containsMatchIn(full)
        }

        fun isVisible(entry: TimetableDataEntry, selections: Map<String, String>): Boolean {
            val category = classify(entry)
            if (category == RELIGION) {
                val (isReligion, isEthics) = religionFlags(entry)
                return when (selections[category.id] ?: NONE) {
                    RELIGION_KEY -> isReligion
                    ETHICS_KEY -> isEthics
                    ALL -> true
                    else -> false
                }
            }
            val chosen = selections[category.id] ?: return true
            if (chosen == ALL) return true
            if (entry.groupName == WHOLE_CLASS) return true
            return optionKey(entry, category) == chosen
        }

        fun encodeSelections(selections: Map<String, String>): Set<String> =
            selections.map { (cat, value) -> "$cat|$value" }.toSet()

        fun decodeSelections(raw: Set<String>): Map<String, String> =
            raw.filter { it.contains('|') }
                .associate { it.substringBefore('|') to it.substringAfter('|') }
    }
}