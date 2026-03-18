package com.mercedesbenz.om.external.contoller;


import static com.mercedesbenz.om.common.util.OmConstants.ACTIVE;

import com.mercedesbenz.om.common.dto.BrandDto;
import com.mercedesbenz.om.common.dto.OrganizationLevelBrandDto;
import com.mercedesbenz.om.common.exception.UserUnauthorizedException;
import com.mercedesbenz.om.common.mapper.BrandMapper;
import com.mercedesbenz.om.common.security.helper.AuthorityHelper;
import com.mercedesbenz.om.common.service.BrandService;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import com.mercedesbenz.om.common.view.provider.impl.BaseViewService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/api/brand/v1")
public class BrandController {

    private final Environment environment;
    private final AuthorityHelper authorityHelper;
    private final BrandService brandService;
	private final BaseViewService viewService;


	@GetMapping
  public ResponseEntity<List<OrganizationLevelBrandDto>> all() {
		log.info("Entering all");
		if (Arrays.stream(environment.getActiveProfiles()).noneMatch(env -> (env.equalsIgnoreCase("insecure")))) {
			var brandDtos = authorityHelper.extractBrandsPerAuthorities()
                    .entrySet()
                    .stream()
                    .map(entry -> {
                      BrandDto brandDto = BrandMapper.INSTANCE.toDto(entry.getKey());
                      brandDto.setRoles(entry.getValue()
                                             .stream()
                                             .map(GrantedAuthority::getAuthority)
                                             .collect(Collectors.toSet()));
					  brandDto.setViews(viewService.getApplicableViews(entry.getKey().getId()));
                      return brandDto;
                    })
             .toList();
			var allRolesEmpty = brandDtos.stream().allMatch(brand -> brand.getRoles() == null || brand.getRoles().isEmpty());
			if(allRolesEmpty) {
				throw new UserUnauthorizedException("Unauthorized user");
			}
			return ResponseEntity.ok(BrandMapper.INSTANCE.toOrganizationLevelResponse(brandDtos , authorityHelper.extractUser(), authorityHelper.getTokenDetails()));
		}

		return ResponseEntity.ok(BrandMapper.INSTANCE.toOrganizationLevelResponse(
        brandService.all(ACTIVE)
				.stream()
                    .map(brand -> {
                      BrandDto brandDto = BrandMapper.INSTANCE.toDto(brand);
                      brandDto.setRoles(AuthorityHelper.AVAILABLE_USER_ROLES);
					  brandDto.setViews(viewService.getApplicableViews(brand.getId()));
                      return brandDto;
                    })
				.toList(), authorityHelper.extractUser(), authorityHelper.getTokenDetails()));
	}
}
