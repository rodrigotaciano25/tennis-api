package com.rodrigo.tennisapi.service;

import com.rodrigo.tennisapi.entity.Match;
import com.rodrigo.tennisapi.entity.Player;
import com.rodrigo.tennisapi.exception.ResourceNotFoundException;
import com.rodrigo.tennisapi.repository.MatchRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MatchServiceTest {

    @Mock
    private MatchRepository matchRepository;

    @InjectMocks
    private MatchService matchService;

    @Test
    void findById_returnsTheMatch_whenItExists() {
        Match match = Match.builder().id(1L).tournamentName("Wimbledon").build();
        when(matchRepository.findById(1L)).thenReturn(Optional.of(match));

        assertEquals("Wimbledon", matchService.findById(1L).getTournamentName());
    }

    @Test
    void findById_throwsNotFound_whenItDoesNotExist() {
        when(matchRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> matchService.findById(99L));
    }

    @Test
    void findByTournamentName_delegatesToTheRepository() {
        Match match = Match.builder().id(2L).tournamentName("US Open").build();
        when(matchRepository.findByTournamentName("US Open")).thenReturn(List.of(match));

        assertEquals(List.of(match), matchService.findByTournamentName("US Open"));
    }

    @Test
    void getMatchesByWinner_delegatesToTheRepository() {
        Player winner = Player.builder().id(3L).name("Carlos Alcaraz").build();
        Match match = Match.builder().id(3L).winner(winner).build();
        when(matchRepository.findByWinner(winner)).thenReturn(List.of(match));

        assertEquals(List.of(match), matchService.getMatchesByWinner(winner));
    }

    @Test
    void updateMatch_copiesTheFieldsAndSaves() {
        Match existing = Match.builder().id(4L).tournamentName("Old").round("R1").build();
        Match updated = Match.builder().tournamentName("Roland Garros").round("Final").build();
        when(matchRepository.findById(4L)).thenReturn(Optional.of(existing));
        when(matchRepository.save(any(Match.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Match result = matchService.updateMatch(4L, updated);

        assertEquals("Roland Garros", result.getTournamentName());
        assertEquals("Final", result.getRound());
        verify(matchRepository).save(existing);
    }

    @Test
    void updateMatch_throwsNotFound_whenItDoesNotExist() {
        when(matchRepository.findById(5L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> matchService.updateMatch(5L, new Match()));
        verify(matchRepository, never()).save(any(Match.class));
    }

    @Test
    void deleteMatch_deletes_whenItExists() {
        when(matchRepository.existsById(6L)).thenReturn(true);

        matchService.deleteMatch(6L);

        verify(matchRepository).deleteById(6L);
    }

    @Test
    void deleteMatch_throwsNotFound_whenItDoesNotExist() {
        when(matchRepository.existsById(7L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> matchService.deleteMatch(7L));
        verify(matchRepository, never()).deleteById(any());
    }
}
