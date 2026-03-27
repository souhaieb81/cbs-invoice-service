package com.cbs.invoice.service.invoice.impl;

import com.cbs.invoice.dto.PaymentMethodDTO;
import com.cbs.invoice.exception.ErrorCode;
import com.cbs.invoice.exception.ResourceNotFoundException;
import com.cbs.invoice.mapper.PaymentMethodMapper;
import com.cbs.invoice.model.PaymentMethod;
import com.cbs.invoice.repository.PaymentMethodRepository;
import com.cbs.invoice.service.invoice.PaymentMethodService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementation of PaymentMethodService.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class PaymentMethodServiceImpl implements PaymentMethodService {

    private final PaymentMethodRepository paymentMethodRepository;
    private final PaymentMethodMapper paymentMethodMapper;

    @Override
    public List<PaymentMethodDTO> findAll() {
        log.debug("Finding all payment methods");
        List<PaymentMethod> methods = paymentMethodRepository.findAllByOrderByDisplayOrderAsc();
        return paymentMethodMapper.toDTOList(methods);
    }

    @Override
    public List<PaymentMethodDTO> findAllActive() {
        log.debug("Finding all active payment methods");
        List<PaymentMethod> methods = paymentMethodRepository.findByActiveTrueOrderByDisplayOrderAsc();
        return paymentMethodMapper.toDTOList(methods);
    }

    @Override
    public PaymentMethodDTO findById(String id) {
        log.debug("Finding payment method by id: {}", id);
        PaymentMethod method = paymentMethodRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.PMT_NOT_FOUND_BY_ID, id));
        return paymentMethodMapper.toDTO(method);
    }

    @Override
    public PaymentMethodDTO findByCode(String code) {
        log.debug("Finding payment method by code: {}", code);
        PaymentMethod method = paymentMethodRepository.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.PMT_NOT_FOUND_BY_CODE, code));
        return paymentMethodMapper.toDTO(method);
    }
}
