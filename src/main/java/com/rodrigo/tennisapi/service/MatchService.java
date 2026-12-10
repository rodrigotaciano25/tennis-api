package com.rodrigo.tennisapi.service;

import com.rodrigo.tennisapi.entity.Match;
import com.rodrigo.tennisapi.entity.Player;
import com.rodrigo.tennisapi.exception.ResourceNotFoundException;
import com.rodrigo.tennisapi.repository.MatchRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MatchService {

    private final MatchRepository matchRepository;

    public MatchService(MatchRepository matchRepository) {
        this.matchRepository = matchRepository;
    }

    public Match createMatch(Match match) {
        return matchRepository.save(match);
    }

    public Match findById(Long id) {
        return matchRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Match not found: " + id));
    }

    public List<Match> getAllMatches() {
        return matchRepository.findAll();
    }

    public List<Match> findByTournamentName(String tournamentName) {
        return matchRepository.findByTournamentName(tournamentName);
    }

    public List<Match> getMatchesByWinner(Player winner) {
        return matchRepository.findByWinner(winner);
    }

    public Match updateMatch(Long id, Match updatedMatch) {
        Match existing = findById(id);
        existing.setTournamentName(updatedMatch.getTournamentName());
        existing.setRound(updatedMatch.getRound());
        existing.setWinner(updatedMatch.getWinner());
        existing.setPlayers(updatedMatch.getPlayers());
        return matchRepository.save(existing);
    }

    public void deleteMatch(Long id) {
        if (!matchRepository.existsById(id)) {
            throw new ResourceNotFoundException("Match not found: " + id);
        }
        matchRepository.deleteById(id);
    }
}
