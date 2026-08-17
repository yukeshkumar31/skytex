package com.skytex.service;

import com.skytex.controller.CreateRollRequest;
import com.skytex.entity.Loom;
import com.skytex.entity.Paavu;
import com.skytex.entity.Roll;
import com.skytex.entity.RollIdSequence;
import com.skytex.repository.LoomRepository;
import com.skytex.repository.PaavuRepository;
import com.skytex.repository.RollIdSequenceRepository;
import com.skytex.repository.RollRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RollServiceTest {

    @Mock
    private RollRepository rollRepository;

    @Mock
    private RollEventService rollEventService;

    @Mock
    private LoomRepository loomRepository;

    @Mock
    private PaavuRepository paavuRepository;

    @Mock
    private RollIdSequenceRepository rollIdSequenceRepository;

    @InjectMocks
    private RollService rollService;

    @Test
    void findByRollId_returnsRollWhenExists() {
        Roll roll = new Roll();
        roll.setRollId("ROLL-001");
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

    @Test
    void createRoll_assignsSequentialIdFromLoadedPaavu() {
        Loom loom = new Loom();
        loom.setLoomNumber("L-01");
        loom.setCurrentPaavuId(1L);

        Paavu paavu = new Paavu();
        paavu.setId(1L);
        paavu.setPaavuCode("PAAVU-001");
        paavu.setCustomerId(1L);
        paavu.setCustomerName("Southern Textiles");
        paavu.setWeftDesignNumber("DSG-101");
        paavu.setDobbyDesignNumber("DSG-102");

        RollIdSequence sequence = new RollIdSequence();
        sequence.setId(1L);
        sequence.setNextValue(2L);

        when(loomRepository.findById("L-01")).thenReturn(Optional.of(loom));
        when(paavuRepository.findById(1L)).thenReturn(Optional.of(paavu));
        when(rollRepository.countByPaavuId(1L)).thenReturn(1L);
        when(rollIdSequenceRepository.lockCurrent()).thenReturn(Optional.of(sequence));
        when(rollRepository.save(any(Roll.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CreateRollRequest request = new CreateRollRequest();
        request.setLoomNumber("L-01");
        request.setMeters(new BigDecimal("80.00"));

        Roll created = rollService.createRoll(request);

        assertThat(created.getRollId()).isEqualTo("ROLL-002");
        assertThat(created.isFirstPiece()).isFalse();
        assertThat(created.getJobId()).isEqualTo(1L);
        assertThat(created.getPaavuId()).isEqualTo(1L);
        assertThat(created.getDesignNumber()).isEqualTo("DSG-101");
        assertThat(created.getDobbyDesignNumber()).isEqualTo("DSG-102");
        assertThat(created.getCustomerName()).isEqualTo("Southern Textiles");
        assertThat(sequence.getNextValue()).isEqualTo(3L);
        verify(rollEventService).logProductionCreated(created);
    }
}
