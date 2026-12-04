package com.example.roy.presentation.meetings

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.roy.domain.meetings.MeetingProposal
import com.example.roy.domain.meetings.MeetingVote
import com.example.roy.presentation.theme.RoyTheme
import kotlin.time.Instant

@Preview(name = "Встречи — светлая тема", widthDp = 412, heightDp = 915)
@Composable
private fun MeetingBrowserListLightPreview() = MeetingBrowserPreview(false, MeetingSheet.List)

@Preview(name = "Встречи — тёмная тема", widthDp = 412, heightDp = 915)
@Composable
private fun MeetingBrowserListDarkPreview() = MeetingBrowserPreview(true, MeetingSheet.List)

@Preview(name = "Предложение — светлая тема", widthDp = 412, heightDp = 915)
@Composable
private fun MeetingBrowserDetailLightPreview() = MeetingBrowserPreview(false, MeetingSheet.Detail("preview-browser-proposal"))

@Preview(name = "Предложение — тёмная тема", widthDp = 412, heightDp = 915)
@Composable
private fun MeetingBrowserDetailDarkPreview() = MeetingBrowserPreview(true, MeetingSheet.Detail("preview-browser-proposal"))

@Preview(name = "Участники — светлая тема", widthDp = 412, heightDp = 915)
@Composable
private fun MeetingBrowserVotersLightPreview() = MeetingBrowserPreview(false, MeetingSheet.Voters("preview-browser-proposal"))

@Preview(name = "Участники — тёмная тема", widthDp = 412, heightDp = 915)
@Composable
private fun MeetingBrowserVotersDarkPreview() = MeetingBrowserPreview(true, MeetingSheet.Voters("preview-browser-proposal"))

@Preview(name = "Участники — крупный шрифт", widthDp = 320, heightDp = 640, fontScale = 2f)
@Composable
private fun MeetingBrowserVotersCompactPreview() = MeetingBrowserPreview(false, MeetingSheet.Voters("preview-browser-proposal"))

@Composable
private fun MeetingBrowserPreview(darkTheme: Boolean, sheet: MeetingSheet) {
    val start = Instant.parse("2030-12-05T15:30:00Z")
    val proposal = MeetingProposal(
        id = "preview-browser-proposal",
        chatId = "preview-browser-chat",
        proposedByUserId = "preview-author",
        startsAt = start,
        endsAt = Instant.parse("2030-12-05T17:00:00Z"),
        status = "voting",
        goingCount = 3,
        viewerGoing = true,
        booking = null,
        revision = 1L,
        createdAt = start,
        updatedAt = start,
    )
    val state = MeetingViewState(
        sheet = sheet,
        proposals = listOf(proposal, proposal.copy(id = "preview-browser-history", status = "closed", goingCount = 1)),
        currentProposal = proposal,
        selectedProposal = proposal,
        viewerId = "preview-author",
        canCreate = true,
        votableIds = setOf(proposal.id),
        voters = listOf(
            MeetingVote(proposal.id, "preview-author", "Александра Константинопольская", null, start),
            MeetingVote(proposal.id, "preview-member", "Максим", null, start),
            MeetingVote(proposal.id, null, "", null, start),
        ),
        hasMoreVoters = true,
    )
    RoyTheme(darkTheme = darkTheme) {
        when (sheet) {
            MeetingSheet.List -> MeetingBrowserListPanel(state, {})
            is MeetingSheet.Detail -> MeetingBrowserDetailPanel(sheet.proposalId, state, {})
            is MeetingSheet.Voters -> MeetingBrowserVotersPanel(sheet.proposalId, state, {})
            else -> Unit
        }
    }
}
