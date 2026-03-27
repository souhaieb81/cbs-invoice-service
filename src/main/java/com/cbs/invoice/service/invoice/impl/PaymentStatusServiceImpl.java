package com.cbs.invoice.service.invoice.impl;

import com.cbs.invoice.dto.PaymentStatusDTO;
import com.cbs.invoice.exception.ErrorCode;
import com.cbs.invoice.exception.ResourceNotFoundException;
import com.cbs.invoice.mapper.PaymentStatusMapper;
import com.cbs.invoice.model.PaymentStatus;
import com.cbs.invoice.repository.PaymentStatusRepository;
import com.cbs.invoice.service.invoice.PaymentStatusService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementation of PaymentStatusService.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class PaymentStatusServiceImpl implements PaymentStatusService {

    private final PaymentStatusRepository paymentStatusRepository;
    private final PaymentStatusMapper paymentStatusMapper;

    @Override
    public List<PaymentStatusDTO> findAll() {
        log.debug("Finding all payment statuses");
        List<PaymentStatus> statuses = paymentStatusRepository.findAllByOrderByDisplayOrderAsc();
        return paymentStatusMapper.toDTOList(statuses);
    }

    @Override
    public List<PaymentStatusDTO> findAllActive() {
        log.debug("Finding all active payment statuses");
        List<PaymentStatus> statuses = paymentStatusRepository.findByActiveTrueOrderByDisplayOrderAsc();
        return paymentStatusMapper.toDTOList(statuses);
    }

    @Override
    public PaymentStatusDTO findById(String id) {
        log.debug("Finding payment status by id: {}", id);
        PaymentStatus status = paymentStatusRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.PST_NOT_FOUND_BY_ID, id));
        return paymentStatusMapper.toDTO(status);
    }

    @Override
    public PaymentStatusDTO findByCode(String code) {
        log.debug("Finding payment status by code: {}", code);
        PaymentStatus status = paymentStatusRepository.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.PST_NOT_FOUND_BY_CODE, code));
        return paymentStatusMapper.toDTO(status);
    }
}
