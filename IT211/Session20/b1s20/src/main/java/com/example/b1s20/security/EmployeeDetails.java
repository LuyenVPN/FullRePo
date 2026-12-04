package com.example.b1s20.security;

import com.example.b1s20.entity.Employee;
import com.example.b1s20.entity.Role;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.Collection;
import java.util.stream.Collectors;

public class EmployeeDetails implements UserDetails {

    private final Employee employee;

    public EmployeeDetails(Employee employee) {
        this.employee = employee;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // Use Stream API to map roles -> authorities
        return employee.getRoles()
                .stream()
                .map(Role::getName)
                .map(Enum::name)
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toSet());
    }

    @Override
    public String getPassword() {
        return employee.getPassword();
    }

    @Override
    public String getUsername() {
        return employee.getUsername();
    }

    @Override
    public boolean isAccountNonExpired() {
        return Boolean.TRUE.equals(employee.getActive());
    }

    @Override
    public boolean isAccountNonLocked() {
        return Boolean.TRUE.equals(employee.getActive());
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return Boolean.TRUE.equals(employee.getActive());
    }

    @Override
    public boolean isEnabled() {
        return Boolean.TRUE.equals(employee.getActive());
    }

    public Long getId() {
        return employee.getId();
    }
}
