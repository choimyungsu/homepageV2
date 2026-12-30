package com.j1it.site.service;

import com.j1it.site.mapper.AdminUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminUserService implements UserDetailsService {

    private final AdminUserMapper mapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        AdminUserMapper.AdminUserRow row = mapper.findByUsername(username);
        if (row == null) throw new UsernameNotFoundException("Admin not found: " + username);
        return new User(row.username, row.password,
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
    }

    public boolean changePassword(String username, String current, String next) {
        AdminUserMapper.AdminUserRow row = mapper.findByUsername(username);
        if (row == null) return false;
        if (!passwordEncoder.matches(current, row.password)) return false;
        mapper.updatePassword(username, passwordEncoder.encode(next));
        return true;
    }
}
