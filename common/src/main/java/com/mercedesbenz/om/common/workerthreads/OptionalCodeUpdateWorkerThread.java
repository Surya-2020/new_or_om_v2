package com.mercedesbenz.om.common.workerthreads;

import com.mercedesbenz.om.common.dto.PortfolioOptionalCodesDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SelectableOptionCodeDto;
import com.mercedesbenz.om.common.entity.MasterData;
import com.mercedesbenz.om.common.repository.MasterDataRepository;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class OptionalCodeUpdateWorkerThread implements Runnable {

  private final MasterDataRepository repository;
  private final MasterData masterData;
  private final PortfolioOptionalCodesDto optionalCode;
  private final CountDownLatch latch;

  @Override
  public void run() {
    var options = masterData.getConfiguration().getOptions();

    var addedCodes = optionalCode.getAddedCodesObjects();
    var removedCodes = optionalCode.getRemovedCodesObjects();

    updateAddedCodes(options, addedCodes);
    updateRemovedCodes(options, removedCodes);

    masterData.getConfiguration().setOptions(options);
    masterData.setOptionalCodeUpdate(false);

    repository.save(masterData);
    latch.countDown();
  }

  private static void updateRemovedCodes(List<SelectableOptionCodeDto> options,
      List<SelectableOptionCodeDto> removedCodes) {
    removedCodes.forEach(removedCode -> {
      options.stream().
          filter(code -> code.getCode().equals(removedCode.getCode())
              && !code.getSelected())
          .findFirst()
          .ifPresent(
              optionCodeDto ->
                  options.removeIf(r ->
                      r.getCode().equals(optionCodeDto.getCode())
                          && !r.getSelected()));
    });
  }

  private static void updateAddedCodes(List<SelectableOptionCodeDto> options,
      List<SelectableOptionCodeDto> addedCodes) {
    addedCodes.forEach(addedCode -> {
      var foundCode = options.stream().
          filter(code -> code.getCode().equals(addedCode.getCode()))
          .findFirst();

      if (foundCode.isEmpty()) {
        options.add(addedCode);
      }
    });
  }
}
