package com.contractoros.modules.portal.service;

import com.contractoros.common.exception.ApiException;
import com.contractoros.common.security.SecurityUtils;
import com.contractoros.modules.auth.entity.User;
import com.contractoros.modules.auth.repository.UserRepository;
import com.contractoros.modules.labour.entity.Labourer;
import com.contractoros.modules.labour.repository.LabourerRepository;
import com.contractoros.modules.participant.entity.Person;
import com.contractoros.modules.participant.repository.PersonRepository;
import com.contractoros.modules.portal.dto.CreatePortalAccessRequest;
import com.contractoros.modules.portal.dto.PortalAccessResponse;
import com.contractoros.modules.portal.entity.PortalProfile;
import com.contractoros.modules.portal.entity.PortalType;
import com.contractoros.modules.portal.repository.PortalProfileRepository;
import com.contractoros.modules.role.entity.Role;
import com.contractoros.modules.role.repository.RoleRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
public class PortalAccessService {

    private final PortalProfileRepository portalProfileRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final LabourerRepository labourerRepository;
    private final PersonRepository personRepository;
    private final PasswordEncoder passwordEncoder;
    private final SecurityUtils securityUtils;

    public PortalAccessService(
            PortalProfileRepository portalProfileRepository,
            UserRepository userRepository,
            RoleRepository roleRepository,
            LabourerRepository labourerRepository,
            PersonRepository personRepository,
            PasswordEncoder passwordEncoder,
            SecurityUtils securityUtils
    ) {
        this.portalProfileRepository = portalProfileRepository;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.labourerRepository = labourerRepository;
        this.personRepository = personRepository;
        this.passwordEncoder = passwordEncoder;
        this.securityUtils = securityUtils;
    }

    @Transactional
    public PortalAccessResponse createLabourPortalAccess(Long labourerId, CreatePortalAccessRequest request) {
        User owner = securityUtils.getCurrentUser();
        Labourer labourer = findOwnedLabourer(labourerId, owner.getId());

        if (portalProfileRepository.existsByLabourerId(labourerId)) {
            throw new ApiException("Portal access already enabled for this labourer", HttpStatus.CONFLICT);
        }

        User portalUser = createPortalUser(
                request.getEmail(),
                request.getPassword(),
                labourer.getName(),
                labourer.getPhone(),
                "LABOUR"
        );

        PortalProfile profile = new PortalProfile();
        profile.setUser(portalUser);
        profile.setOwner(owner);
        profile.setPortalType(PortalType.LABOUR);
        profile.setLabourer(labourer);
        portalProfileRepository.save(profile);

        return toAccessResponse(profile);
    }

    @Transactional
    public PortalAccessResponse createPersonPortalAccess(Long personId, CreatePortalAccessRequest request) {
        User owner = securityUtils.getCurrentUser();
        Person person = findOwnedPerson(personId, owner.getId());

        if (request.getPortalType() == null
                || (request.getPortalType() != PortalType.CLIENT && request.getPortalType() != PortalType.ENGINEER)) {
            throw new ApiException("Portal type must be CLIENT or ENGINEER", HttpStatus.BAD_REQUEST);
        }

        if (portalProfileRepository.existsByPersonId(personId)) {
            throw new ApiException("Portal access already enabled for this person", HttpStatus.CONFLICT);
        }

        String roleName = request.getPortalType().name();
        User portalUser = createPortalUser(
                request.getEmail(),
                request.getPassword(),
                person.getName(),
                person.getPhone(),
                roleName
        );

        PortalProfile profile = new PortalProfile();
        profile.setUser(portalUser);
        profile.setOwner(owner);
        profile.setPortalType(request.getPortalType());
        profile.setPerson(person);
        portalProfileRepository.save(profile);

        return toAccessResponse(profile);
    }

    @Transactional(readOnly = true)
    public PortalAccessResponse getPortalStatusForLabourer(Long labourerId) {
        User owner = securityUtils.getCurrentUser();
        findOwnedLabourer(labourerId, owner.getId());

        return portalProfileRepository.findByLabourerId(labourerId)
                .map(this::toAccessResponse)
                .orElseGet(() -> new PortalAccessResponse(false, null, null));
    }

    @Transactional(readOnly = true)
    public PortalAccessResponse getPortalStatusForPerson(Long personId) {
        User owner = securityUtils.getCurrentUser();
        findOwnedPerson(personId, owner.getId());

        return portalProfileRepository.findByPersonId(personId)
                .map(this::toAccessResponse)
                .orElseGet(() -> new PortalAccessResponse(false, null, null));
    }

    @Transactional
    public void revokeLabourPortalAccess(Long labourerId) {
        User owner = securityUtils.getCurrentUser();
        findOwnedLabourer(labourerId, owner.getId());

        PortalProfile profile = portalProfileRepository.findByLabourerId(labourerId)
                .orElseThrow(() -> new ApiException("Portal access not found", HttpStatus.NOT_FOUND));

        userRepository.delete(profile.getUser());
    }

    @Transactional
    public void revokePersonPortalAccess(Long personId) {
        User owner = securityUtils.getCurrentUser();
        findOwnedPerson(personId, owner.getId());

        PortalProfile profile = portalProfileRepository.findByPersonId(personId)
                .orElseThrow(() -> new ApiException("Portal access not found", HttpStatus.NOT_FOUND));

        userRepository.delete(profile.getUser());
    }

    private User createPortalUser(String email, String password, String fullName, String phone, String roleName) {
        if (userRepository.existsByEmail(email)) {
            throw new ApiException("Email already registered", HttpStatus.CONFLICT);
        }

        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new ApiException("Role not found: " + roleName, HttpStatus.INTERNAL_SERVER_ERROR));

        String[] nameParts = splitName(fullName);

        User user = new User();
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setFirstName(nameParts[0]);
        user.setLastName(nameParts[1]);
        user.setPhone(phone);
        user.setEnabled(true);
        user.setRoles(Set.of(role));

        return userRepository.save(user);
    }

    private String[] splitName(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            return new String[]{"Portal", "User"};
        }
        String trimmed = fullName.trim();
        int space = trimmed.indexOf(' ');
        if (space < 0) {
            return new String[]{trimmed, "-"};
        }
        return new String[]{trimmed.substring(0, space), trimmed.substring(space + 1).trim()};
    }

    private PortalAccessResponse toAccessResponse(PortalProfile profile) {
        return new PortalAccessResponse(
                true,
                profile.getUser().getEmail(),
                profile.getPortalType()
        );
    }

    private Labourer findOwnedLabourer(Long labourerId, Long ownerId) {
        return labourerRepository.findByIdAndOwnerId(labourerId, ownerId)
                .orElseThrow(() -> new ApiException("Labourer not found", HttpStatus.NOT_FOUND));
    }

    private Person findOwnedPerson(Long personId, Long ownerId) {
        return personRepository.findByIdAndOwnerId(personId, ownerId)
                .orElseThrow(() -> new ApiException("Person not found", HttpStatus.NOT_FOUND));
    }
}
