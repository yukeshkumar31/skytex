package com.skytex.service;

import com.skytex.entity.Roll;
import com.skytex.repository.RollRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RollServiceTest {

    @Mock
    private RollRepository rollRepository;

    @InjectMocks
    private RollService rollService;

    @Test
    void findByRollId_returnsRollWhenExists() {
        Roll roll = new Roll();
        roll.setRollId("ROLL-001");
        roll.setJobId(101L);
        roll.setMeters(new BigDecimal("125.50"));
        roll.setStatus("PRODUCED");

        when(rollRepository.findById("ROLL-001")).thenReturn(Optional.of(roll));

        Optional<Roll> result = rollService.findByRollId("ROLL-001");

        assertThat(result).isPresent();
        assertThat(result.get().getRollId()).isEqualTo("ROLL-001");
    }

    @Test
    void findByRollId_returnsEmptyWhenNotFound() {
        when(rollRepository.findById("UNKNOWN")).thenReturn(Optional.empty());

        Optional<Roll> result = rollService.findByRollId("UNKNOWN");

        assertThat(result).isEmpty();
    }
}
