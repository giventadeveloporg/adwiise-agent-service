package com.adwiiseagent.web.rest;

import com.adwiiseagent.service.UserProfileAccessRoleQueryService;
import com.adwiiseagent.service.criteria.UserProfileAccessRoleCriteria;
import com.adwiiseagent.service.dto.UserProfileAccessRoleDTO;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tech.jhipster.web.util.PaginationUtil;

/**
 * Read-only admin listing of {@code user_profile_access_role} rows with profile fields.
 */
@RestController
@RequestMapping("/api/user-profile-access-roles")
public class UserProfileAccessRoleResource {

    private static final Logger LOG = LoggerFactory.getLogger(UserProfileAccessRoleResource.class);

    private final UserProfileAccessRoleQueryService queryService;

    public UserProfileAccessRoleResource(UserProfileAccessRoleQueryService queryService) {
        this.queryService = queryService;
    }

    @GetMapping("")
    public ResponseEntity<List<UserProfileAccessRoleDTO>> getAll(
        UserProfileAccessRoleCriteria criteria,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to get UserProfileAccessRoles by criteria: {}", criteria);
        Page<UserProfileAccessRoleDTO> page = queryService.findByCriteria(criteria, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    @GetMapping("/count")
    public ResponseEntity<Long> count(UserProfileAccessRoleCriteria criteria) {
        LOG.debug("REST request to count UserProfileAccessRoles by criteria: {}", criteria);
        return ResponseEntity.ok().body(queryService.countByCriteria(criteria));
    }
}
