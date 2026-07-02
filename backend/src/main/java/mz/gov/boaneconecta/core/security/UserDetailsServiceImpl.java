package mz.gov.boaneconecta.core.security;

import mz.gov.boaneconecta.roles.entity.UserRole;
import mz.gov.boaneconecta.roles.repository.UserRoleRepository;
import mz.gov.boaneconecta.users.entity.User;
import mz.gov.boaneconecta.users.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {
    @Autowired
    UserRepository userRepository;

    @Autowired
    UserRoleRepository userRoleRepository;

    @Override
    @Transactional
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User Not Found with email: " + email));

        List<String> roles = userRoleRepository.findByUser(user).stream()
                .map(ur -> ur.getRole().getName().name())
                .collect(Collectors.toList());

        if (user.getStatus() == mz.gov.boaneconecta.users.entity.UserStatus.SUSPENDED) {
            throw new UsernameNotFoundException("User account is suspended: " + email);
        }
        if (user.getStatus() == mz.gov.boaneconecta.users.entity.UserStatus.INACTIVE) {
            throw new UsernameNotFoundException("User account is inactive: " + email);
        }
        return UserDetailsImpl.build(user, roles);
    }
}
