package com.app.max.tglab.feature.players.data

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class PlayerMapperTest {
    @Test
    fun `should map id, firstName, lastName and team id and fullName from dto to domain when team is present (AC-1)`() {
        val playerDto =
            PlayerDto(
                id = 237,
                firstName = "LeBron",
                lastName = "James",
                team = PlayerTeamDto(id = 14, fullName = "Los Angeles Lakers"),
            )

        val player = playerDto.toDomain()

        assertThat(player.id).isEqualTo(237L)
        assertThat(player.firstName).isEqualTo("LeBron")
        assertThat(player.lastName).isEqualTo("James")
        assertThat(player.team?.id).isEqualTo(14L)
        assertThat(player.team?.fullName).isEqualTo("Los Angeles Lakers")
    }

    @Test
    fun `should map team as null when the dto team field is null or absent (AC-6)`() {
        val playerDto = PlayerDto(id = 999, firstName = "Jogador", lastName = "Sem Time", team = null)

        val player = playerDto.toDomain()

        assertThat(player.team).isNull()
    }
}
