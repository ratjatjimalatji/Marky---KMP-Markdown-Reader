package com.ratjatji.marky.feature.notes.data.sample

/**
 * A note added on first launch to show Markdown in action.
 *
 * @param minutesAgo how long before first launch the note counts as last edited; keeps the list
 *   order stable (Welcome first, pinned).
 */
data class SampleNote(
    val title: String,
    val body: String,
    val pinned: Boolean,
    val minutesAgo: Int,
)

/**
 * The first-launch sample notes, as designed in `designs/marky` (Design system › Sample notes,
 * `sampleNotes()` in app.js). They use only in-scope Markdown: headings, bold, italic, inline
 * code, quotes, bullet / numbered / task lists, code blocks, links and comments.
 *
 * Seeding them once (guarded by a DataStore first-launch flag) lands with the notes data unit.
 */
object SampleNotes {

    val all: List<SampleNote> = listOf(
        SampleNote(
            title = "Welcome to Marky",
            pinned = true,
            minutesAgo = 1,
            body = """
                |Marky is a quiet place to write. Notes live on this device, work offline, and save as you type.
                |
                |## The basics
                |
                |- Tap **New note** to start writing. There’s no save button.
                |- Switch between **Edit** and **Preview** at the top of a note.
                |- Pin a note from its ⋯ menu to keep it at the top of the list.
                |- Search finds words in titles and text.
                |
                |## Your notes are yours
                |
                |Every note is plain Markdown. Export any note as a `.md` file, or import one from the notes list. <!-- Comments like this one are kept when you export. -->
                |
                |Read *Markdown basics* next, then try *Checklists and comments*.
            """.trimMargin(),
        ),
        SampleNote(
            title = "Markdown basics",
            pinned = false,
            minutesAgo = 2,
            body = """
                |Formatting is typed into the text. The toolbar above the keyboard types it for you.
                |
                |# Heading 1
                |## Heading 2
                |### Heading 3
                |
                |Make text **bold** with two asterisks, or *italic* with one. Wrap `inline code` in backticks.
                |
                |> Start a line with > to quote it.
                |
                |- Start a line with a dash for a bullet
                |- Keep going on the next line
                |
                |1. Numbers make an ordered list
                |2. Like this
                |
                |```
                |Three backticks start a code block.
                |Formatting is ignored inside it.
                |```
                |
                |Links look like this: [Markdown guide](https://www.markdownguide.org).
            """.trimMargin(),
        ),
        SampleNote(
            title = "Checklists and comments",
            pinned = false,
            minutesAgo = 3,
            body = """
                |Tick items in **Preview**. The change is saved to the text as `[x]`.
                |
                |- [x] Open Marky
                |- [ ] Write a note of your own
                |- [ ] Pin the one you use most
                |- [ ] Select some text and add a comment <!-- Comments show as numbered notes in Preview. -->
            """.trimMargin(),
        ),
    )
}
