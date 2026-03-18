package com.mercedesbenz.om.pub.security.jwt.user;

import com.mercedesbenz.om.common.repository.BrandRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;


@Configuration
@Profile("jwt-auth")
@RequiredArgsConstructor
public class UserDetailsConfig {

    private final BrandRepository brandRepository;

    @Bean
    public UserDetailsService detailsService() {
        return sub -> brandRepository.findBySub(sub)
                .orElseThrow(() -> new UsernameNotFoundException("Sub: " + sub + " not present in brands"));
    }
}
