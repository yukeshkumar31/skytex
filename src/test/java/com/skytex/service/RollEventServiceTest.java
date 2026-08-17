package com.skytex.service;

import com.skytex.entity.Roll;
import com.skytex.entity.RollEvent;
import com.skytex.repository.RollEventRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class RollEventServiceTest {

    @Mock
    private RollEventRepository rollEventRepository;

    @InjectMocks
    private RollEventService rollEventService;

    @Test
    void logProductionCreated_savesEventWithSummary() {
        Roll roll = sampleRoll("PRODUCED");

        rollEventService.logProductionCreated(roll);

        RollEvent saved = captureSavedEvent();
        assertThat(saved.getEventType()).isEqualTo(RollEventService.PRODUCTION_CREATED);
        assertThat(saved.getRollId()).isEqualTo("ROLL-001");
        assertThat(saved.getMessage()).contains("Production recorded");
    }

    @Test
    void logStatusUpdated_whenDelivered_savesDeliveryEvent() {
        Roll roll = sampleRoll("DELIVERED");

        rollEventService.logStatusUpdated(roll, "PRODUCED");

        RollEvent saved = captureSavedEvent();
        assertThat(saved.getEventType()).isEqualTo(RollEventService.DELIVERY_CONFIRMED);
        assertThat(saved.getMessage()).contains("Delivery confirmed");
    }

    @Test
    void logStatusUpdated_whenOtherStatus_savesStatusUpdatedEvent() {
        Roll roll = sampleRoll("IN_TRANSIT");

        rollEventService.logStatusUpdated(roll, "PRODUCED");

        RollEvent saved = captureSavedEvent();
        assertThat(saved.getEventType()).isEqualTo(RollEventService.STATUS_UPDATED);
        assertThat(saved.getMessage()).contains("IN_TRANSIT");
    }

    private Roll sampleRoll(String status) {
        Roll roll = new Roll();
        roll.setRollId("ROLL-001");
        roll.setJobId(101L);
        roll.setMeters(new BigDecimal("125.50"));
        roll.setStatus(status);
        roll.setLoomNumber("L-01");
        roll.setDesignNumber("DSG-101");
        roll.setCustomerName("Southern Textiles");
        return roll;
    }

    private RollEvent captureSavedEvent() {
        ArgumentCaptor<RollEvent> captor = ArgumentCaptor.forClass(RollEvent.class);
        verify(rollEventRepository).save(captor.capture());
        return captor.getValue();
    }
}
