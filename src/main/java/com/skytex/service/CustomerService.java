package com.skytex.service;

import com.skytex.controller.CustomerRequest;
import com.skytex.entity.Customer;
import com.skytex.entity.CustomerIdSequence;
import com.skytex.entity.Paavu;
import com.skytex.repository.CustomerIdSequenceRepository;
import com.skytex.repository.CustomerRepository;
import com.skytex.repository.PaavuRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CustomerService {

    private static final Logger log = LoggerFactory.getLogger(CustomerService.class);

    private final CustomerRepository customerRepository;
    private final CustomerIdSequenceRepository customerIdSequenceRepository;
    private final PaavuRepository paavuRepository;
    private final RollEventService rollEventService;

    public CustomerService(
            CustomerRepository customerRepository,
            CustomerIdSequenceRepository customerIdSequenceRepository,
            PaavuRepository paavuRepository,
            RollEventService rollEventService) {
        this.customerRepository = customerRepository;
        this.customerIdSequenceRepository = customerIdSequenceRepository;
        this.paavuRepository = paavuRepository;
        this.rollEventService = rollEventService;
    }

    public List<Customer> list() {
        return customerRepository.findAllByOrderByNameAsc();
    }

    public Customer get(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found."));
    }

    @Transactional
    public Customer create(CustomerRequest request) {
        String name = requiredName(request);
        if (customerRepository.existsByNameIgnoreCase(name)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Customer name already exists.");
        }

        Customer customer = new Customer();
        customer.setId(nextCustomerId());
        customer.setName(name);
        customer.setPhone(optionalText(request == null ? null : request.getPhone()));
        customer.setNotes(optionalText(request == null ? null : request.getNotes()));
        Customer saved = customerRepository.save(customer);

        rollEventService.logPaavuEvent(
                RollEventService.CUSTOMER_CREATED,
                "CUST-" + saved.getId(),
                saved.getId(),
                "Customer " + saved.getName() + " created");
        log.info("Customer created: {} ({})", saved.getName(), saved.getId());
        return saved;
    }

    @Transactional
    public Customer update(Long id, CustomerRequest request) {
        Customer customer = get(id);
        String name = requiredName(request);
        if (customerRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Customer name already exists.");
        }

        String previousName = customer.getName();
        customer.setName(name);
        customer.setPhone(optionalText(request.getPhone()));
        customer.setNotes(optionalText(request.getNotes()));
        Customer saved = customerRepository.save(customer);

        if (!previousName.equals(name)) {
            for (Paavu paavu : paavuRepository.findByCustomerId(id)) {
                paavu.setCustomerName(name);
                paavuRepository.save(paavu);
            }
        }

        rollEventService.logPaavuEvent(
                RollEventService.CUSTOMER_UPDATED,
                "CUST-" + saved.getId(),
                saved.getId(),
                "Customer " + previousName + " updated to " + saved.getName());
        log.info("Customer updated: {} ({})", saved.getName(), saved.getId());
        return saved;
    }

    @Transactional
    public void delete(Long id) {
        Customer customer = get(id);
        long paavuCount = paavuRepository.countByCustomerId(id);
        if (paavuCount > 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot delete customer with " + paavuCount + " paavu order(s).");
        }
        customerRepository.delete(customer);
        rollEventService.logPaavuEvent(
                RollEventService.CUSTOMER_DELETED,
                "CUST-" + id,
                id,
                "Customer " + customer.getName() + " deleted");
        log.info("Customer deleted: {} ({})", customer.getName(), id);
    }

    private long nextCustomerId() {
        CustomerIdSequence sequence = customerIdSequenceRepository.lockCurrent()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "Customer ID sequence is not initialized."));
        long value = sequence.getNextValue();
        sequence.setNextValue(value + 1);
        customerIdSequenceRepository.save(sequence);
        return value;
    }

    private String requiredName(CustomerRequest request) {
        if (request == null || !StringUtils.hasText(request.getName())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Customer name is required.");
        }
        return request.getName().trim();
    }

    private String optionalText(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
