package com.mercedesbenz.om.common.service.impl;

import com.mercedesbenz.om.common.entity.SteeringCode;
import com.mercedesbenz.om.common.exception.DuplicateSteeringCodesFoundException;
import com.mercedesbenz.om.common.exception.DuplicateValueException;
import com.mercedesbenz.om.common.repository.SteeringCodeRepository;
import com.mercedesbenz.om.common.service.SteeringCodeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;

@Slf4j
@Service
public record SteeringCodeServiceImpl(SteeringCodeRepository repository) implements SteeringCodeService {

    @Override
    public boolean isSteeringCode(String code) {
        return repository.existsByCode(code);
    }

    @Override
    public List<SteeringCode> getSteeringCodes() {
        return repository.findAll().stream()
                .sorted(Comparator.comparing(SteeringCode::getCode))
                .toList();
    }

    @Override
    public List<SteeringCode> createSteeringCodes(String steeringCodes) {
        var duplicateCodes = new ArrayList<String>();
        var steeringCodeList = Arrays.stream(steeringCodes.split(","))
                .map(
                    steeringCode -> {
                        try {
                            return validateSteeringCode(steeringCode);
                        } catch(DuplicateValueException exception) {
                            duplicateCodes.add(exception.getMessage());
                        }
                        return null;
                    }
        ).toList();
        if(!duplicateCodes.isEmpty()) {
            throw new DuplicateSteeringCodesFoundException(duplicateCodes);
        }
        return steeringCodeList.stream().map(
                steeringCode -> repository.save(SteeringCode.builder().code(steeringCode).build())
        ).toList();
    }

    public String validateSteeringCode(String steeringCode) {
        steeringCode = steeringCode.toUpperCase();
        if(steeringCode.matches("[A-Z0-9]*")) {
            if(repository.existsByCode(steeringCode)) {
                throw new DuplicateValueException(steeringCode);
            }
            return steeringCode;
        }
        throw new InputMismatchException("Please provide values with a correct format");
    }

    @Override
    public void deleteSteeringCode(SteeringCode steeringCode) {
        repository.delete(steeringCode);
    }

	@Override
	public List<String> findMatchingCodes(List<String> codes) {
		return  repository.findMatchingCodes(codes);
	}
    
   
}

