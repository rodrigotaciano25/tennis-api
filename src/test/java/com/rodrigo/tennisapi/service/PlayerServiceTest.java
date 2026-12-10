package com.rodrigo.tennisapi.service;

import com.rodrigo.tennisapi.entity.Player;
import com.rodrigo.tennisapi.repository.PlayerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PlayerServiceTest {

    @Mock
    private PlayerRepository playerRepository;

    @InjectMocks
    private PlayerService playerService;

    @Test
    void savePlayer_savesAndReturnsThePlayer() {
        Player player = Player.builder().name("Jannik Sinner").rank(1).build();
        when(playerRepository.save(player)).thenReturn(player);

        assertEquals("Jannik Sinner", playerService.savePlayer(player).getName());
        verify(playerRepository).save(player);
    }

    @Test
    void getPlayerById_returnsThePlayer_whenItExists() {
        Player player = Player.builder().id(1L).name("Novak Djokovic").build();
        when(playerRepository.findById(1L)).thenReturn(Optional.of(player));

        assertEquals("Novak Djokovic", playerService.getPlayerById(1L).orElseThrow().getName());
    }

    @Test
    void getPlayerById_returnsEmpty_whenItDoesNotExist() {
        when(playerRepository.findById(2L)).thenReturn(Optional.empty());

        assertTrue(playerService.getPlayerById(2L).isEmpty());
    }

    @Test
    void getAllPlayers_returnsEveryPlayer() {
        List<Player> players = List.of(Player.builder().id(1L).build(), Player.builder().id(2L).build());
        when(playerRepository.findAll()).thenReturn(players);

        assertEquals(2, playerService.getAllPlayers().size());
    }
}
