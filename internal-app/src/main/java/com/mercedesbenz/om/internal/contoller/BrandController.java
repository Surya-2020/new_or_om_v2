package com.mercedesbenz.om.internal.contoller;


import static com.mercedesbenz.om.common.util.OmConstants.ACTIVE;

import com.github.fge.jsonpatch.JsonPatch;
import com.mercedesbenz.om.common.dto.BrandDto;
import com.mercedesbenz.om.common.dto.OrganizationLevelBrandDto;
import com.mercedesbenz.om.common.dto.request.IdSetRequest;
import com.mercedesbenz.om.common.exception.UserUnauthorizedException;
import com.mercedesbenz.om.common.mapper.BrandMapper;
import com.mercedesbenz.om.common.security.helper.AuthorityHelper;
import com.mercedesbenz.om.common.service.BrandService;
import com.mercedesbenz.om.common.view.provider.impl.BaseViewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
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
		//	return ResponseEntity.ok(BrandMapper.INSTANCE.toOrganizationLevelResponse(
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
          return ResponseEntity.ok(BrandMapper.INSTANCE.toOrganizationLevelResponse(brandDtos , authorityHelper.extractUser(),authorityHelper.getTokenDetails()));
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

    @GetMapping("/{id}")
    public ResponseEntity<BrandDto> findById(@PathVariable("id") long id) {
        log.info("Entering findById with id: {}", id);
        return ResponseEntity.ok(BrandMapper.INSTANCE.toDto(brandService.findById(id)));
    }

    @DeleteMapping
    public void deleteOrUndoByIds(@RequestParam boolean active, @RequestBody IdSetRequest<Long> request) {
        log.info("Entering deleteOrUndoByIds with request: {}, active: {}", request, active);
        brandService.deleteOrUndoByIds(request.getIds(), active);
    }

    @PostMapping
    public ResponseEntity<BrandDto> create(@RequestBody BrandDto dto) {
        log.info("Entering create with dto: {}", dto);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(BrandMapper.INSTANCE.toDto(brandService.create(BrandMapper.INSTANCE.toModel(dto))));
    }

    @PostMapping("/create-or-update")
    public ResponseEntity<List<BrandDto>> createOrUpdate(@RequestBody List<BrandDto> dto) {
        log.info("Entering createOrUpdate with dtos: {}", dto);
        return ResponseEntity
                .ok(BrandMapper.INSTANCE.toDto(brandService.createOrUpdate(BrandMapper.INSTANCE.toModel(dto))));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BrandDto> update(@PathVariable("id") long id,
                                           @RequestBody BrandDto dto) {
        log.info("Entering update with id: {}, dto: {}", id, dto);
        return ResponseEntity.ok(BrandMapper.INSTANCE.toDto(brandService.update(id, BrandMapper.INSTANCE.toModel(dto))));
    }

    @Operation(summary = "Summary of the operation",
            description = "Description of the operation",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(
                    mediaType = "application/json-patch+json",
                    array = @ArraySchema(schema = @Schema(implementation = JsonPatch.class)),
                    examples = @ExampleObject(value = """
                            [\040
                                {"op":"replace","path":"/orderLeadTime","value":"int value"}\040
                             ]
                            """)
            ))
    )
    @PatchMapping(path = "/{id}", consumes = "application/json-patch+json")
    public ResponseEntity<BrandDto> patch(@PathVariable long id, @RequestBody String jsonNode) {
        return ResponseEntity.ok(BrandMapper.INSTANCE.toDto(brandService.patch(id, jsonNode)));
    }

}
